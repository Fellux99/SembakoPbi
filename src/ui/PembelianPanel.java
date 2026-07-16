package ui;

import dao.BarangDAO;
import dao.PembelianDAO;
import dao.SupplierDAO;
import model.Supplier;
import util.SessionManager;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Map; 

public class PembelianPanel extends JPanel {
    private BarangDAO barangDAO = new BarangDAO();
    private PembelianDAO pembelianDAO = new PembelianDAO();
    private SupplierDAO supplierDAO = new SupplierDAO();

    private JComboBox<Supplier> cmbSupplier;
    private JTextField txtNamaBarang, txtJumlah, txtHargaBeli, txtSatuan;
private JComboBox<String> cmbKategori;
    private JTable tabelItem;
    private DefaultTableModel modelItem;
    private JLabel lblTotal;

    // Simpan item sebagai List of Object[]
    private List<Object[]> items = new ArrayList<>();
    // {namaBarang, jumlah, hargaBeli}

    public PembelianPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Form input
        JPanel top = new JPanel(new GridBagLayout());
        top.setBorder(BorderFactory.createTitledBorder("Input Pembelian dari Supplier"));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 8, 6, 8);
        g.fill = GridBagConstraints.HORIZONTAL;

        cmbSupplier   = new JComboBox<>();
       txtNamaBarang = new JTextField();
txtJumlah     = new JTextField("1");
txtHargaBeli  = new JTextField();
txtSatuan     = new JTextField();
cmbKategori   = new JComboBox<>();
muatKategori();
txtSatuan.setToolTipText("contoh: Kg, Karung, Bungkus, Botol");
        muatSupplier();

        JButton btnTambah = new JButton("+ Tambah Item");
        btnTambah.setBackground(new Color(52, 152, 219));
        btnTambah.setForeground(Color.WHITE);
        btnTambah.setPreferredSize(new Dimension(150, 30));

      // Baris 1: Supplier & Nama Barang
g.gridx=0; g.gridy=0; g.weightx=0.1;
top.add(new JLabel("Supplier:"), g);
g.gridx=1; g.weightx=0.4;
top.add(cmbSupplier, g);
g.gridx=2; g.weightx=0.1;
top.add(new JLabel("Nama Barang:"), g);
g.gridx=3; g.weightx=0.4;
top.add(txtNamaBarang, g);

// Baris 2: Jumlah & Harga Beli
g.gridx=0; g.gridy=1; g.weightx=0.1;
top.add(new JLabel("Jumlah:"), g);
g.gridx=1; g.weightx=0.4;
top.add(txtJumlah, g);
g.gridx=2; g.weightx=0.1;
top.add(new JLabel("Harga Beli:"), g);
g.gridx=3; g.weightx=0.4;
top.add(txtHargaBeli, g);

// Baris 3: Satuan & Tombol
// Baris 3: Satuan & Kategori
g.gridx=0; g.gridy=2; g.weightx=0.1;
g.fill=GridBagConstraints.HORIZONTAL;
g.anchor=GridBagConstraints.WEST;
top.add(new JLabel("Satuan:"), g);
g.gridx=1; g.weightx=0.4;
top.add(txtSatuan, g);
g.gridx=2; g.weightx=0.1;
top.add(new JLabel("Kategori:"), g);
g.gridx=3; g.weightx=0.4;
g.fill=GridBagConstraints.HORIZONTAL;
top.add(cmbKategori, g);

