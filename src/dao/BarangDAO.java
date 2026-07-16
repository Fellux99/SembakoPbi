package dao;

import database.DatabaseConnection;
import model.Barang;
import java.sql.*;
import java.util.*;

public class BarangDAO {
    private Connection conn = DatabaseConnection.getConnection();

    public List<Barang> getAll() {
        List<Barang> list = new ArrayList<>();
        String sql = "SELECT b.*, k.nama_kategori FROM barang b LEFT JOIN kategori k ON b.kategori_id=k.id ORDER BY b.nama_barang";
        try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                Barang b = new Barang();
                b.setId(rs.getInt("id"));
                b.setKodeBarang(rs.getString("kode_barang"));
                b.setNamaBarang(rs.getString("nama_barang"));
                b.setKategoriId(rs.getInt("kategori_id"));
                b.setNamaKategori(rs.getString("nama_kategori"));
                b.setSatuan(rs.getString("satuan"));
                b.setHargaBeli(rs.getDouble("harga_beli"));
                b.setHargaJual(rs.getDouble("harga_jual"));
                b.setStok(rs.getInt("stok"));
                b.setStokMinimum(rs.getInt("stok_minimum"));
                list.add(b);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<Barang> getStokRendah() {
        List<Barang> list = new ArrayList<>();
        String sql = "SELECT b.*, k.nama_kategori FROM barang b LEFT JOIN kategori k ON b.kategori_id=k.id WHERE b.stok <= b.stok_minimum";
        try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                Barang b = new Barang();
                b.setId(rs.getInt("id"));
                b.setKodeBarang(rs.getString("kode_barang"));
                b.setNamaBarang(rs.getString("nama_barang"));
                b.setNamaKategori(rs.getString("nama_kategori"));
                b.setStok(rs.getInt("stok"));
                b.setStokMinimum(rs.getInt("stok_minimum"));
                list.add(b);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public boolean tambah(Barang b) {
        String sql = "INSERT INTO barang (kode_barang,nama_barang,kategori_id,satuan,harga_beli,harga_jual,stok,stok_minimum) VALUES (?,?,?,?,?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, b.getKodeBarang()); ps.setString(2, b.getNamaBarang());
            ps.setInt(3, b.getKategoriId()); ps.setString(4, b.getSatuan());
            ps.setDouble(5, b.getHargaBeli()); ps.setDouble(6, b.getHargaJual());
            ps.setInt(7, b.getStok()); ps.setInt(8, b.getStokMinimum());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean update(Barang b) {
        String sql = "UPDATE barang SET nama_barang=?,kategori_id=?,satuan=?,harga_beli=?,harga_jual=?,stok_minimum=? WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, b.getNamaBarang()); ps.setInt(2, b.getKategoriId());
            ps.setString(3, b.getSatuan()); ps.setDouble(4, b.getHargaBeli());
            ps.setDouble(5, b.getHargaJual()); ps.setInt(6, b.getStokMinimum());
            ps.setInt(7, b.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean hapus(int id) {
        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM barang WHERE id=?")) {
            ps.setInt(1, id); return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean updateStok(int barangId, int jumlah) {
        try (PreparedStatement ps = conn.prepareStatement("UPDATE barang SET stok=stok+? WHERE id=?")) {
            ps.setInt(1, jumlah); ps.setInt(2, barangId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public Map<Integer, String> getKategoriMap() {
        Map<Integer, String> map = new LinkedHashMap<>();
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM kategori ORDER BY nama_kategori")) {
            while (rs.next()) map.put(rs.getInt("id"), rs.getString("nama_kategori"));
        } catch (SQLException e) { e.printStackTrace(); }
        return map;
    }
}