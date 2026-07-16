package ui;

import dao.MenuDAO;
import dao.TransaksiDAO;
import model.Menu;
import util.SessionManager;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.NumberFormat;
import java.util.*;
import java.util.List;

public class PembeliPanel extends JPanel {

    private MenuDAO menuDAO = new MenuDAO();
    private TransaksiDAO transaksiDAO = new TransaksiDAO();
    private JTable tabelMenu, tabelKeranjang;
    private DefaultTableModel modelMenu, modelKeranjang;
    private JTextField txtJumlah;
    private JLabel lblTotal;
    private Map<Menu, Integer> keranjang = new LinkedHashMap<>();
    private List<Menu> daftarMenu = new ArrayList<>();
    public void refreshCombo() {
    muatMenu();
    
}

    public PembeliPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Header sambutan
        JLabel lblSambutan = new JLabel(
            "Halo, " + SessionManager.getCurrentUser().getNamaLengkap() + "! Silakan pilih menu.",
            SwingConstants.CENTER);
        lblSambutan.setFont(new Font("Arial", Font.BOLD, 14));
        lblSambutan.setForeground(new Color(44, 62, 80));
        lblSambutan.setBorder(BorderFactory.createEmptyBorder(0, 0, 5, 0));

        // Panel kiri: daftar menu
        String[] colsMenu = {"Nama Menu", "Kategori", "Harga", "Stok"};
        modelMenu = new DefaultTableModel(colsMenu, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tabelMenu = new JTable(modelMenu);
        tabelMenu.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabelMenu.setRowHeight(25);

        JPanel panelKiri = new JPanel(new BorderLayout(5, 5));
        panelKiri.setBorder(BorderFactory.createTitledBorder("Daftar Menu Tersedia"));

        JTextField txtCari = new JTextField();
        txtCari.setToolTipText("Cari menu...");
        txtCari.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createTitledBorder("🔍 Cari"),
            BorderFactory.createEmptyBorder(2, 5, 2, 5)));

        txtCari.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { filterMenu(txtCari.getText()); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { filterMenu(txtCari.getText()); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { filterMenu(txtCari.getText()); }
        });

        panelKiri.add(txtCari, BorderLayout.NORTH);
        panelKiri.add(new JScrollPane(tabelMenu), BorderLayout.CENTER);

        JPanel panelPesan = new JPanel(new FlowLayout(FlowLayout.LEFT));
        txtJumlah = new JTextField("1", 5);
        JButton btnTambah = new JButton("+ Tambah ke Keranjang");
        btnTambah.setBackground(new Color(52, 152, 219));
        btnTambah.setForeground(Color.WHITE);
        panelPesan.add(new JLabel("Jumlah:"));
        panelPesan.add(txtJumlah);
        panelPesan.add(btnTambah);
        panelKiri.add(panelPesan, BorderLayout.SOUTH);

        // Panel kanan: keranjang
        String[] colsKeranjang = {"Menu", "Harga", "Jumlah", "Subtotal"};
        modelKeranjang = new DefaultTableModel(colsKeranjang, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tabelKeranjang = new JTable(modelKeranjang);
        tabelKeranjang.setRowHeight(25);

        JPanel panelKanan = new JPanel(new BorderLayout(5, 5));
        panelKanan.setBorder(BorderFactory.createTitledBorder("Keranjang Belanja"));
        panelKanan.add(new JScrollPane(tabelKeranjang), BorderLayout.CENTER);

        lblTotal = new JLabel("Total: Rp 0", SwingConstants.RIGHT);
        lblTotal.setFont(new Font("Arial", Font.BOLD, 16));
        lblTotal.setForeground(new Color(39, 174, 96));

        JButton btnHapusItem = new JButton("🗑️ Hapus Item");
JButton btnBayar     = new JButton("💳 PESAN & BAYAR");
JButton btnReset     = new JButton("🔄 Reset");

btnBayar.setBackground(new Color(39, 174, 96));
btnBayar.setForeground(Color.WHITE);
btnBayar.setFont(new Font("Segoe UI Emoji", Font.BOLD, 13));


JPanel panelTotal = new JPanel(new FlowLayout(FlowLayout.RIGHT));
panelTotal.add(lblTotal);


JPanel panelBtnKeranjang = new JPanel(new FlowLayout(FlowLayout.RIGHT));
panelBtnKeranjang.add(btnHapusItem);
panelBtnKeranjang.add(btnReset);
panelBtnKeranjang.add(btnBayar);


// Panel pembayaran
JPanel bayarPanel = new JPanel(new GridLayout(3, 2, 5, 5));
bayarPanel.setBorder(BorderFactory.createTitledBorder("Pembayaran"));

JTextField txtBayarPembeli = new JTextField();
JLabel lblKembalianPembeli = new JLabel("Rp 0", SwingConstants.RIGHT);
lblKembalianPembeli.setFont(new Font("Arial", Font.BOLD, 13));

txtBayarPembeli.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
    public void insertUpdate(javax.swing.event.DocumentEvent e) {
        hitungKembalianPembeli(txtBayarPembeli, lblKembalianPembeli);
    }
    public void removeUpdate(javax.swing.event.DocumentEvent e) {
        hitungKembalianPembeli(txtBayarPembeli, lblKembalianPembeli);
    }
    public void changedUpdate(javax.swing.event.DocumentEvent e) {}
});

