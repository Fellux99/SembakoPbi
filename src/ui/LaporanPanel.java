package ui;

import dao.LaporanDAO;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.util.Locale;

public class LaporanPanel extends JPanel {
    private LaporanDAO dao=new LaporanDAO();
    private JTextField txtDari,txtSampai;
    private JTabbedPane subTabs;
    private JLabel lblPenjualan,lblPembelian,lblLaba;

    public LaporanPanel() {
        setLayout(new BorderLayout(10,10));
        setBorder(BorderFactory.createEmptyBorder(10,10,10,10));

        JPanel filter=new JPanel(new FlowLayout(FlowLayout.LEFT));
        filter.setBorder(BorderFactory.createTitledBorder("Filter Periode"));
        txtDari=new JTextField(LocalDate.now().withDayOfMonth(1).toString(),12);
        txtSampai=new JTextField(LocalDate.now().toString(),12);
        JButton btnTampil=new JButton("🔍 Tampilkan");
        btnTampil.setBackground(new Color(52,152,219)); btnTampil.setForeground(Color.WHITE);
        filter.add(new JLabel("Dari:")); filter.add(txtDari);
        filter.add(new JLabel("Sampai:")); filter.add(txtSampai);
        filter.add(btnTampil);

        JPanel ringkasan=new JPanel(new GridLayout(1,3,10,0));
        ringkasan.setBorder(BorderFactory.createTitledBorder("Ringkasan"));
        lblPenjualan=new JLabel("Total Penjualan: -",SwingConstants.CENTER);
        lblPembelian=new JLabel("Total Pembelian: -",SwingConstants.CENTER);
        lblLaba=new JLabel("Estimasi Laba: -",SwingConstants.CENTER);
        lblPenjualan.setFont(new Font("Arial",Font.BOLD,13)); lblPenjualan.setForeground(new Color(27,94,32));
        lblPembelian.setFont(new Font("Arial",Font.BOLD,13)); lblPembelian.setForeground(new Color(183,28,28));
        lblLaba.setFont(new Font("Arial",Font.BOLD,13)); lblLaba.setForeground(new Color(13,71,161));
        ringkasan.add(lblPenjualan); ringkasan.add(lblPembelian); ringkasan.add(lblLaba);

        JPanel topArea=new JPanel(new BorderLayout(5,5));
        topArea.add(filter,BorderLayout.NORTH); topArea.add(ringkasan,BorderLayout.SOUTH);

        subTabs=new JTabbedPane();
        subTabs.addTab("📋 Penjualan",buatPanel());
        subTabs.addTab("📦 Pembelian",buatPanel());
        subTabs.addTab("🏪 Stok Barang",buatPanel());

        JPanel btnAksi=new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnCetak=new JButton("🖨️ Cetak"); JButton btnCSV=new JButton("📊 Export CSV");
        btnCetak.addActionListener(e->cetak());
        btnCSV.addActionListener(e->exportCSV());
        btnAksi.add(btnCetak); btnAksi.add(btnCSV);

        add(topArea,BorderLayout.NORTH);
        add(subTabs,BorderLayout.CENTER);
        add(btnAksi,BorderLayout.SOUTH);

        btnTampil.addActionListener(e->tampilkan());
        tampilkan();
    }

    private void tampilkan(){
        String dari=txtDari.getText().trim(), sampai=txtSampai.getText().trim();
        if(!dari.matches("\\d{4}-\\d{2}-\\d{2}")||!sampai.matches("\\d{4}-\\d{2}-\\d{2}")){
            JOptionPane.showMessageDialog(this,"Format tanggal: YYYY-MM-DD"); return;}
        NumberFormat fmt=NumberFormat.getIntegerInstance(new Locale("id","ID"));
        double jual=dao.getTotalPenjualan(dari,sampai), beli=dao.getTotalPembelian(dari,sampai), laba=jual-beli;
        lblPenjualan.setText("Total Penjualan: Rp "+fmt.format(jual));
        lblPembelian.setText("Total Pembelian: Rp "+fmt.format(beli));
        lblLaba.setText("Estimasi Laba: Rp "+fmt.format(laba));
        setModel(0,dao.getLaporanPenjualan(dari,sampai));
        setModel(1,dao.getLaporanPembelian(dari,sampai));
        setModel(2,dao.getLaporanStok());
    }

