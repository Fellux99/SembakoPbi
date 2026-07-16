package ui;

import dao.BarangDAO;
import model.Barang;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class StokPanel extends JPanel {
    private BarangDAO dao=new BarangDAO();
    private JTable table; private DefaultTableModel model;

    public StokPanel() {
        setLayout(new BorderLayout(10,10));
        setBorder(BorderFactory.createEmptyBorder(10,10,10,10));

        JPanel topPanel=new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnRefresh=new JButton("🔄 Refresh");
        JButton btnStokKritis=new JButton("⚠️ Tampilkan Stok Kritis");
        JButton btnSemua=new JButton("📋 Tampilkan Semua");
        btnRefresh.addActionListener(e->muat(false));
        btnStokKritis.setBackground(new Color(231,76,60)); btnStokKritis.setForeground(Color.WHITE);
        btnStokKritis.addActionListener(e->muat(true));
        btnSemua.addActionListener(e->muat(false));
        topPanel.add(btnRefresh); topPanel.add(btnStokKritis); topPanel.add(btnSemua);

        String[] cols={"ID","Kode","Nama Barang","Kategori","Satuan","Stok","Min Stok","Status"};
        model=new DefaultTableModel(cols,0){public boolean isCellEditable(int r,int c){return false;}};
        table=new JTable(model); table.setRowHeight(24);

        // Warna merah untuk stok kritis
        table.setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer(){
            public java.awt.Component getTableCellRendererComponent(JTable t,Object v,boolean sel,boolean foc,int r,int c){
                super.getTableCellRendererComponent(t,v,sel,foc,r,c);
                String status=(String)t.getValueAt(r,7);
                if("KRITIS".equals(status)){
                    setBackground(sel?new Color(255,100,100):new Color(255,204,204));
                    setForeground(Color.RED);
                } else {
                    setBackground(sel?t.getSelectionBackground():Color.WHITE);
                    setForeground(Color.BLACK);
                }
                return this;
            }
        });

        add(topPanel,BorderLayout.NORTH);
        add(new JScrollPane(table),BorderLayout.CENTER);
        muat(false);
    }

    private void muat(boolean kritis) {
        model.setRowCount(0);
        List<Barang> list = kritis ? dao.getStokRendah() : dao.getAll();
        for(Barang b:list){
            String status=b.getStok()<=b.getStokMinimum()?"KRITIS":"AMAN";
            model.addRow(new Object[]{b.getId(),b.getKodeBarang(),b.getNamaBarang(),
                b.getNamaKategori(),b.getSatuan(),b.getStok(),b.getStokMinimum(),status});
        }
    }
    public void refresh() { // ← TAMBAHKAN DI SINI (baris 62)
        muat(false);
    }
}
