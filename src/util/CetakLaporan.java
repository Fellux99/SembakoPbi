package util;

import java.text.MessageFormat;    
import java.awt.Desktop;           
import java.awt.print.PrinterException; 
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.print.*;
import java.io.FileWriter;
import java.io.IOException;
import java.text.NumberFormat;
import java.util.Locale;

public class CetakLaporan {

    // Cetak langsung ke printer
    public static void cetakTabel(JTable table, String judul) {
        try {
            MessageFormat header = new MessageFormat(judul);
            MessageFormat footer = new MessageFormat("Halaman {0}");
            table.print(JTable.PrintMode.FIT_WIDTH, header, footer);
        } catch (PrinterException e) {
            JOptionPane.showMessageDialog(null, "Gagal mencetak: " + e.getMessage());
        }
    }

    // Export ke CSV
    public static void exportCSV(JTable table, String judulFile) {
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new java.io.File(judulFile + ".csv"));
        int result = fc.showSaveDialog(null);
        if (result != JFileChooser.APPROVE_OPTION) return;

        try (FileWriter fw = new FileWriter(fc.getSelectedFile())) {
            DefaultTableModel model = (DefaultTableModel) table.getModel();

            // Header kolom
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < model.getColumnCount(); i++) {
                sb.append(model.getColumnName(i));
                if (i < model.getColumnCount() - 1) sb.append(",");
            }
            fw.write(sb.toString() + "\n");

            // Data baris
            for (int row = 0; row < model.getRowCount(); row++) {
                sb = new StringBuilder();
                for (int col = 0; col < model.getColumnCount(); col++) {
                    Object val = model.getValueAt(row, col);
                    sb.append(val != null ? val.toString() : "");
                    if (col < model.getColumnCount() - 1) sb.append(",");
                }
                fw.write(sb.toString() + "\n");
            }

            JOptionPane.showMessageDialog(null, "Berhasil export ke: " + fc.getSelectedFile().getPath());
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Gagal export: " + e.getMessage());
        }
    }

    // Buat laporan HTML sederhana dan buka di browser
    public static void exportHTML(JTable table, String judul, String info) {
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new java.io.File(judul.replaceAll(" ", "_") + ".html"));
        int result = fc.showSaveDialog(null);
        if (result != JFileChooser.APPROVE_OPTION) return;

        DefaultTableModel model = (DefaultTableModel) table.getModel();

        StringBuilder html = new StringBuilder();
        html.append("<!DOCTYPE html><html><head>")
            .append("<meta charset='UTF-8'>")
            .append("<title>").append(judul).append("</title>")
            .append("<style>")
            .append("body { font-family: Arial, sans-serif; margin: 30px; }")
            .append("h2 { color: #2c3e50; text-align: center; }")
            .append(".info { text-align: center; color: #666; margin-bottom: 20px; }")
            .append("table { width: 100%; border-collapse: collapse; }")
            .append("th { background-color: #2c3e50; color: white; padding: 10px; text-align: left; }")
            .append("td { padding: 8px 10px; border-bottom: 1px solid #ddd; }")
            .append("tr:nth-child(even) { background-color: #f2f2f2; }")
            .append(".footer { margin-top: 20px; text-align: right; color: #888; font-size: 12px; }")
            .append("</style></head><body>")
            .append("<h2>").append(judul).append("</h2>")
            .append("<p class='info'>").append(info).append("</p>")
            .append("<table><thead><tr>");

        for (int i = 0; i < model.getColumnCount(); i++) {
            html.append("<th>").append(model.getColumnName(i)).append("</th>");
        }
        html.append("</tr></thead><tbody>");

        for (int row = 0; row < model.getRowCount(); row++) {
            html.append("<tr>");
            for (int col = 0; col < model.getColumnCount(); col++) {
                Object val = model.getValueAt(row, col);
                html.append("<td>").append(val != null ? val.toString() : "-").append("</td>");
            }
            html.append("</tr>");
        }

        html.append("</tbody></table>")
            .append("<div class='footer'>Dicetak pada: ").append(new java.util.Date()).append("</div>")
            .append("</body></html>");

        try (FileWriter fw = new FileWriter(fc.getSelectedFile())) {
            fw.write(html.toString());
            // Buka di browser default
            Desktop.getDesktop().browse(fc.getSelectedFile().toURI());
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Gagal export HTML: " + e.getMessage());
        }
    }
}