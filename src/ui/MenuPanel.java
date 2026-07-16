package ui;

import dao.MenuDAO;
import model.Menu;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class MenuPanel extends JPanel {
    private MenuDAO menuDAO = new MenuDAO();
    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField txtNama, txtKategori, txtHarga, txtStok;
    private int selectedId = -1;

    public MenuPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Form input
        JPanel formPanel = new JPanel(new GridLayout(5, 2, 5, 5));
        formPanel.setBorder(BorderFactory.createTitledBorder("Form Menu"));

        txtNama = new JTextField();
        txtKategori = new JTextField();
        txtHarga = new JTextField();
        txtStok = new JTextField();

        formPanel.add(new JLabel("Nama Menu:")); formPanel.add(txtNama);
        formPanel.add(new JLabel("Kategori:"));  formPanel.add(txtKategori);
        formPanel.add(new JLabel("Harga:"));     formPanel.add(txtHarga);
        formPanel.add(new JLabel("Stok:"));      formPanel.add(txtStok);

        JPanel btnPanel = new JPanel(new FlowLayout());
        JButton btnTambah = new JButton("Tambah");
        JButton btnUpdate = new JButton("Update");
        JButton btnHapus  = new JButton("Hapus");
        JButton btnBersih = new JButton("Bersihkan");

        btnPanel.add(btnTambah);
        btnPanel.add(btnUpdate);
        btnPanel.add(btnHapus);
        btnPanel.add(btnBersih);
        formPanel.add(new JLabel()); formPanel.add(btnPanel);

        // Tabel
        String[] cols = {"ID", "Nama Menu", "Kategori", "Harga", "Stok"};
        tableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                selectedId = (int) tableModel.getValueAt(row, 0);
                txtNama.setText((String) tableModel.getValueAt(row, 1));
                txtKategori.setText((String) tableModel.getValueAt(row, 2));
                txtHarga.setText(String.valueOf(tableModel.getValueAt(row, 3)));
                txtStok.setText(String.valueOf(tableModel.getValueAt(row, 4)));
            }
        });

        btnTambah.addActionListener(e -> {
            if (validasi()) {
                Menu m = new Menu(0, txtNama.getText(), txtKategori.getText(),
                        Double.parseDouble(txtHarga.getText()),
                        Integer.parseInt(txtStok.getText()));
                if (menuDAO.tambahMenu(m)) {
                    JOptionPane.showMessageDialog(this, "Menu berhasil ditambahkan!");
                    bersihkan(); muat();
                } else {
                    JOptionPane.showMessageDialog(this, "Gagal menambahkan menu.");
                }
            }
        });

        btnUpdate.addActionListener(e -> {
            if (selectedId == -1) { JOptionPane.showMessageDialog(this, "Pilih menu terlebih dahulu!"); return; }
            if (validasi()) {
                Menu m = new Menu(selectedId, txtNama.getText(), txtKategori.getText(),
                        Double.parseDouble(txtHarga.getText()),
                        Integer.parseInt(txtStok.getText()));
                if (menuDAO.updateMenu(m)) {
                    JOptionPane.showMessageDialog(this, "Menu berhasil diupdate!");
                    bersihkan(); muat();
                } else {
                    JOptionPane.showMessageDialog(this, "Gagal update menu.");
                }
            }
        });

      btnHapus.addActionListener(e -> {
            if (selectedId == -1) { JOptionPane.showMessageDialog(this, "Pilih menu terlebih dahulu!"); return; }

            if (menuDAO.isMenuTerpakai(selectedId)) {
                int pilih = JOptionPane.showConfirmDialog(this,
                    "Menu ini sudah pernah terjual, jadi tidak bisa dihapus permanen\n" +
                    "(riwayat transaksi & laporan akan rusak kalau dipaksa dihapus).\n\n" +
                    "Nonaktifkan menu ini saja? (stok dijadikan 0, otomatis hilang dari daftar pesanan)",
                    "Menu Sudah Terpakai", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
                if (pilih == JOptionPane.YES_OPTION) {
                    if (menuDAO.nonaktifkanMenu(selectedId)) {
                        JOptionPane.showMessageDialog(this, "Menu berhasil dinonaktifkan (stok = 0).");
                        bersihkan(); muat();
                    } else {
                        JOptionPane.showMessageDialog(this, "Gagal menonaktifkan menu.");
                    }
                }
                return;
            }

            int konfirm = JOptionPane.showConfirmDialog(this, "Hapus menu ini?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
            if (konfirm == JOptionPane.YES_OPTION) {
                if (menuDAO.hapusMenu(selectedId)) {
                    JOptionPane.showMessageDialog(this, "Menu berhasil dihapus!");
                    bersihkan(); muat();
                } else {
                    JOptionPane.showMessageDialog(this, "Gagal menghapus menu.");
                }
            }
        });

        btnBersih.addActionListener(e -> bersihkan());

        add(formPanel, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        muat();
    }
    public void refreshMenu() {
        muat();
    }

    private void muat() {
        tableModel.setRowCount(0);
        List<Menu> list = menuDAO.getAllMenu();
        for (Menu m : list) {
            tableModel.addRow(new Object[]{m.getId(), m.getNamaMenu(), m.getKategori(), m.getHarga(), m.getStok()});
        }
    }

    private void bersihkan() {
        txtNama.setText(""); txtKategori.setText("");
        txtHarga.setText(""); txtStok.setText("");
        selectedId = -1;
        table.clearSelection();
    }

    private boolean validasi() {
        if (txtNama.getText().isEmpty() || txtKategori.getText().isEmpty()
                || txtHarga.getText().isEmpty() || txtStok.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Semua field harus diisi!");
            return false;
        }
        try {
            Double.parseDouble(txtHarga.getText());
            Integer.parseInt(txtStok.getText());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Harga dan Stok harus berupa angka!");
            return false;
        }
        return true;
    }
}