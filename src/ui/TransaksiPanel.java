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

public class TransaksiPanel extends JPanel {

    private MenuDAO menuDAO = new MenuDAO();
    private TransaksiDAO transaksiDAO = new TransaksiDAO();
    private JComboBox<Menu> cmbMenu;
    private JTextField txtJumlah, txtPembeli, txtBayar;
    private JTable tabelKeranjang;
    private DefaultTableModel modelKeranjang;
    private JLabel lblTotal, lblKembalian;
    private Map<Menu, Integer> keranjang = new LinkedHashMap<>();

    public TransaksiPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Panel input pesanan
        JPanel inputPanel = new JPanel(new GridLayout(4, 2, 5, 5));
        inputPanel.setBorder(BorderFactory.createTitledBorder("Input Pesanan"));

        cmbMenu    = new JComboBox<>();
        txtJumlah  = new JTextField("1");
        txtPembeli = new JTextField();

        muatMenu();

        JButton btnTambah = new JButton("+ Tambah ke Keranjang");
        btnTambah.setBackground(new Color(52, 152, 219));
        btnTambah.setForeground(Color.WHITE);

        inputPanel.add(new JLabel("Nama Pembeli:")); inputPanel.add(txtPembeli);
        inputPanel.add(new JLabel("Pilih Menu:"));   inputPanel.add(cmbMenu);
        inputPanel.add(new JLabel("Jumlah:"));       inputPanel.add(txtJumlah);
        inputPanel.add(new JLabel(""));              inputPanel.add(btnTambah);

        // Tabel keranjang
        String[] cols = {"Menu", "Harga Satuan", "Jumlah", "Subtotal"};
        modelKeranjang = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tabelKeranjang = new JTable(modelKeranjang);
        tabelKeranjang.setRowHeight(25);

        // Panel pembayaran
        JPanel bayarPanel = new JPanel(new GridLayout(3, 2, 5, 5));
        bayarPanel.setBorder(BorderFactory.createTitledBorder("Pembayaran"));

        txtBayar     = new JTextField();
        lblTotal     = new JLabel("Rp 0", SwingConstants.RIGHT);
        lblKembalian = new JLabel("Rp 0", SwingConstants.RIGHT);

        lblTotal.setFont(new Font("Arial", Font.BOLD, 14));
        lblTotal.setForeground(new Color(44, 62, 80));
        lblKembalian.setFont(new Font("Arial", Font.BOLD, 14));

        // Hitung kembalian realtime
        txtBayar.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { hitungKembalian(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { hitungKembalian(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) {}
        });

        bayarPanel.add(new JLabel("Total:"));       bayarPanel.add(lblTotal);
        bayarPanel.add(new JLabel("Uang Bayar:"));  bayarPanel.add(txtBayar);
        bayarPanel.add(new JLabel("Kembalian:"));   bayarPanel.add(lblKembalian);

        // Panel tombol
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnHapus = new JButton("Hapus Item");
        JButton btnReset = new JButton("Reset");
        JButton btnBayar = new JButton("BAYAR");

        btnBayar.setBackground(new Color(39, 174, 96));
        btnBayar.setForeground(Color.WHITE);
        btnBayar.setFont(new Font("Arial", Font.BOLD, 14));

        btnPanel.add(btnHapus);
        btnPanel.add(btnReset);
        btnPanel.add(btnBayar);

        // Panel selatan gabungan
        JPanel southPanel = new JPanel(new BorderLayout(5, 5));
        southPanel.add(bayarPanel, BorderLayout.CENTER);
        southPanel.add(btnPanel, BorderLayout.SOUTH);

        add(inputPanel, BorderLayout.NORTH);
        add(new JScrollPane(tabelKeranjang), BorderLayout.CENTER);
        add(southPanel, BorderLayout.SOUTH);

        // Actions
        btnTambah.addActionListener(e -> tambahKeranjang());
        btnHapus.addActionListener(e -> hapusItem());
        btnReset.addActionListener(e -> reset());
        btnBayar.addActionListener(e -> prosesBayar());
    }

    public void refreshCombo() { muatMenu(); }

    private void muatMenu() {
        cmbMenu.removeAllItems();
        for (Menu m : menuDAO.getAllMenu())
            if (m.getStok() > 0) cmbMenu.addItem(m);
    }

