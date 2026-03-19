package qa.database;

import javax.sql.DataSource;
import java.sql.*;
import java.time.LocalDate;

public class PreviousTradeDateInitializer {

    // -------------------------------
    // Daily execution
    // -------------------------------
    public static void verifyAndFix(DataSource dataSource) {

        LocalDate today = LocalDate.now();
        verifyAndFixRange(dataSource, today, today);
    }

    // -------------------------------
    // Backfill execution
    // -------------------------------
    public static void verifyAndFixRange(
            DataSource dataSource,
            LocalDate startDate,
            LocalDate endDate) {

        String prevDateQuery =
                "SELECT MAX(trade_date) " +
                        "FROM master_candle " +
                        "WHERE trade_date < ?";

        String insertSql =
                "INSERT INTO previous_trade_date_table(trade_date, previous_trade_date) " +
                        "VALUES (?, ?) " +
                        "ON CONFLICT (trade_date) DO NOTHING";

        try (
                Connection conn = dataSource.getConnection();
                PreparedStatement psPrev = conn.prepareStatement(prevDateQuery);
                PreparedStatement insert = conn.prepareStatement(insertSql)
        ) {

            LocalDate current = startDate;
            int inserted = 0;

            while (!current.isAfter(endDate)) {

                Date currentSqlDate = Date.valueOf(current);

                // 🔹 Find previous trading date from master_candle
                psPrev.setDate(1, currentSqlDate);
                ResultSet rsPrev = psPrev.executeQuery();

                if (!rsPrev.next() || rsPrev.getDate(1) == null) {

                    System.out.println(
                            "⚠ No previous trading date found in master_candle for "
                                    + current
                    );

                    current = current.plusDays(1);
                    continue;
                }

                Date prevDateSql = rsPrev.getDate(1);
                LocalDate prevDate = prevDateSql.toLocalDate();

                insert.setDate(1, currentSqlDate);
                insert.setDate(2, prevDateSql);

                int rows = insert.executeUpdate();

                if (rows > 0) {
                    System.out.println(
                            "Trading date : "
                                    + current
                                    + " → Previous date : "
                                    + prevDate
                    );
                    inserted++;
                }

                current = current.plusDays(1);
            }

            if (inserted == 0) {
                System.out.println(
                        "No new previous-trade-date mappings created for range "
                                + startDate + " → " + endDate
                                + ", as previous date already exists"
                );
            }

        } catch (Exception e) {

            throw new RuntimeException(
                    "Previous trade date initialization failed for range "
                            + startDate + " → " + endDate,
                    e
            );
        }
    }
}