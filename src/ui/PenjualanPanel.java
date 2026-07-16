package ui;

import dao.*;
import model.*;
import util.SessionManager;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.NumberFormat;
import java.util.*;



public class PenjualanPanel extends JPanel {
    private BarangDAO barangDAO=new BarangDAO();
    private PenjualanDAO penjualanDAO=new PenjualanDAO();
    private PelangganDAO pelangganDAO=new PelangganDAO();
    private JComboBox<Barang> cmbBarang; private JComboBox<Pelanggan> cmbPelanggan;
    private JTextField txtJumlah,txtBayar;
    private JTable tabelKeranjang; private DefaultTableModel modelKeranjang;
    private JLabel lblTotal,lblKembalian;
    private Map<Barang,Integer> keranjang=new LinkedHashMap<>();
    public void refreshCombo() {
    muatCombo();
}

    public PenjualanPanel() {
        setLayout(new BorderLayout(10,10));
        setBorder(BorderFactory.createEmptyBorder(10,10,10,10));

        JPanel top=new JPanel(new GridLayout(4,2,5,5));
        top.setBorder(BorderFactory.createTitledBorder("Input Penjualan"));
        cmbPelanggan=new JComboBox<>(); cmbBarang=new JComboBox<>();
        txtJumlah=new JTextField("1"); txtBayar=new JTextField();
        muatCombo();
        JButton btnTambah=new JButton("+ Tambah ke Keranjang");
        btnTambah.setBackground(new Color(52,152,219)); btnTambah.setForeground(Color.WHITE);
        top.add(new JLabel("Pelanggan:")); top.add(cmbPelanggan);
        top.add(new JLabel("Barang:"));   top.add(cmbBarang);
        top.add(new JLabel("Jumlah:"));   top.add(txtJumlah);
        top.add(new JLabel(""));          top.add(btnTambah);

        String[] cols={"Barang","Harga","Jumlah","Subtotal"};
        modelKeranjang=new DefaultTableModel(cols,0){public boolean isCellEditable(int r,int c){return false;}};
        tabelKeranjang=new JTable(modelKeranjang); tabelKeranjang.setRowHeight(24);

        JPanel bottom=new JPanel(new GridLayout(3,2,5,5));
        bottom.setBorder(BorderFactory.createTitledBorder("Pembayaran"));
        lblTotal=new JLabel("Rp 0",SwingConstants.RIGHT);
        lblTotal.setFont(new Font("Arial",Font.BOLD,16));
        lblTotal.setForeground(new Color(27,94,32));
        lblKembalian=new JLabel("Rp 0",SwingConstants.RIGHT);
        lblKembalian.setFont(new Font("Arial",Font.BOLD,14));
        txtBayar=new JTextField();
        txtBayar.getDocument().addDocumentListener(new javax.swing.event.DocumentListener(){
            public void insertUpdate(javax.swing.event.DocumentEvent e){hitungKembalian();}
            public void removeUpdate(javax.swing.event.DocumentEvent e){hitungKembalian();}
            public void changedUpdate(javax.swing.event.DocumentEvent e){}
        });
        JButton btnBayar=new JButton("💳 PROSES BAYAR");
        JButton btnHapus=new JButton("🗑️ Hapus Item");
        JButton btnReset=new JButton("🔄 Reset");
        btnBayar.setBackground(new Color(27,94,32)); btnBayar.setForeground(Color.WHITE);
        btnBayar.setFont(new Font("Segoe UI Emoji",Font.BOLD,13));
        bottom.add(new JLabel("Total:")); bottom.add(lblTotal);
        bottom.add(new JLabel("Uang Bayar:")); bottom.add(txtBayar);
        bottom.add(new JLabel("Kembalian:")); bottom.add(lblKembalian);

        JPanel btnPanel=new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnPanel.add(btnHapus); btnPanel.add(btnReset); btnPanel.add(btnBayar);

        JPanel southPanel=new JPanel(new BorderLayout());
        southPanel.add(bottom,BorderLayout.CENTER); southPanel.add(btnPanel,BorderLayout.SOUTH);

        add(top,BorderLayout.NORTH);
        add(new JScrollPane(tabelKeranjang),BorderLayout.CENTER);
        add(southPanel,BorderLayout.SOUTH);

        btnTambah.addActionListener(e->tambahKeranjang());
        btnHapus.addActionListener(e->hapusItem());
        btnReset.addActionListener(e->reset());
        btnBayar.addActionListener(e->prosesBayar());
    }

    private void muatCombo() {
        cmbPelanggan.removeAllItems(); cmbBarang.removeAllItems();
        for(Pelanggan p:pelangganDAO.getAll()) cmbPelanggan.addItem(p);
        for(Barang b:barangDAO.getAll()) if(b.getStok()>0) cmbBarang.addItem(b);
    }

