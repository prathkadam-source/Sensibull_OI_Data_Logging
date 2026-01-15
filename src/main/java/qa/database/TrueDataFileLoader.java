package qa.database;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public class TrueDataFileLoader {

    private static final String FOLDER_PATH =
            "C:\\Users\\prath\\IdeaProjects\\TrueData_data\\Data_To_Be_Uploaded";

    private static final String DB_URL =
            "jdbc:postgresql://localhost:5432/market_data";

    private static final String DB_USER = "postgres";
    private static final String DB_PASSWORD = "Pra!hamesh200287";

    public static void uploadFileData() {

        File folder = new File(FOLDER_PATH);
        File[] textFiles = folder.listFiles((dir, name) -> name.endsWith(".txt"));

        if (textFiles == null || textFiles.length == 0) {
            System.out.println("❌ No text files found");
            return;
        }

        System.out.println("📂 Total files found: " + textFiles.length);

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {
            conn.setAutoCommit(false);

            for (File file : textFiles) {
                processFile(conn, file);
            }

            conn.commit();
            System.out.println("✅ All files processed successfully");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void processFile(Connection conn, File file) throws Exception {

        String stockSymbol = file.getName().replace(".txt", "").trim();
        int stockId = getOrCreateStockId(conn, stockSymbol);

        System.out.println("📄 Processing file: " + file.getName());

        String insertSql = """
            INSERT INTO master_candle
            (trade_date, candle_time, stock_id,
             open, high, low, close, volume)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?)
            ON CONFLICT DO NOTHING
        """;

        try (BufferedReader br = new BufferedReader(new FileReader(file));
             PreparedStatement ps = conn.prepareStatement(insertSql)) {

            String line;
            boolean isHeader = true;

            while ((line = br.readLine()) != null) {

                if (isHeader) {
                    isHeader = false;
                    continue;
                }

                String[] cols = line.split("\\t");

                LocalDateTime ts = LocalDateTime.parse(cols[0]);

                ps.setDate(1, Date.valueOf(ts.toLocalDate()));
                ps.setTime(2, Time.valueOf(ts.toLocalTime()));
                ps.setInt(3, stockId);
                ps.setBigDecimal(4, new BigDecimal(cols[1]));
                ps.setBigDecimal(5, new BigDecimal(cols[2]));
                ps.setBigDecimal(6, new BigDecimal(cols[3]));
                ps.setBigDecimal(7, new BigDecimal(cols[4]));
                ps.setLong(8, Long.parseLong(cols[5]));

                ps.addBatch();
            }

            ps.executeBatch();
        }

        catch (Exception e) {
            e.printStackTrace();
            System.out.println("Compare_Date_Time: " + e.getMessage() + " : FileName : " + stockSymbol);
        }

        System.out.println("✅ Loaded: " + stockSymbol);
    }

    private static int getOrCreateStockId(Connection conn, String stockSymbol) throws SQLException {

        String selectSql = "SELECT stock_id FROM stocks WHERE stock_symbol = ?";
        try (PreparedStatement ps = conn.prepareStatement(selectSql)) {
            ps.setString(1, stockSymbol);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        }

        String insertSql =
                "INSERT INTO stocks (stock_symbol) VALUES (?) RETURNING stock_id";

        try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
            ps.setString(1, stockSymbol);
            ResultSet rs = ps.executeQuery();
            rs.next();
            return rs.getInt(1);
        }
    }
}
