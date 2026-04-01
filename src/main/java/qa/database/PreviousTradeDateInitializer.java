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

        String checkExistsQuery =
                "SELECT 1 FROM previous_trade_date_table WHERE trade_date = ?";

        String insertSql =
                "INSERT INTO previous_trade_date_table(trade_date, previous_trade_date) " +
                        "VALUES (?, ?) " +
                        "ON CONFLICT (trade_date) DO NOTHING";

        try (
                Connection conn = dataSource.getConnection();
                PreparedStatement psPrev = conn.prepareStatement(prevDateQuery);
                PreparedStatement psCheck = conn.prepareStatement(checkExistsQuery);
                PreparedStatement insert = conn.prepareStatement(insertSql)
        ) {

            LocalDate current = startDate;
            int inserted = 0;

            while (!current.isAfter(endDate)) {

                Date currentSqlDate = Date.valueOf(current);

                // -----------------------------------
                // ✅ STEP 1: Skip if already exists
                // -----------------------------------
                psCheck.setDate(1, currentSqlDate);
                ResultSet rsCheck = psCheck.executeQuery();

                if (rsCheck.next()) {
                    System.out.println(
                            "ℹ Already exists → Skipping " + current
                    );
                    current = current.plusDays(1);
                    continue;
                }

                // -----------------------------------
                // ✅ STEP 2: Fetch from master_candle
                // -----------------------------------
                psPrev.setDate(1, currentSqlDate);
                ResultSet rsPrev = psPrev.executeQuery();

                if (!rsPrev.next()) {
                    throw new RuntimeException(
                            "Unexpected DB issue while fetching previous date for " + current
                    );
                }

                Date prevDateSql = rsPrev.getDate(1);

                if (prevDateSql == null) {

                    // 🔴 No historical data exists at all
                    System.out.println(
                            "⚠ Skipping " + current +
                                    " → No historical data in master_candle (system not initialized)"
                    );

                    current = current.plusDays(1);
                    continue;
                }

                LocalDate prevDate = prevDateSql.toLocalDate();

                // -----------------------------------
                // ✅ STEP 3: Insert mapping
                // -----------------------------------
                insert.setDate(1, currentSqlDate);
                insert.setDate(2, prevDateSql);

                int rows = insert.executeUpdate();

                if (rows > 0) {
                    System.out.println(
                            "✅ Inserted → " + current +
                                    " → Previous: " + prevDate
                    );
                    inserted++;
                }

                current = current.plusDays(1);
            }

            if (inserted == 0) {
                System.out.println(
                        "ℹ No new mappings created for range "
                                + startDate + " → " + endDate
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




// <editor-fold desc="old code">
//package qa.database;
//
//import javax.sql.DataSource;
//import java.sql.*;
//import java.time.LocalDate;
//
//public class PreviousTradeDateInitializer {
//
//    // -------------------------------
//    // Daily execution
//    // -------------------------------
//    public static void verifyAndFix(DataSource dataSource) {
//
//        LocalDate today = LocalDate.now();
//        verifyAndFixRange(dataSource, today, today);
//    }
//
//    // -------------------------------
//    // Backfill execution
//    // -------------------------------
//    public static void verifyAndFixRange(
//            DataSource dataSource,
//            LocalDate startDate,
//            LocalDate endDate) {
//
//        String prevDateQuery =
//                "SELECT MAX(trade_date) " +
//                        "FROM master_candle " +
//                        "WHERE trade_date < ?";
//
//        String insertSql =
//                "INSERT INTO previous_trade_date_table(trade_date, previous_trade_date) " +
//                        "VALUES (?, ?) " +
//                        "ON CONFLICT (trade_date) DO NOTHING";
//
//        try (
//                Connection conn = dataSource.getConnection();
//                PreparedStatement psPrev = conn.prepareStatement(prevDateQuery);
//                PreparedStatement insert = conn.prepareStatement(insertSql)
//        ) {
//
//            LocalDate current = startDate;
//            int inserted = 0;
//
//            while (!current.isAfter(endDate)) {
//
//                Date currentSqlDate = Date.valueOf(current);
//
//                // 🔹 Find previous trading date from master_candle
//                psPrev.setDate(1, currentSqlDate);
//                ResultSet rsPrev = psPrev.executeQuery();
//
//                if (!rsPrev.next() || rsPrev.getDate(1) == null) {
//
//                    System.out.println(
//                            "⚠ No previous trading date found in master_candle for "
//                                    + current
//                    );
//
//                    current = current.plusDays(1);
//                    continue;
//                }
//
//                Date prevDateSql = rsPrev.getDate(1);
//                LocalDate prevDate = prevDateSql.toLocalDate();
//
//                insert.setDate(1, currentSqlDate);
//                insert.setDate(2, prevDateSql);
//
//                int rows = insert.executeUpdate();
//
//                if (rows > 0) {
//                    System.out.println(
//                            "Trading date : "
//                                    + current
//                                    + " → Previous date : "
//                                    + prevDate
//                    );
//                    inserted++;
//                }
//
//                current = current.plusDays(1);
//            }
//
//            if (inserted == 0) {
//                System.out.println(
//                        "No new previous-trade-date mappings created for range "
//                                + startDate + " → " + endDate
//                                + ", as previous date already exists"
//                );
//            }
//
//        } catch (Exception e) {
//
//            throw new RuntimeException(
//                    "Previous trade date initialization failed for range "
//                            + startDate + " → " + endDate,
//                    e
//            );
//        }
//    }
//}

// </editor-fold>