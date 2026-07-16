package ui;

import dao.UserDAO;
import model.User;
import util.SessionManager;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class UserPanel extends JPanel {
    private UserDAO dao = new UserDAO();
    private JTable table;
    private DefaultTableModel model;
    private JTextField txtUsername, txtNama, txtPassword;
    private JComboBox<String> cmbRole;
    private JCheckBox chkAktif;
    private int selectedId = -1;

    public UserPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel form = new JPanel(new GridLayout(6, 2, 5, 5));
        form.setBorder(BorderFactory.createTitledBorder("Kelola Pengguna"));

        txtUsername = new JTextField();
        txtNama     = new JTextField();
        txtPassword = new JTextField();
        cmbRole     = new JComboBox<>(new String[]{"pemilik", "kasir", "gudang"});
        chkAktif    = new JCheckBox("Aktif", true);

        form.add(new JLabel("Username:"));     form.add(txtUsername);
        form.add(new JLabel("Nama Lengkap:")); form.add(txtNama);
        form.add(new JLabel("Password:"));     form.add(txtPassword);
        form.add(new JLabel("Role:"));         form.add(cmbRole);
        form.add(new JLabel("Status:"));       form.add(chkAktif);

        JPanel btn = new JPanel(new FlowLayout());
        JButton bT = new JButton("Tambah");
        JButton bU = new JButton("Update");
        JButton bH = new JButton("Hapus");
        JButton bB = new JButton("Bersihkan");

        bT.setBackground(new Color(46, 204, 113)); bT.setForeground(Color.WHITE);
        bH.setBackground(new Color(231, 76, 60));  bH.setForeground(Color.WHITE);
        btn.add(bT); btn.add(bU); btn.add(bH); btn.add(bB);
        form.add(new JLabel()); form.add(btn);

        String[] cols = {"ID", "Username", "Nama", "Password", "Role", "Status"};
        model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        table.setRowHeight(25);

        // Klik baris tabel → isi form
        table.getSelectionModel().addListSelectionListener(e -> {
            int r = table.getSelectedRow();
            if (r >= 0) {
                selectedId      = (int) model.getValueAt(r, 0);
                txtUsername.setText((String) model.getValueAt(r, 1));
                txtNama.setText((String) model.getValueAt(r, 2));
                txtPassword.setText((String) model.getValueAt(r, 3));
                cmbRole.setSelectedItem(model.getValueAt(r, 4));
                chkAktif.setSelected("Aktif".equals(model.getValueAt(r, 5)));
                txtUsername.setEnabled(true);
            }
        });

        // TAMBAH
        bT.addActionListener(e -> {
            if (txtUsername.getText().isEmpty() || txtNama.getText().isEmpty() || txtPassword.getText().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Semua field harus diisi!"); return;
            }
            User u = new User();
            u.setUsername(txtUsername.getText().trim());
            u.setNamaLengkap(txtNama.getText().trim());
            u.setPassword(txtPassword.getText().trim());
            u.setRole((String) cmbRole.getSelectedItem());
            u.setAktif(chkAktif.isSelected());
            if (dao.tambah(u)) {
                JOptionPane.showMessageDialog(this, "✅ User berhasil ditambahkan!");
                bersih(); muat();
            } else {
                JOptionPane.showMessageDialog(this, "❌ Gagal! Username mungkin sudah ada.");
            }
        });

        // UPDATE
        bU.addActionListener(e -> {
            if (selectedId == -1) {
                JOptionPane.showMessageDialog(this, "Pilih user dulu!"); return;
            }
            if (txtUsername.getText().isEmpty() || txtNama.getText().isEmpty() || txtPassword.getText().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Username, Nama dan Password harus diisi!"); return;
            }
            // Cegah nonaktifkan diri sendiri
            if (selectedId == SessionManager.getCurrentUser().getId() && !chkAktif.isSelected()) {
                JOptionPane.showMessageDialog(this, "⚠️ Tidak bisa menonaktifkan akun yang sedang login!"); return;
            }
            User u = new User();
            u.setId(selectedId);
            u.setUsername(txtUsername.getText().trim());
            u.setNamaLengkap(txtNama.getText().trim());
            u.setPassword(txtPassword.getText().trim());
            u.setRole((String) cmbRole.getSelectedItem());
            u.setAktif(chkAktif.isSelected());
            if (dao.update(u)) {
                JOptionPane.showMessageDialog(this, "✅ User berhasil diupdate!");
                bersih(); muat();
            } else {
                JOptionPane.showMessageDialog(this, "❌ Gagal! Username mungkin sudah dipakai.");
            }
        });

        // HAPUS
        bH.addActionListener(e -> {
            if (selectedId == -1) {
                JOptionPane.showMessageDialog(this, "Pilih user dulu!"); return;
            }
            // Cegah hapus diri sendiri
            if (selectedId == SessionManager.getCurrentUser().getId()) {
                JOptionPane.showMessageDialog(this, "⚠️ Tidak bisa menghapus akun yang sedang login!"); return;
            }
            if (JOptionPane.showConfirmDialog(this, "Hapus user ini?", "Konfirmasi",
                    JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                if (dao.hapus(selectedId)) {
                    JOptionPane.showMessageDialog(this, "✅ User dihapus!");
                    bersih(); muat();
                }
            }
        });

        // BERSIHKAN
        bB.addActionListener(e -> bersih());

        add(form, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        muat();
    }

    private void muat() {
        model.setRowCount(0);
        List<User> list = dao.getAll();
        for (User u : list) {
            model.addRow(new Object[]{
                u.getId(), u.getUsername(), u.getNamaLengkap(),
                u.getPassword(), u.getRole(),
                u.isAktif() ? "Aktif" : "Nonaktif"
            });
        }
    }

    private void bersih() {
        txtUsername.setText(""); txtUsername.setEnabled(true);
        txtNama.setText(""); txtPassword.setText("");
        cmbRole.setSelectedIndex(0); chkAktif.setSelected(true);
        selectedId = -1; table.clearSelection();
    }
}