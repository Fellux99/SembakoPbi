package dao;

import database.DatabaseConnection;
import model.Barang;
import java.sql.*;
import java.util.*;
import java.util.List;

public class PembelianDAO {
    private Connection conn = DatabaseConnection.getConnection();
    public boolean simpanBebas(int supplierId, int userId, List<Object[]> items) {
    double total = items.stream().mapToDouble(i -> (double) i[5]).sum();
    String noFaktur = util.GenerateKode.generateNota("PB", "pembelian", "no_faktur");
    String sqlBeli  = "INSERT INTO pembelian (no_faktur,supplier_id,total,status,user_id) VALUES (?,?,?,'diterima',?)";
    String sqlDetail= "INSERT INTO detail_pembelian (pembelian_id,barang_id,jumlah,harga_beli,subtotal) VALUES (?,?,?,?,?)";
    String sqlCekBarang = "SELECT id FROM barang WHERE nama_barang=?";
   String sqlCekKategori  = "SELECT id FROM kategori WHERE nama_kategori=?";
String sqlTambahBarang = "INSERT INTO barang (kode_barang,nama_barang,kategori_id," +
    "satuan,harga_beli,harga_jual,stok,stok_minimum) VALUES (?,?,?,?,?,0,?,5)";
    String sqlUpdateStok = "UPDATE barang SET stok=stok+?, harga_beli=? WHERE id=?";

    try {
        conn.setAutoCommit(false);

        // Simpan header pembelian
        int beliId;
        try (PreparedStatement ps = conn.prepareStatement(sqlBeli, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, noFaktur);
            ps.setInt(2, supplierId);
            ps.setDouble(3, total);
            ps.setInt(4, userId);
            ps.executeUpdate();
            ResultSet rs = ps.getGeneratedKeys();
            rs.next();
            beliId = rs.getInt(1);
        }

        // Simpan detail & update stok
        for (Object[] item : items) {
           String namaBarang = (String) item[0];
String satuan     = (String) item[1];
String kategori   = (String) item[2];
int jumlah        = (int) item[3];
double harga      = (double) item[4];
double subtotal   = (double) item[5];

            // Cek apakah barang sudah ada di master
            int barangId = -1;
            try (PreparedStatement ps = conn.prepareStatement(sqlCekBarang)) {
                ps.setString(1, namaBarang);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) barangId = rs.getInt("id");
            }

            // Kalau belum ada → tambah otomatis ke master barang
       // Kalau belum ada → tambah otomatis ke master barang
if (barangId == -1) {
    String kode = "BRG" + String.format("%04d",
        (int)(Math.random() * 9000) + 1000);

    // Cari id kategori
    int kategoriId = 1; // default
    try (PreparedStatement ps = conn.prepareStatement(sqlCekKategori)) {
        ps.setString(1, kategori);
        ResultSet rs = ps.executeQuery();
        if (rs.next()) kategoriId = rs.getInt("id");
    }

    // Tambah barang baru dengan kategori yang benar
    try (PreparedStatement ps = conn.prepareStatement(
            sqlTambahBarang, Statement.RETURN_GENERATED_KEYS)) {
        ps.setString(1, kode);
        ps.setString(2, namaBarang);
        ps.setInt(3, kategoriId);  // ← kategori dari input
        ps.setString(4, satuan);
        ps.setDouble(5, harga);
        ps.setInt(6, jumlah);
        ps.executeUpdate();
        ResultSet rs = ps.getGeneratedKeys();
        rs.next();
        barangId = rs.getInt(1);
    }
} 
else {
                // Update stok barang yang sudah ada
                try (PreparedStatement ps = conn.prepareStatement(sqlUpdateStok)) {
                    ps.setInt(1, jumlah);
                    ps.setDouble(2, harga);
                    ps.setInt(3, barangId);
                    ps.executeUpdate();
                }
            }

            // Simpan detail pembelian
            try (PreparedStatement ps = conn.prepareStatement(sqlDetail)) {
                ps.setInt(1, beliId);
                ps.setInt(2, barangId);
                ps.setInt(3, jumlah);
                ps.setDouble(4, harga);
                ps.setDouble(5, subtotal);
                ps.executeUpdate();
            }
        }

        conn.commit();
        conn.setAutoCommit(true);
        return true;

    } catch (SQLException e) {
        try { conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
        e.printStackTrace();
        return false;
    }
}

    public boolean simpan(int supplierId, int userId, Map<Barang, Integer> items) {
        String noFaktur = util.GenerateKode.generateNota("PB", "pembelian", "no_faktur");
        double total = items.entrySet().stream().mapToDouble(e -> e.getKey().getHargaBeli() * e.getValue()).sum();
        String sqlBeli = "INSERT INTO pembelian (no_faktur,supplier_id,total,status,user_id) VALUES (?,?,?,'diterima',?)";
        String sqlDetail = "INSERT INTO detail_pembelian (pembelian_id,barang_id,jumlah,harga_beli,subtotal) VALUES (?,?,?,?,?)";
        try {
            conn.setAutoCommit(false);
            int beliId;
            try (PreparedStatement ps = conn.prepareStatement(sqlBeli, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1,noFaktur); ps.setInt(2,supplierId);
                ps.setDouble(3,total); ps.setInt(4,userId);
                ps.executeUpdate();
                ResultSet rs = ps.getGeneratedKeys(); rs.next();
                beliId = rs.getInt(1);
            }
            try (PreparedStatement ps = conn.prepareStatement(sqlDetail)) {
                for (Map.Entry<Barang,Integer> e : items.entrySet()) {
                    ps.setInt(1,beliId); ps.setInt(2,e.getKey().getId());
                    ps.setInt(3,e.getValue()); ps.setDouble(4,e.getKey().getHargaBeli());
                    ps.setDouble(5,e.getKey().getHargaBeli()*e.getValue());
                    ps.addBatch();
                }
                ps.executeBatch();
            }
            // Update stok
            BarangDAO barangDAO = new BarangDAO();
            for (Map.Entry<Barang,Integer> e : items.entrySet()) {
                barangDAO.updateStok(e.getKey().getId(), e.getValue());
            }
            conn.commit(); conn.setAutoCommit(true);
            return true;
        } catch (SQLException e) {
            try { conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            e.printStackTrace(); return false;
        }
    }

    public ResultSet getRiwayat(String dari, String sampai) {
        String sql = "SELECT p.no_faktur, s.nama_supplier, p.tanggal, p.total, p.status " +
                     "FROM pembelian p LEFT JOIN supplier s ON p.supplier_id=s.id " +
                     "WHERE DATE(p.tanggal) BETWEEN ? AND ? ORDER BY p.tanggal DESC";
        try {
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1,dari); ps.setString(2,sampai);
            return ps.executeQuery();
        } catch (SQLException e) { e.printStackTrace(); return null; }
    }
}