   private JPanel buatPanel() {
    JPanel p = new JPanel(new BorderLayout());
    JTable t = new JTable(new DefaultTableModel(new String[]{}, 0) {
        public boolean isCellEditable(int r, int c) { return false; }
    });
    t.setRowHeight(24);

    // Warna merah untuk status hutang
    t.setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer() {
        public java.awt.Component getTableCellRendererComponent(
                JTable tbl, Object val, boolean sel, boolean foc, int r, int c) {
            super.getTableCellRendererComponent(tbl, val, sel, foc, r, c);
            try {
                int statusCol = tbl.getColumnCount() - 1;
                Object status = tbl.getValueAt(r, statusCol);
                if ("hutang".equals(status)) {
                    setBackground(sel ? new Color(255,100,100) : new Color(255,204,204));
                    setForeground(Color.RED);
                } else {
                    setBackground(sel ? tbl.getSelectionBackground() : Color.WHITE);
                    setForeground(new Color(27,94,32));
                }
            } catch (Exception e) {
                setBackground(Color.WHITE);
                setForeground(Color.BLACK);
            }
            return this;
        }
    });

    p.add(new JScrollPane(t), BorderLayout.CENTER);
    return p;
}
    private void setModel(int idx,DefaultTableModel m){
        Component c=subTabs.getComponentAt(idx);
        if(c instanceof JPanel){
            for(Component cc:((JPanel)c).getComponents())
                if(cc instanceof JScrollPane)
                    ((JTable)((JScrollPane)cc).getViewport().getView()).setModel(m);
        }
    }

    private JTable getActiveTable(){
        Component c=subTabs.getSelectedComponent();
        if(c instanceof JPanel)
            for(Component cc:((JPanel)c).getComponents())
                if(cc instanceof JScrollPane) return (JTable)((JScrollPane)cc).getViewport().getView();
        return null;
    }

    private void cetak(){
        JTable t=getActiveTable(); if(t==null) return;
        try{t.print(JTable.PrintMode.FIT_WIDTH,new java.text.MessageFormat("Laporan ERP PBI Palopo"),new java.text.MessageFormat("Hal {0}"));}
        catch(Exception e){JOptionPane.showMessageDialog(this,"Gagal cetak: "+e.getMessage());}
    }

    private void exportCSV(){
        JTable t=getActiveTable(); if(t==null) return;
        JFileChooser fc=new JFileChooser();
        fc.setSelectedFile(new java.io.File("laporan_erp.csv"));
        if(fc.showSaveDialog(this)!=JFileChooser.APPROVE_OPTION) return;
        try(java.io.FileWriter fw=new java.io.FileWriter(fc.getSelectedFile())){
            DefaultTableModel m=(DefaultTableModel)t.getModel();
            StringBuilder sb=new StringBuilder();
            for(int i=0;i<m.getColumnCount();i++){sb.append(m.getColumnName(i));if(i<m.getColumnCount()-1)sb.append(",");}
            fw.write(sb+"\n");
            for(int r=0;r<m.getRowCount();r++){
                sb=new StringBuilder();
                for(int c=0;c<m.getColumnCount();c++){Object v=m.getValueAt(r,c);sb.append(v!=null?v:"");if(c<m.getColumnCount()-1)sb.append(",");}
                fw.write(sb+"\n");
            }
            JOptionPane.showMessageDialog(this,"Export berhasil: "+fc.getSelectedFile().getPath());
        }catch(Exception e){JOptionPane.showMessageDialog(this,"Gagal export!");}
    }
}