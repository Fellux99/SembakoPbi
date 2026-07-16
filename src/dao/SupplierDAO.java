package dao;

import database.DatabaseConnection;
import model.Supplier;
import java.sql.*;
import java.util.*;

public class SupplierDAO {
    private Connection conn = DatabaseConnection.getConnection();

    public List<Supplier> getAll() {
        List<Supplier> list = new ArrayList<>();
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM supplier ORDER BY nama_supplier")) {
            while (rs.next()) {
                Supplier s = new Supplier();
                s.setId(rs.getInt("id")); s.setKodeSupplier(rs.getString("kode_supplier"));
                s.setNamaSupplier(rs.getString("nama_supplier")); s.setAlamat(rs.getString("alamat"));
                s.setTelepon(rs.getString("telepon")); s.setEmail(rs.getString("email"));
                list.add(s);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public boolean tambah(Supplier s) {
        String sql = "INSERT INTO supplier (kode_supplier,nama_supplier,alamat,telepon,email) VALUES (?,?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1,s.getKodeSupplier()); ps.setString(2,s.getNamaSupplier());
            ps.setString(3,s.getAlamat()); ps.setString(4,s.getTelepon()); ps.setString(5,s.getEmail());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean update(Supplier s) {
        String sql = "UPDATE supplier SET nama_supplier=?,alamat=?,telepon=?,email=? WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1,s.getNamaSupplier()); ps.setString(2,s.getAlamat());
            ps.setString(3,s.getTelepon()); ps.setString(4,s.getEmail()); ps.setInt(5,s.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean hapus(int id) {
        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM supplier WHERE id=?")) {
            ps.setInt(1,id); return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }
}