// Baris 4: Tombol
g.gridx=3; g.gridy=3; g.weightx=0;
g.anchor=GridBagConstraints.EAST;
g.fill=GridBagConstraints.NONE;
top.add(btnTambah, g);

        // Tabel item
       String[] cols = {"Nama Barang", "Kategori", "Satuan", "Harga Beli", "Jumlah", "Subtotal"};
        modelItem = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tabelItem = new JTable(modelItem);
        tabelItem.setRowHeight(24);

        // Panel bawah
        lblTotal = new JLabel("Total: Rp 0", SwingConstants.LEFT);
        lblTotal.setFont(new Font("Arial", Font.BOLD, 15));
        lblTotal.setForeground(new Color(27, 94, 32));

        JButton btnHapus  = new JButton("Hapus Item");
        JButton btnReset  = new JButton("Reset");
        JButton btnSimpan = new JButton("SIMPAN PEMBELIAN");

        btnSimpan.setBackground(new Color(27, 94, 32));
        btnSimpan.setForeground(Color.WHITE);
        btnSimpan.setFont(new Font("Arial", Font.BOLD, 13));

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnPanel.add(btnHapus);
        btnPanel.add(btnReset);
        btnPanel.add(btnSimpan);

        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.add(lblTotal, BorderLayout.WEST);
        bottomPanel.add(btnPanel, BorderLayout.EAST);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(tabelItem), BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        // Actions
        btnTambah.addActionListener(e -> tambahItem());
        btnHapus.addActionListener(e -> hapusItem());
        btnReset.addActionListener(e -> reset());
        btnSimpan.addActionListener(e -> simpanPembelian());
    }

    private void muatSupplier() {
        cmbSupplier.removeAllItems();
        for (Supplier s : supplierDAO.getAll()) cmbSupplier.addItem(s);
    }

    public void refreshCombo() {
        muatSupplier();
    }

    private void tambahItem() {
        String nama = txtNamaBarang.getText().trim();
        if (nama.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nama barang harus diisi!"); return;
        }
        int jumlah;
        double harga;
        try {
            jumlah = Integer.parseInt(txtJumlah.getText().trim());
            harga  = Double.parseDouble(txtHargaBeli.getText().trim());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Jumlah dan Harga harus angka!"); return;
        }
        if (jumlah <= 0 || harga <= 0) {
            JOptionPane.showMessageDialog(this, "Jumlah dan Harga harus lebih dari 0!"); return;
        }

       String satuan    = txtSatuan.getText().trim();
String kategori  = (String) cmbKategori.getSelectedItem();
double subtotal  = jumlah * harga;
// Pastikan subtotal disimpan sebagai Double
items.add(new Object[]{
    nama,              // [0] String
    satuan,            // [1] String
    kategori,          // [2] String
    (int) jumlah,      // [3] Integer
    (double) harga,    // [4] Double
    (double) subtotal  // [5] Double ← INI YANG PENTING
});
refresh();

txtNamaBarang.setText("");
txtJumlah.setText("1");
txtHargaBeli.setText("");
txtSatuan.setText("");
txtNamaBarang.requestFocus();
    }

    private void hapusItem() {
        int row = tabelItem.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih item yang ingin dihapus!"); return;
        }
        items.remove(row);
        refresh();
    }

   private void reset() {
    items.clear();
    modelItem.setRowCount(0);
    lblTotal.setText("Total: Rp 0");
    txtNamaBarang.setText("");
    txtJumlah.setText("1");
    txtHargaBeli.setText("");
    txtSatuan.setText("");
    cmbKategori.setSelectedIndex(0);
    muatSupplier();
}
    private void refresh() {
        modelItem.setRowCount(0);
        NumberFormat fmt = NumberFormat.getIntegerInstance(new java.util.Locale("id", "ID"));
       for (Object[] item : items) {
    modelItem.addRow(new Object[]{
        item[0],                       // Nama Barang
        item[2],                       // Kategori
        item[1],                       // Satuan
        "Rp " + fmt.format(item[4]),   // Harga Beli
        item[3],                       // Jumlah
        "Rp " + fmt.format(item[5])    // Subtotal
    });
}
double total = items.stream().mapToDouble(i -> (double) i[5]).sum();
        lblTotal.setText("Total: Rp " + fmt.format(total));
    }

    private void simpanPembelian() {
        if (items.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Item masih kosong!"); return;
        }
        Supplier s = (Supplier) cmbSupplier.getSelectedItem();
        if (s == null) {
            JOptionPane.showMessageDialog(this, "Pilih supplier terlebih dahulu!"); return;
        }

        double total = items.stream().mapToDouble(i -> ((Number) i[5]).doubleValue()).sum();
        NumberFormat fmt = NumberFormat.getIntegerInstance(new java.util.Locale("id", "ID"));

        int konfirm = JOptionPane.showConfirmDialog(this,
            "Supplier : " + s.getNamaSupplier() + "\n" +
            "Total    : Rp " + fmt.format(total) + "\n" +
            "Simpan pembelian ini?",
            "Konfirmasi", JOptionPane.YES_NO_OPTION);

        if (konfirm == JOptionPane.YES_OPTION) {
            if (pembelianDAO.simpanBebas(s.getId(),
                    SessionManager.getCurrentUser().getId(), items)) {
                JOptionPane.showMessageDialog(this,
                    "Pembelian berhasil disimpan!\nTotal: Rp " + fmt.format(total));
                reset();
           } else {
    JOptionPane.showMessageDialog(this, 
        "Gagal menyimpan pembelian!\nCek output NetBeans untuk detail error.",
        "Error", JOptionPane.ERROR_MESSAGE);
}
        }
    }
    private void muatKategori() {
    cmbKategori.removeAllItems();
    BarangDAO barangDAO = new BarangDAO();
    Map<Integer, String> kategoriMap = barangDAO.getKategoriMap();
    for (String nama : kategoriMap.values()) {
        cmbKategori.addItem(nama);
    }
}
}