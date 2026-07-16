package dao;

import database.DatabaseConnection;
import model.Pelanggan;
import java.sql.*;
import java.util.*;

public class PelangganDAO {
    private Connection conn = DatabaseConnection.getConnection();

    public List<Pelanggan> getAll() {
        List<Pelanggan> list = new ArrayList<>();
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM pelanggan ORDER BY nama_pelanggan")) {
            while (rs.next()) {
                Pelanggan p = new Pelanggan();
                p.setId(rs.getInt("id")); p.setKodePelanggan(rs.getString("kode_pelanggan"));
                p.setNamaPelanggan(rs.getString("nama_pelanggan")); p.setAlamat(rs.getString("alamat"));
                p.setTelepon(rs.getString("telepon"));
                list.add(p);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public boolean tambah(Pelanggan p) {
        String sql = "INSERT INTO pelanggan (kode_pelanggan,nama_pelanggan,alamat,telepon) VALUES (?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1,p.getKodePelanggan()); ps.setString(2,p.getNamaPelanggan());
            ps.setString(3,p.getAlamat()); ps.setString(4,p.getTelepon());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean update(Pelanggan p) {
        String sql = "UPDATE pelanggan SET nama_pelanggan=?,alamat=?,telepon=? WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1,p.getNamaPelanggan()); ps.setString(2,p.getAlamat());
            ps.setString(3,p.getTelepon()); ps.setInt(4,p.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean hapus(int id) {
        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM pelanggan WHERE id=?")) {
            ps.setInt(1,id); return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }
}