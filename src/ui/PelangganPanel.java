package ui;

import dao.PelangganDAO;
import model.Pelanggan;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class PelangganPanel extends JPanel {
    private PelangganDAO dao=new PelangganDAO();
    private JTable table; private DefaultTableModel model;
    private JTextField txtKode,txtNama,txtAlamat,txtTelepon;
    private int selectedId=-1;

    public PelangganPanel() {
        setLayout(new BorderLayout(10,10));
        setBorder(BorderFactory.createEmptyBorder(10,10,10,10));

        JPanel form=new JPanel(new GridLayout(5,2,5,5));
        form.setBorder(BorderFactory.createTitledBorder("Form Pelanggan"));
        txtKode=new JTextField(); txtNama=new JTextField();
        txtAlamat=new JTextField(); txtTelepon=new JTextField();
        form.add(new JLabel("Kode:")); form.add(txtKode);
        form.add(new JLabel("Nama:")); form.add(txtNama);
        form.add(new JLabel("Alamat:")); form.add(txtAlamat);
        form.add(new JLabel("Telepon:")); form.add(txtTelepon);

        JPanel btn=new JPanel(new FlowLayout());
        JButton bT=new JButton("Tambah"); JButton bU=new JButton("Update");
        JButton bH=new JButton("Hapus"); JButton bB=new JButton("Bersihkan");
        bT.setBackground(new Color(46,204,113)); bT.setForeground(Color.WHITE);
        bH.setBackground(new Color(231,76,60));  bH.setForeground(Color.WHITE);
        btn.add(bT); btn.add(bU); btn.add(bH); btn.add(bB);
        form.add(new JLabel()); form.add(btn);

        String[] cols={"ID","Kode","Nama Pelanggan","Alamat","Telepon"};
        model=new DefaultTableModel(cols,0){public boolean isCellEditable(int r,int c){return false;}};
        table=new JTable(model); table.setRowHeight(24);
        table.getSelectionModel().addListSelectionListener(e->{
            int r=table.getSelectedRow(); if(r>=0){
                selectedId=(int)model.getValueAt(r,0);
                txtKode.setText((String)model.getValueAt(r,1));
                txtNama.setText((String)model.getValueAt(r,2));
                txtAlamat.setText((String)model.getValueAt(r,3));
                txtTelepon.setText((String)model.getValueAt(r,4));
            }
        });
        bT.addActionListener(e->{
            Pelanggan p=getData(); if(p==null) return;
            if(dao.tambah(p)){JOptionPane.showMessageDialog(this,"Pelanggan ditambahkan!");bersih();muat();}
        });
        bU.addActionListener(e->{
            if(selectedId==-1){JOptionPane.showMessageDialog(this,"Pilih pelanggan dulu!");return;}
            Pelanggan p=getData(); if(p==null) return; p.setId(selectedId);
            if(dao.update(p)){JOptionPane.showMessageDialog(this,"Pelanggan diupdate!");bersih();muat();}
        });
        bH.addActionListener(e->{
            if(selectedId==-1){JOptionPane.showMessageDialog(this,"Pilih pelanggan dulu!");return;}
            if(JOptionPane.showConfirmDialog(this,"Hapus?","Konfirmasi",JOptionPane.YES_NO_OPTION)==0)
                if(dao.hapus(selectedId)){JOptionPane.showMessageDialog(this,"Dihapus!");bersih();muat();}
        });
        bB.addActionListener(e->bersih());
        add(form,BorderLayout.NORTH);
        add(new JScrollPane(table),BorderLayout.CENTER);
        muat();
    }

    private Pelanggan getData(){
        if(txtNama.getText().isEmpty()){JOptionPane.showMessageDialog(this,"Nama harus diisi!");return null;}
        Pelanggan p=new Pelanggan();
        p.setKodePelanggan(txtKode.getText()); p.setNamaPelanggan(txtNama.getText());
        p.setAlamat(txtAlamat.getText()); p.setTelepon(txtTelepon.getText());
        return p;
    }
    private void muat(){
        model.setRowCount(0);
        for(Pelanggan p:dao.getAll())
            model.addRow(new Object[]{p.getId(),p.getKodePelanggan(),p.getNamaPelanggan(),p.getAlamat(),p.getTelepon()});
    }
    private void bersih(){
        txtKode.setText("");txtNama.setText("");txtAlamat.setText("");txtTelepon.setText("");
        selectedId=-1; table.clearSelection();
    }
}