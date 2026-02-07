package qa.database;

import javax.sql.DataSource;
import java.sql.*;
import java.time.LocalDate;

public class PreviousTradeDateInitializer {

    // 🔹 Default → today
    public static void verifyAndFix(DataSource dataSource) {
        verifyAndFix(dataSource, LocalDate.now());
    }

    // 🔹 Reusable for backfill / recovery
    public static void verifyAndFix(
            DataSource dataSource,
            LocalDate currentTradeDate
    ) {

        try (Connection conn = dataSource.getConnection()) {

            /*
             * 1️⃣ Find the effective trading date
             *     (latest trade_date <= currentTradeDate)
             */
            String effectiveTradeDateSql =
                    "SELECT DISTINCT trade_date " +
                            "FROM master_candle " +
                            "WHERE trade_date <= ? " +
                            "ORDER BY trade_date DESC " +
                            "LIMIT 1";

            LocalDate tradeDate;

            try (PreparedStatement ps =
                         conn.prepareStatement(effectiveTradeDateSql)) {

                ps.setDate(1, Date.valueOf(currentTradeDate));

                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        System.out.println(
                                "No trading data found on or before " + currentTradeDate
                        );
                        return;
                    }
                    tradeDate = rs.getDate(1).toLocalDate();
                }
            }

            /*
             * 2️⃣ Find previous trading date
             */
            String prevTradeDateSql =
                    "SELECT DISTINCT trade_date " +
                            "FROM master_candle " +
                            "WHERE trade_date < ? " +
                            "ORDER BY trade_date DESC " +
                            "LIMIT 1";

            LocalDate previousTradeDate;

            try (PreparedStatement ps =
                         conn.prepareStatement(prevTradeDateSql)) {

                ps.setDate(1, Date.valueOf(tradeDate));

                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        System.out.println(
                                "No previous trading date found before " + tradeDate
                        );
                        return;
                    }
                    previousTradeDate = rs.getDate(1).toLocalDate();
                }
            }

            /*
             * 3️⃣ Check if mapping already exists
             */
            String existsSql =
                    "SELECT 1 FROM previous_trade_date_table WHERE trade_date = ?";

            try (PreparedStatement check = conn.prepareStatement(existsSql)) {
                check.setDate(1, Date.valueOf(tradeDate));

                try (ResultSet rs = check.executeQuery()) {
                    if (rs.next()) {
                        // idempotent behavior
                        return;
                    }
                }
            }

            /*
             * 4️⃣ Insert mapping
             */
            String insertSql =
                    "INSERT INTO previous_trade_date_table " +
                            "(trade_date, previous_trade_date) " +
                            "VALUES (?, ?)";

            try (PreparedStatement insert =
                         conn.prepareStatement(insertSql)) {

                insert.setDate(1, Date.valueOf(tradeDate));
                insert.setDate(2, Date.valueOf(previousTradeDate));
                insert.executeUpdate();
            }

            System.out.println(
                    "Inserted previous trade date mapping: " +
                            tradeDate + " -> " + previousTradeDate
            );

        } catch (Exception e) {
            throw new RuntimeException(
                    "Failed to verify previous trade date for " + currentTradeDate, e
            );
        }
    }
}