    private void tambahKeranjang() {
        Menu menu = (Menu) cmbMenu.getSelectedItem();
        if (menu == null) return;
        int jumlah;
        try { jumlah = Integer.parseInt(txtJumlah.getText()); }
        catch (NumberFormatException e) { JOptionPane.showMessageDialog(this, "Jumlah harus angka!"); return; }
        if (jumlah <= 0) { JOptionPane.showMessageDialog(this, "Jumlah minimal 1!"); return; }
        int sudah = keranjang.getOrDefault(menu, 0);
        if (sudah + jumlah > menu.getStok()) {
            JOptionPane.showMessageDialog(this, "Stok tidak cukup! Stok: " + menu.getStok()); return;
        }
        keranjang.merge(menu, jumlah, Integer::sum);
        refresh();
    }

    private void hapusItem() {
        int row = tabelKeranjang.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Pilih item dulu!"); return; }
        String nama = (String) modelKeranjang.getValueAt(row, 0);
        keranjang.keySet().removeIf(m -> m.getNamaMenu().equals(nama));
        refresh();
    }

    private void reset() {
        keranjang.clear();
        refresh();
        txtPembeli.setText("");
        txtBayar.setText("");
        muatMenu();
    }

    private void refresh() {
        modelKeranjang.setRowCount(0);
        NumberFormat fmt = NumberFormat.getIntegerInstance(new Locale("id", "ID"));
        for (Map.Entry<Menu, Integer> e : keranjang.entrySet()) {
            double sub = e.getKey().getHarga() * e.getValue();
            modelKeranjang.addRow(new Object[]{
                e.getKey().getNamaMenu(),
                "Rp " + fmt.format(e.getKey().getHarga()),
                e.getValue(),
                "Rp " + fmt.format(sub)
            });
        }
        lblTotal.setText("Rp " + fmt.format(hitungTotal()));
        hitungKembalian();
    }

    private void hitungKembalian() {
        NumberFormat fmt = NumberFormat.getIntegerInstance(new Locale("id", "ID"));
        try {
            double bayar   = Double.parseDouble(txtBayar.getText().replaceAll("[^0-9]", ""));
            double total   = hitungTotal();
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

    private double hitungTotal() {
        return keranjang.entrySet().stream()
            .mapToDouble(e -> e.getKey().getHarga() * e.getValue()).sum();
    }

    private void prosesBayar() {
        if (txtPembeli.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nama pembeli harus diisi!"); return;
        }
        if (keranjang.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Keranjang masih kosong!"); return;
        }

        NumberFormat fmt = NumberFormat.getIntegerInstance(new Locale("id", "ID"));
        double total = hitungTotal();
        double bayar;

        try {
            bayar = Double.parseDouble(txtBayar.getText().replaceAll("[^0-9]", ""));
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Masukkan uang bayar!"); return;
        }

        if (bayar < total) {
            JOptionPane.showMessageDialog(this,
                "Uang bayar kurang!\nKurang: Rp " + fmt.format(total - bayar),
                "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        double kembalian = bayar - total;

        int konfirm = JOptionPane.showConfirmDialog(this,
            "Nama Pembeli : " + txtPembeli.getText() + "\n" +
            "Total        : Rp " + fmt.format(total) + "\n" +
            "Uang Bayar   : Rp " + fmt.format(bayar) + "\n" +
            "Kembalian    : Rp " + fmt.format(kembalian) + "\n\n" +
            "Proses pembayaran?",
            "Konfirmasi Bayar", JOptionPane.YES_NO_OPTION);

        if (konfirm == JOptionPane.YES_OPTION) {
            for (Map.Entry<Menu, Integer> e : keranjang.entrySet())
                menuDAO.kurangiStok(e.getKey().getId(), e.getValue());

            if (transaksiDAO.simpanTransaksi(txtPembeli.getText(), total, keranjang)) {
                JOptionPane.showMessageDialog(this,
                    "Pembayaran Berhasil!\n" +
                    "Total     : Rp " + fmt.format(total) + "\n" +
                    "Bayar     : Rp " + fmt.format(bayar) + "\n" +
                    "Kembalian : Rp " + fmt.format(kembalian),
                    "Sukses", JOptionPane.INFORMATION_MESSAGE);
                reset();
            } else {
                JOptionPane.showMessageDialog(this, "Gagal menyimpan transaksi!");
            }
        }
    }
}