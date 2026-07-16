package ui;

import util.SessionManager;
import javax.swing.*;
import java.awt.*;
import java.awt.Component;
import ui.PenjualanPanel;
import ui.PembelianPanel;
import ui.BarangPanel;

public class MainFrame extends JFrame {
    public MainFrame() {
        String role = SessionManager.getCurrentUser().getRole();
        String nama = SessionManager.getCurrentUser().getNamaLengkap();

        setTitle("ERP Sembako PBI Palopo — " + nama + " [" + role.toUpperCase() + "]");
        setSize(1100, 700);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setExtendedState(JFrame.MAXIMIZED_BOTH);

        JTabbedPane tabs = new JTabbedPane();

        if (role.equals("pemilik")) {
            tabs.addTab("🛒 Penjualan",    new PenjualanPanel());
            tabs.addTab("📦 Pembelian",    new PembelianPanel());
            tabs.addTab("🏪 Stok Barang",  new StokPanel());
            tabs.addTab("🍚 Master Barang", new BarangPanel());
            tabs.addTab("🚚 Supplier",     new SupplierPanel());
            tabs.addTab("👥 Pelanggan",    new PelangganPanel());
            tabs.addTab("📊 Laporan",      new LaporanPanel());
            tabs.addTab("👤 Kelola User",  new UserPanel());
        } else if (role.equals("kasir")) {
            tabs.addTab("🛒 Penjualan",    new PenjualanPanel());
            tabs.addTab("👥 Pelanggan",    new PelangganPanel());
            tabs.addTab("🏪 Stok Barang",  new StokPanel());
            tabs.addTab("📊 Laporan",      new LaporanPanel());
        } else if (role.equals("gudang")) {
            tabs.addTab("📦 Pembelian",    new PembelianPanel());
            tabs.addTab("🏪 Stok Barang",  new StokPanel());
            tabs.addTab("🍚 Master Barang", new BarangPanel());
            tabs.addTab("🚚 Supplier",     new SupplierPanel());
            tabs.addTab("📊 Laporan",      new LaporanPanel());
        }

        JToolBar toolbar = new JToolBar();
        toolbar.setFloatable(false);
        toolbar.setBackground(new Color(27,94,32));
      JLabel lblInfo = new JLabel();
lblInfo.setForeground(Color.WHITE);
lblInfo.setFont(new Font("Segoe UI Emoji", Font.BOLD, 13));

// Update tanggal & jam setiap 1 detik
javax.swing.Timer timer = new javax.swing.Timer(1000, e -> {
    String tgl = new java.text.SimpleDateFormat(
        "EEEE, dd MMMM yyyy  |  HH:mm:ss",
        new java.util.Locale("id","ID"))
        .format(new java.util.Date());
    lblInfo.setText("  🏪 ERP PBI Palopo  |  👤 " + nama + 
        "  |  " + role.toUpperCase() + 
        "  |  " + tgl + "  ");
});
timer.start();
        JButton btnLogout = new JButton("🚪 Logout");
        btnLogout.setBackground(new Color(183,28,28));
        btnLogout.setForeground(Color.WHITE);
        btnLogout.setFocusPainted(false);
        btnLogout.addActionListener(e -> {
            if (JOptionPane.showConfirmDialog(this,"Yakin logout?","Konfirmasi",JOptionPane.YES_NO_OPTION)==0) {
                SessionManager.logout(); dispose(); new LoginFrame();
            }
        });
        toolbar.add(Box.createHorizontalGlue());
        toolbar.add(lblInfo); toolbar.add(btnLogout);
        toolbar.add(Box.createHorizontalStrut(10));

   tabs.addChangeListener(e -> {
    Component selected = tabs.getSelectedComponent();
    if (selected instanceof PenjualanPanel) {
        ((PenjualanPanel) selected).refreshCombo();
    } else if (selected instanceof PembelianPanel) {
        ((PembelianPanel) selected).refreshCombo();
    } else if (selected instanceof StokPanel) {
        ((StokPanel) selected).refresh();
    } else if (selected instanceof BarangPanel) {
        ((BarangPanel) selected).refresh();
    }
});

add(toolbar,BorderLayout.NORTH);
add(tabs,BorderLayout.CENTER);
setVisible(true);
    }
}