package dao;

import database.DatabaseConnection;
import model.Menu;
import model.Transaksi;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class TransaksiDAO {
    private Connection conn = DatabaseConnection.getConnection();

    public boolean simpanTransaksi(String namaPembeli, double total, Map<Menu, Integer> keranjang) {
        String sqlTransaksi = "INSERT INTO transaksi (nama_pembeli, total) VALUES (?,?)";
        String sqlDetail = "INSERT INTO detail_transaksi (transaksi_id, menu_id, jumlah, subtotal) VALUES (?,?,?,?)";

        try {
            conn.setAutoCommit(false);

            int transaksiId;
            try (PreparedStatement ps = conn.prepareStatement(sqlTransaksi, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, namaPembeli);
                ps.setDouble(2, total);
                ps.executeUpdate();
                ResultSet rs = ps.getGeneratedKeys();
                rs.next();
                transaksiId = rs.getInt(1);
            }

            try (PreparedStatement ps = conn.prepareStatement(sqlDetail)) {
                for (Map.Entry<Menu, Integer> entry : keranjang.entrySet()) {
                    ps.setInt(1, transaksiId);
                    ps.setInt(2, entry.getKey().getId());
                    ps.setInt(3, entry.getValue());
                    ps.setDouble(4, entry.getKey().getHarga() * entry.getValue());
                    ps.addBatch();
                }
                ps.executeBatch();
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

    public List<Transaksi> getAllTransaksi() {
        List<Transaksi> list = new ArrayList<>();
        String sql = "SELECT * FROM transaksi ORDER BY tanggal DESC";
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Transaksi(
                    rs.getInt("id"),
                    rs.getTimestamp("tanggal"),
                    rs.getDouble("total"),
                    rs.getString("nama_pembeli")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
}