    private void tambahKeranjang() {
        Barang b=(Barang)cmbBarang.getSelectedItem(); if(b==null) return;
        int jml; try{jml=Integer.parseInt(txtJumlah.getText());}
        catch(NumberFormatException e){JOptionPane.showMessageDialog(this,"Jumlah harus angka!");return;}
        if(jml<=0){JOptionPane.showMessageDialog(this,"Jumlah minimal 1!");return;}
        int sudah=keranjang.getOrDefault(b,0);
        if(sudah+jml>b.getStok()){JOptionPane.showMessageDialog(this,"Stok tidak cukup! Stok: "+b.getStok());return;}
        keranjang.merge(b,jml,Integer::sum); refresh();
    }

    private void hapusItem() {
        int row=tabelKeranjang.getSelectedRow();
        if(row<0){JOptionPane.showMessageDialog(this,"Pilih item dulu!");return;}
        String nama=(String)modelKeranjang.getValueAt(row,0);
        keranjang.keySet().removeIf(b->b.getNamaBarang().equals(nama)); refresh();
    }

    private void reset() { keranjang.clear(); refresh(); txtBayar.setText(""); cmbPelanggan.setSelectedIndex(0); muatCombo(); }

    private void refresh() {
        modelKeranjang.setRowCount(0);
        NumberFormat fmt=NumberFormat.getIntegerInstance(new Locale("id","ID"));
        for(Map.Entry<Barang,Integer> e:keranjang.entrySet()){
            double sub=e.getKey().getHargaJual()*e.getValue();
            modelKeranjang.addRow(new Object[]{e.getKey().getNamaBarang(),
                "Rp "+fmt.format(e.getKey().getHargaJual()),e.getValue(),"Rp "+fmt.format(sub)});
        }
        lblTotal.setText("Rp "+fmt.format(hitungTotal()));
        hitungKembalian();
    }

   private void hitungKembalian() {
    java.text.NumberFormat fmt = java.text.NumberFormat
        .getIntegerInstance(new java.util.Locale("id","ID"));
    try {
        double bayar = Double.parseDouble(txtBayar.getText().replaceAll("[^0-9]",""));
        double total = hitungTotal();
        double kembalian = bayar - total;

        if (kembalian >= 0) {
            // Uang cukup → tampilkan kembalian
            lblKembalian.setText("Kembalian: Rp " + fmt.format(kembalian));
            lblKembalian.setForeground(new Color(27,94,32));
        } else {
            // Uang kurang → tampilkan kekurangan merah
            lblKembalian.setText("Kurang: Rp " + fmt.format(Math.abs(kembalian)));
            lblKembalian.setForeground(Color.RED);
        }
    } catch(Exception e) {
        lblKembalian.setText("Rp 0");
        lblKembalian.setForeground(Color.BLACK);
    }
}

    private double hitungTotal() {
        return keranjang.entrySet().stream().mapToDouble(e->e.getKey().getHargaJual()*e.getValue()).sum();
    }

   private void prosesBayar() {
    if(keranjang.isEmpty()){JOptionPane.showMessageDialog(this,"Keranjang kosong!");return;}
    
    // Tambahkan fmt di sini
    java.text.NumberFormat fmt = java.text.NumberFormat
        .getIntegerInstance(new java.util.Locale("id","ID"));
    
    double total=hitungTotal(), bayar;
    try{bayar=Double.parseDouble(txtBayar.getText().replaceAll("[^0-9]",""));}
    catch(Exception e){JOptionPane.showMessageDialog(this,"Masukkan uang bayar!");return;}
        String status = "lunas";
if (bayar < total) {
    int pilih = JOptionPane.showConfirmDialog(this,
        "Uang bayar kurang Rp " + fmt.format(total - bayar) + "\nCatat sebagai HUTANG?",
        "Konfirmasi Hutang", JOptionPane.YES_NO_OPTION);
    if (pilih != JOptionPane.YES_OPTION) return;
    status = "hutang";
}
        double kembalian=bayar-total;
        Pelanggan pl=(Pelanggan)cmbPelanggan.getSelectedItem();
        if(JOptionPane.showConfirmDialog(this,
            "Total: Rp "+fmt.format(total)+"\nBayar: Rp "+fmt.format(bayar)+"\nKembalian: Rp "+fmt.format(kembalian)+"\nProses?",
            "Konfirmasi",JOptionPane.YES_NO_OPTION)==0){
            // Kurangi stok
            BarangDAO bd=new BarangDAO();
            for(Map.Entry<Barang,Integer> e:keranjang.entrySet()) bd.updateStok(e.getKey().getId(),-e.getValue());
            if(penjualanDAO.simpan(pl.getId(),total,bayar,kembalian,status,SessionManager.getCurrentUser().getId(),keranjang)){
                JOptionPane.showMessageDialog(this,"✅ Transaksi berhasil!\nKembalian: Rp "+fmt.format(kembalian));
                reset();
            } else JOptionPane.showMessageDialog(this,"Gagal menyimpan transaksi!");
        }
    }
}