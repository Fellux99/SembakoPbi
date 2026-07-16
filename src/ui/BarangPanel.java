package ui;

import dao.BarangDAO;
import model.Barang;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.*;
import java.util.List;

public class BarangPanel extends JPanel {
    private BarangDAO dao = new BarangDAO();
    private JTable table; private DefaultTableModel model;
    private JTextField txtKode,txtNama,txtSatuan,txtHargaBeli,txtHargaJual,txtStok,txtStokMin;
    private JComboBox<String> cmbKategori;
    private Map<Integer,String> kategoriMap;
    private int selectedId=-1;
    public void refresh() {
    muat();
}

    public BarangPanel() {
        setLayout(new BorderLayout(10,10));
        setBorder(BorderFactory.createEmptyBorder(10,10,10,10));

        JPanel form = new JPanel(new GridLayout(8,2,5,5));
        form.setBorder(BorderFactory.createTitledBorder("Form Barang"));

        txtKode=new JTextField(); txtNama=new JTextField();
        txtSatuan=new JTextField(); txtHargaBeli=new JTextField();
        txtHargaJual=new JTextField(); txtStok=new JTextField();
        txtStokMin=new JTextField(); cmbKategori=new JComboBox<>();

        kategoriMap = dao.getKategoriMap();
        for (String v : kategoriMap.values()) cmbKategori.addItem(v);

        form.add(new JLabel("Kode Barang:")); form.add(txtKode);
        form.add(new JLabel("Nama Barang:")); form.add(txtNama);
        form.add(new JLabel("Kategori:"));    form.add(cmbKategori);
        form.add(new JLabel("Satuan:"));      form.add(txtSatuan);
        form.add(new JLabel("Harga Beli:")); form.add(txtHargaBeli);
        form.add(new JLabel("Harga Jual:")); form.add(txtHargaJual);
        form.add(new JLabel("Stok Awal:"));  form.add(txtStok);
        form.add(new JLabel("Stok Min:"));   form.add(txtStokMin);

        JPanel btn = new JPanel(new FlowLayout());
        JButton bTambah=new JButton("Tambah"); JButton bUpdate=new JButton("Update");
        JButton bHapus=new JButton("Hapus");   JButton bBersih=new JButton("Bersihkan");
        bTambah.setBackground(new Color(46,204,113)); bTambah.setForeground(Color.WHITE);
        bHapus.setBackground(new Color(231,76,60));   bHapus.setForeground(Color.WHITE);
        btn.add(bTambah); btn.add(bUpdate); btn.add(bHapus); btn.add(bBersih);

        String[] cols={"ID","Kode","Nama Barang","Kategori","Satuan","Harga Beli","Harga Jual","Stok","Min"};
        model=new DefaultTableModel(cols,0){public boolean isCellEditable(int r,int c){return false;}};
        table=new JTable(model); table.setRowHeight(24);

        table.getSelectionModel().addListSelectionListener(e->{
            int row=table.getSelectedRow();
            if(row>=0){
                selectedId=(int)model.getValueAt(row,0);
                txtKode.setText((String)model.getValueAt(row,1));
                txtNama.setText((String)model.getValueAt(row,2));
                cmbKategori.setSelectedItem(model.getValueAt(row,3));
                txtSatuan.setText((String)model.getValueAt(row,4));
                txtHargaBeli.setText(String.valueOf(model.getValueAt(row,5)));
                txtHargaJual.setText(String.valueOf(model.getValueAt(row,6)));
                txtStok.setText(String.valueOf(model.getValueAt(row,7)));
                txtStokMin.setText(String.valueOf(model.getValueAt(row,8)));
            }
        });

        bTambah.addActionListener(e->{
            Barang b=getFormData(); if(b==null) return;
            if(dao.tambah(b)){JOptionPane.showMessageDialog(this,"Barang ditambahkan!");bersih();muat();}
            else JOptionPane.showMessageDialog(this,"Gagal! Kode mungkin sudah ada.");
        });
        bUpdate.addActionListener(e->{
            if(selectedId==-1){JOptionPane.showMessageDialog(this,"Pilih barang dulu!");return;}
            Barang b=getFormData(); if(b==null) return; b.setId(selectedId);
            if(dao.update(b)){JOptionPane.showMessageDialog(this,"Barang diupdate!");bersih();muat();}
        });
        bHapus.addActionListener(e->{
            if(selectedId==-1){JOptionPane.showMessageDialog(this,"Pilih barang dulu!");return;}
            if(JOptionPane.showConfirmDialog(this,"Hapus barang ini?","Konfirmasi",JOptionPane.YES_NO_OPTION)==0){
                if(dao.hapus(selectedId)){JOptionPane.showMessageDialog(this,"Barang dihapus!");bersih();muat();
                } else {
            JOptionPane.showMessageDialog(this,
                "Gagal menghapus!\nData ini mungkin masih digunakan di transaksi lain.",
                "Error", JOptionPane.ERROR_MESSAGE);
        }
            }
        });
        bBersih.addActionListener(e->bersih());

        JPanel top = new JPanel(new BorderLayout());
        top.add(form,BorderLayout.CENTER); top.add(btn,BorderLayout.SOUTH);
        add(top,BorderLayout.NORTH);
        add(new JScrollPane(table),BorderLayout.CENTER);
        muat();
    }

    private Barang getFormData() {
        if(txtKode.getText().isEmpty()||txtNama.getText().isEmpty()){
            JOptionPane.showMessageDialog(this,"Kode dan Nama harus diisi!"); return null;}
        try {
            Barang b=new Barang();
            b.setKodeBarang(txtKode.getText()); b.setNamaBarang(txtNama.getText());
            b.setSatuan(txtSatuan.getText());
            b.setHargaBeli(Double.parseDouble(txtHargaBeli.getText().isEmpty()?"0":txtHargaBeli.getText()));
            b.setHargaJual(Double.parseDouble(txtHargaJual.getText().isEmpty()?"0":txtHargaJual.getText()));
            b.setStok(Integer.parseInt(txtStok.getText().isEmpty()?"0":txtStok.getText()));
            b.setStokMinimum(Integer.parseInt(txtStokMin.getText().isEmpty()?"5":txtStokMin.getText()));
            int idx=cmbKategori.getSelectedIndex();
            List<Integer> keys=new ArrayList<>(kategoriMap.keySet());
            b.setKategoriId(keys.get(idx));
            return b;
        } catch(NumberFormatException ex){JOptionPane.showMessageDialog(this,"Harga/Stok harus angka!"); return null;}
    }

    private void muat() {
        model.setRowCount(0);
        for(Barang b:dao.getAll())
            model.addRow(new Object[]{b.getId(),b.getKodeBarang(),b.getNamaBarang(),
                b.getNamaKategori(),b.getSatuan(),b.getHargaBeli(),b.getHargaJual(),b.getStok(),b.getStokMinimum()});
    }

    private void bersih() {
        txtKode.setText("");txtNama.setText("");txtSatuan.setText("");
        txtHargaBeli.setText("");txtHargaJual.setText("");
        txtStok.setText("");txtStokMin.setText("");
        cmbKategori.setSelectedIndex(0); selectedId=-1; table.clearSelection();
    }
}