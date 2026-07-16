package dao;

import database.DatabaseConnection;
import javax.swing.table.DefaultTableModel;
import java.sql.*;

public class LaporanDAO {
    private Connection conn = DatabaseConnection.getConnection();

    public DefaultTableModel getLaporanPenjualan(String dari, String sampai) {
        String[] cols = {"No Nota","Pelanggan","Tanggal","Total","Bayar","Kembalian","Sisa Hutang","Status"};
        DefaultTableModel m = new DefaultTableModel(cols,0){public boolean isCellEditable(int r,int c){return false;}};
        java.text.NumberFormat fmt = java.text.NumberFormat.getIntegerInstance(new java.util.Locale("id","ID"));
        String sql = "SELECT p.no_nota,pl.nama_pelanggan,p.tanggal,p.total,p.bayar,p.kembalian,p.status " +
                     "FROM penjualan p LEFT JOIN pelanggan pl ON p.pelanggan_id=pl.id " +
                     "WHERE DATE(p.tanggal) BETWEEN ? AND ? ORDER BY p.tanggal DESC";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1,dari); ps.setString(2,sampai);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
    double total = rs.getDouble("total");
    double bayar = rs.getDouble("bayar");
    double sisa  = total - bayar;
    m.addRow(new Object[]{
        rs.getString("no_nota"),rs.getString("nama_pelanggan"),
        rs.getTimestamp("tanggal"),total,bayar,
        rs.getDouble("kembalian"),
        sisa > 0 ? "Rp "+fmt.format(sisa) : "-",
        rs.getString("status")});
}
        } catch (SQLException e) { e.printStackTrace(); }
        return m;
    }

    public DefaultTableModel getLaporanPembelian(String dari, String sampai) {
        String[] cols = {"No Faktur","Supplier","Tanggal","Total","Status"};
        DefaultTableModel m = new DefaultTableModel(cols,0){public boolean isCellEditable(int r,int c){return false;}};
        String sql = "SELECT p.no_faktur,s.nama_supplier,p.tanggal,p.total,p.status " +
                     "FROM pembelian p LEFT JOIN supplier s ON p.supplier_id=s.id " +
                     "WHERE DATE(p.tanggal) BETWEEN ? AND ? ORDER BY p.tanggal DESC";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1,dari); ps.setString(2,sampai);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) m.addRow(new Object[]{
                rs.getString("no_faktur"),rs.getString("nama_supplier"),
                rs.getTimestamp("tanggal"),rs.getDouble("total"),rs.getString("status")});
        } catch (SQLException e) { e.printStackTrace(); }
        return m;
    }

    public DefaultTableModel getLaporanStok() {
        String[] cols = {"Kode","Nama Barang","Kategori","Satuan","Stok","Min Stok","Status"};
        DefaultTableModel m = new DefaultTableModel(cols,0){public boolean isCellEditable(int r,int c){return false;}};
        String sql = "SELECT b.kode_barang,b.nama_barang,k.nama_kategori,b.satuan,b.stok,b.stok_minimum, " +
                     "CASE WHEN b.stok<=b.stok_minimum THEN 'KRITIS' ELSE 'AMAN' END AS status " +
                     "FROM barang b LEFT JOIN kategori k ON b.kategori_id=k.id ORDER BY b.nama_barang";
        try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) m.addRow(new Object[]{
                rs.getString("kode_barang"),rs.getString("nama_barang"),
                rs.getString("nama_kategori"),rs.getString("satuan"),
                rs.getInt("stok"),rs.getInt("stok_minimum"),rs.getString("status")});
        } catch (SQLException e) { e.printStackTrace(); }
        return m;
    }

    public double getTotalPenjualan(String dari, String sampai) {
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT SUM(total) FROM penjualan WHERE DATE(tanggal) BETWEEN ? AND ? AND status='lunas'")) {
            ps.setString(1,dari); ps.setString(2,sampai);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getDouble(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    public double getTotalPembelian(String dari, String sampai) {
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT SUM(total) FROM pembelian WHERE DATE(tanggal) BETWEEN ? AND ? AND status='diterima'")) {
            ps.setString(1,dari); ps.setString(2,sampai);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getDouble(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }
}