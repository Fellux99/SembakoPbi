package dao;

import database.DatabaseConnection;
import model.Menu;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MenuDAO {
    private Connection conn = DatabaseConnection.getConnection();

    public List<Menu> getAllMenu() {
        List<Menu> list = new ArrayList<>();
        String sql = "SELECT * FROM menu";
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Menu(
                    rs.getInt("id"),
                    rs.getString("nama_menu"),
                    rs.getString("kategori"),
                    rs.getDouble("harga"),
                    rs.getInt("stok")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean tambahMenu(Menu m) {
        String sql = "INSERT INTO menu (nama_menu, kategori, harga, stok) VALUES (?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, m.getNamaMenu());
            ps.setString(2, m.getKategori());
            ps.setDouble(3, m.getHarga());
            ps.setInt(4, m.getStok());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateMenu(Menu m) {
        String sql = "UPDATE menu SET nama_menu=?, kategori=?, harga=?, stok=? WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, m.getNamaMenu());
            ps.setString(2, m.getKategori());
            ps.setDouble(3, m.getHarga());
            ps.setInt(4, m.getStok());
            ps.setInt(5, m.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean hapusMenu(int id) {
        String sql = "DELETE FROM menu WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    public boolean isMenuTerpakai(int menuId) {
        String sql = "SELECT COUNT(*) FROM detail_transaksi WHERE menu_id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, menuId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1) > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean nonaktifkanMenu(int menuId) {
        String sql = "UPDATE menu SET stok = 0 WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, menuId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean kurangiStok(int menuId, int jumlah) {
        String sql = "UPDATE menu SET stok = stok - ? WHERE id = ? AND stok >= ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, jumlah);
            ps.setInt(2, menuId);
            ps.setInt(3, jumlah);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}