bayarPanel.add(new JLabel("Total:"));      bayarPanel.add(lblTotal);
bayarPanel.add(new JLabel("Uang Bayar:")); bayarPanel.add(txtBayarPembeli);
bayarPanel.add(new JLabel("Kembalian:"));  bayarPanel.add(lblKembalianPembeli);


panelBtnKeranjang.add(btnHapusItem);
panelBtnKeranjang.add(btnReset);
panelBtnKeranjang.add(btnBayar);

JPanel panelAksiKeranjang = new JPanel(new BorderLayout());
panelAksiKeranjang.add(bayarPanel, BorderLayout.CENTER);
panelAksiKeranjang.add(panelBtnKeranjang, BorderLayout.SOUTH);
panelKanan.add(panelAksiKeranjang, BorderLayout.SOUTH);

        // Split panel
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, panelKiri, panelKanan);
        splitPane.setDividerLocation(450);
        splitPane.setResizeWeight(0.55);

        add(lblSambutan, BorderLayout.NORTH);
        add(splitPane, BorderLayout.CENTER);

        // Actions
        btnTambah.addActionListener(e -> tambahKeranjang());
        btnHapusItem.addActionListener(e -> hapusItem());
        btnReset.addActionListener(e -> resetKeranjang());
        btnBayar.addActionListener(e -> prosesBayar());

        muatMenu();
    }

    private void muatMenu() {
        daftarMenu = menuDAO.getAllMenu();
        filterMenu("");
    }

    private void filterMenu(String keyword) {
        modelMenu.setRowCount(0);
        NumberFormat fmt = NumberFormat.getIntegerInstance(new Locale("id", "ID"));
        for (Menu m : daftarMenu) {
            if (m.getStok() > 0 &&
                (keyword.isEmpty() || m.getNamaMenu().toLowerCase().contains(keyword.toLowerCase())
                    || m.getKategori().toLowerCase().contains(keyword.toLowerCase()))) {
                modelMenu.addRow(new Object[]{
                    m.getNamaMenu(), m.getKategori(),
                    "Rp " + fmt.format(m.getHarga()), m.getStok()
                });
            }
        }
    }

    private void tambahKeranjang() {
        int row = tabelMenu.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Pilih menu terlebih dahulu!"); return; }

        String namaMenu = (String) modelMenu.getValueAt(row, 0);
        Menu menu = daftarMenu.stream()
            .filter(m -> m.getNamaMenu().equals(namaMenu) && m.getStok() > 0)
            .findFirst().orElse(null);
        if (menu == null) return;

        int jumlah;
        try { jumlah = Integer.parseInt(txtJumlah.getText()); }
        catch (NumberFormatException e) { JOptionPane.showMessageDialog(this, "Jumlah harus angka!"); return; }
        if (jumlah <= 0) { JOptionPane.showMessageDialog(this, "Jumlah minimal 1!"); return; }

        int sudah = keranjang.getOrDefault(menu, 0);
        if (sudah + jumlah > menu.getStok()) {
            JOptionPane.showMessageDialog(this, "Stok tidak cukup! Tersedia: " + menu.getStok());
            return;
        }

        keranjang.merge(menu, jumlah, Integer::sum);
        refreshKeranjang();
    }

    private void hapusItem() {
        int row = tabelKeranjang.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Pilih item yang ingin dihapus!"); return; }
        String nama = (String) modelKeranjang.getValueAt(row, 0);
        keranjang.keySet().removeIf(m -> m.getNamaMenu().equals(nama));
        refreshKeranjang();
    }

    private void resetKeranjang() {
        keranjang.clear();
        refreshKeranjang();
        txtJumlah.setText("1");
    }

    private void prosesBayar() {
        if (keranjang.isEmpty()) { JOptionPane.showMessageDialog(this, "Keranjang masih kosong!"); return; }

        double total = hitungTotal();
        NumberFormat fmt = NumberFormat.getIntegerInstance(new Locale("id", "ID"));
        int konfirm = JOptionPane.showConfirmDialog(this,
            "Total belanja: Rp " + fmt.format(total) + "\nKonfirmasi pesanan?",
            "Konfirmasi", JOptionPane.YES_NO_OPTION);

        if (konfirm == JOptionPane.YES_OPTION) {
            String namaPembeli = SessionManager.getCurrentUser().getNamaLengkap();

            for (Map.Entry<Menu, Integer> entry : keranjang.entrySet()) {
                menuDAO.kurangiStok(entry.getKey().getId(), entry.getValue());
            }

            if (transaksiDAO.simpanTransaksi(namaPembeli, total, keranjang)) {
                JOptionPane.showMessageDialog(this,
                    "✅ Pesanan berhasil!\nTotal: Rp " + fmt.format(total) +
                    "\nSilakan ambil pesanan Anda di kasir.",
                    "Pesanan Berhasil", JOptionPane.INFORMATION_MESSAGE);
                keranjang.clear();
                refreshKeranjang();
                muatMenu();
            } else {
                JOptionPane.showMessageDialog(this, "Gagal memproses pesanan!");
            }
        }
    }

    private void refreshKeranjang() {
        modelKeranjang.setRowCount(0);
        NumberFormat fmt = NumberFormat.getIntegerInstance(new Locale("id", "ID"));
        for (Map.Entry<Menu, Integer> e : keranjang.entrySet()) {
            double subtotal = e.getKey().getHarga() * e.getValue();
            modelKeranjang.addRow(new Object[]{
                e.getKey().getNamaMenu(),
                "Rp " + fmt.format(e.getKey().getHarga()),
                e.getValue(),
                "Rp " + fmt.format(subtotal)
            });
        }
        lblTotal.setText("Total: Rp " + fmt.format(hitungTotal()));
    }

    private double hitungTotal() {
        return keranjang.entrySet().stream()
            .mapToDouble(e -> e.getKey().getHarga() * e.getValue()).sum();
    }
    private void hitungKembalianPembeli(JTextField txtBayar, JLabel lblKembalian) {
    NumberFormat fmt = NumberFormat.getIntegerInstance(new Locale("id", "ID"));
    try {
        double bayar     = Double.parseDouble(txtBayar.getText().replaceAll("[^0-9]", ""));
        double total     = hitungTotal();
        double kembalian = bayar - total;
        if (kembalian >= 0) {
            lblKembalian.setText("Rp " + fmt.format(kembalian));
            lblKembalian.setForeground(new Color(39, 174, 96));
        } else {
            lblKembalian.setText("Kurang: Rp " + fmt.format(Math.abs(kembalian)));
            lblKembalian.setForeground(Color.RED);
        }
    } catch (Exception e) {
        lblKembalian.setText("Rp 0");
        lblKembalian.setForeground(Color.BLACK);
    }
}
}