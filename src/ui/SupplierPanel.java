package ui;

import dao.SupplierDAO;
import model.Supplier;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class SupplierPanel extends JPanel {
    private SupplierDAO dao=new SupplierDAO();
    private JTable table; private DefaultTableModel model;
    private JTextField txtKode,txtNama,txtAlamat,txtTelepon,txtEmail;
    private int selectedId=-1;

    public SupplierPanel() {
        setLayout(new BorderLayout(10,10));
        setBorder(BorderFactory.createEmptyBorder(10,10,10,10));

        JPanel form=new JPanel(new GridLayout(6,2,5,5));
        form.setBorder(BorderFactory.createTitledBorder("Form Supplier"));
        txtKode=new JTextField(); txtNama=new JTextField();
        txtAlamat=new JTextField(); txtTelepon=new JTextField(); txtEmail=new JTextField();
        form.add(new JLabel("Kode Supplier:")); form.add(txtKode);
        form.add(new JLabel("Nama Supplier:")); form.add(txtNama);
        form.add(new JLabel("Alamat:"));        form.add(txtAlamat);
        form.add(new JLabel("Telepon:"));       form.add(txtTelepon);
        form.add(new JLabel("Email:"));         form.add(txtEmail);

        JPanel btn=new JPanel(new FlowLayout());
        JButton bT=new JButton("Tambah"); JButton bU=new JButton("Update");
        JButton bH=new JButton("Hapus"); JButton bB=new JButton("Bersihkan");
        bT.setBackground(new Color(46,204,113)); bT.setForeground(Color.WHITE);
        bH.setBackground(new Color(231,76,60));  bH.setForeground(Color.WHITE);
        btn.add(bT); btn.add(bU); btn.add(bH); btn.add(bB);
        form.add(new JLabel()); form.add(btn);

        String[] cols={"ID","Kode","Nama Supplier","Alamat","Telepon","Email"};
        model=new DefaultTableModel(cols,0){public boolean isCellEditable(int r,int c){return false;}};
        table=new JTable(model); table.setRowHeight(24);
        table.getSelectionModel().addListSelectionListener(e->{
            int r=table.getSelectedRow(); if(r>=0){
                selectedId=(int)model.getValueAt(r,0);
                txtKode.setText((String)model.getValueAt(r,1));
                txtNama.setText((String)model.getValueAt(r,2));
                txtAlamat.setText((String)model.getValueAt(r,3));
                txtTelepon.setText((String)model.getValueAt(r,4));
                txtEmail.setText((String)model.getValueAt(r,5));
            }
        });

        bT.addActionListener(e->{
            Supplier s=getData(); if(s==null) return;
            if(dao.tambah(s)){JOptionPane.showMessageDialog(this,"Supplier ditambahkan!");bersih();muat();}
            else JOptionPane.showMessageDialog(this,"Gagal!");
        });
        bU.addActionListener(e->{
            if(selectedId==-1){JOptionPane.showMessageDialog(this,"Pilih supplier dulu!");return;}
            Supplier s=getData(); if(s==null) return; s.setId(selectedId);
            if(dao.update(s)){JOptionPane.showMessageDialog(this,"Supplier diupdate!");bersih();muat();}
        });
        bH.addActionListener(e->{
            if(selectedId==-1){JOptionPane.showMessageDialog(this,"Pilih supplier dulu!");return;}
            if(JOptionPane.showConfirmDialog(this,"Hapus supplier ini?","Konfirmasi",JOptionPane.YES_NO_OPTION)==0)
                if(dao.hapus(selectedId)){JOptionPane.showMessageDialog(this,"Supplier dihapus!");bersih();muat();}
        });
        bB.addActionListener(e->bersih());

        add(form,BorderLayout.NORTH);
        add(new JScrollPane(table),BorderLayout.CENTER);
        muat();
    }

    private Supplier getData(){
        if(txtKode.getText().isEmpty()||txtNama.getText().isEmpty()){
            JOptionPane.showMessageDialog(this,"Kode dan Nama harus diisi!"); return null;}
        Supplier s=new Supplier();
        s.setKodeSupplier(txtKode.getText()); s.setNamaSupplier(txtNama.getText());
        s.setAlamat(txtAlamat.getText()); s.setTelepon(txtTelepon.getText()); s.setEmail(txtEmail.getText());
        return s;
    }
    private void muat(){
        model.setRowCount(0);
        for(Supplier s:dao.getAll())
            model.addRow(new Object[]{s.getId(),s.getKodeSupplier(),s.getNamaSupplier(),s.getAlamat(),s.getTelepon(),s.getEmail()});
    }
    private void bersih(){
        txtKode.setText("");txtNama.setText("");txtAlamat.setText("");txtTelepon.setText("");txtEmail.setText("");
        selectedId=-1; table.clearSelection();
    }
}