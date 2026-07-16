package dao;

import database.DatabaseConnection;
import model.Barang;
import java.sql.*;
import java.util.*;

public class PenjualanDAO {
    private Connection conn = DatabaseConnection.getConnection();

    public boolean simpan(int pelangganId, double total, double bayar, double kembalian, String status, int userId, Map<Barang, Integer> keranjang) {
    String noNota = util.GenerateKode.generateNota("NJ", "penjualan", "no_nota");
    String sqlJual = "INSERT INTO penjualan (no_nota,pelanggan_id,total,bayar,kembalian,status,user_id) VALUES (?,?,?,?,?,?,?)";
        String sqlDetail = "INSERT INTO detail_penjualan (penjualan_id,barang_id,jumlah,harga_jual,subtotal) VALUES (?,?,?,?,?)";
        try {
            conn.setAutoCommit(false);
            int jualId;
            try (PreparedStatement ps = conn.prepareStatement(sqlJual, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1,noNota); ps.setInt(2,pelangganId);
ps.setDouble(3,total); ps.setDouble(4,bayar);
ps.setDouble(5,kembalian); ps.setString(6,status); ps.setInt(7,userId);
                ps.executeUpdate();
                ResultSet rs = ps.getGeneratedKeys(); rs.next();
                jualId = rs.getInt(1);
            }
            try (PreparedStatement ps = conn.prepareStatement(sqlDetail)) {
                for (Map.Entry<Barang,Integer> e : keranjang.entrySet()) {
                    ps.setInt(1,jualId); ps.setInt(2,e.getKey().getId());
                    ps.setInt(3,e.getValue()); ps.setDouble(4,e.getKey().getHargaJual());
                    ps.setDouble(5,e.getKey().getHargaJual()*e.getValue());
                    ps.addBatch();
                }
                ps.executeBatch();
            }
            conn.commit(); conn.setAutoCommit(true);
            return true;
        } catch (SQLException e) {
            try { conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            e.printStackTrace(); return false;
        }
    }

    public java.sql.ResultSet getRiwayat(String dari, String sampai) {
        String sql = "SELECT p.no_nota, pl.nama_pelanggan, p.tanggal, p.total, p.bayar, p.kembalian, p.status " +
                     "FROM penjualan p LEFT JOIN pelanggan pl ON p.pelanggan_id=pl.id " +
                     "WHERE DATE(p.tanggal) BETWEEN ? AND ? ORDER BY p.tanggal DESC";
        try {
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1,dari); ps.setString(2,sampai);
            return ps.executeQuery();
        } catch (SQLException e) { e.printStackTrace(); return null; }
    }
}