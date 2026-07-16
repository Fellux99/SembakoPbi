package dao;

import database.DatabaseConnection;
import model.User;
import java.sql.*;
import java.util.*;

public class UserDAO {
    private Connection conn = DatabaseConnection.getConnection();

    public User login(String username, String password) {
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT * FROM users WHERE username=? AND password=? AND aktif=1")) {
            ps.setString(1,username); ps.setString(2,password);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                User u = new User(rs.getInt("id"),rs.getString("username"),
                    rs.getString("nama_lengkap"),rs.getString("role"),rs.getBoolean("aktif"));
                u.setPassword(rs.getString("password"));
                return u;
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public List<User> getAll() {
        List<User> list = new ArrayList<>();
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM users ORDER BY role")) {
            while (rs.next()) {
                User u = new User(rs.getInt("id"),rs.getString("username"),
                    rs.getString("nama_lengkap"),rs.getString("role"),rs.getBoolean("aktif"));
                u.setPassword(rs.getString("password"));
                list.add(u);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public boolean tambah(User u) {
        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO users (username,password,nama_lengkap,role,aktif) VALUES (?,?,?,?,?)")) {
            ps.setString(1,u.getUsername()); ps.setString(2,u.getPassword());
            ps.setString(3,u.getNamaLengkap()); ps.setString(4,u.getRole());
            ps.setBoolean(5,u.isAktif());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean update(User u) {
    try (PreparedStatement ps = conn.prepareStatement(
            "UPDATE users SET username=?,nama_lengkap=?,password=?,role=?,aktif=? WHERE id=?")) {
        ps.setString(1, u.getUsername());
        ps.setString(2, u.getNamaLengkap());
        ps.setString(3, u.getPassword());
        ps.setString(4, u.getRole());
        ps.setBoolean(5, u.isAktif());
        ps.setInt(6, u.getId());
        return ps.executeUpdate() > 0;
    } catch (SQLException e) { e.printStackTrace(); return false; }
}

    public boolean hapus(int id) {
        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM users WHERE id=?")) {
            ps.setInt(1,id); return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }
}