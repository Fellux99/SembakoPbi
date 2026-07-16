package util;
import database.DatabaseConnection;
import java.sql.*;
import java.time.LocalDate;

public class GenerateKode {
    public static String generateNota(String prefix, String tabel, String kolom) {
        String tanggal = LocalDate.now().toString().replaceAll("-","");
        String sql = "SELECT COUNT(*) FROM " + tabel + " WHERE DATE(tanggal)=CURDATE()";
        try (Statement st = DatabaseConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) {
                int urut = rs.getInt(1) + 1;
                return prefix + tanggal + String.format("%04d", urut);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return prefix + tanggal + "0001";
    }
}