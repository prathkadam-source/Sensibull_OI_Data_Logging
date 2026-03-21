package qa.database;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class DailyPartitionInitializer {

    private static final DateTimeFormatter TABLE_FMT =
            DateTimeFormatter.ofPattern("yyyy_MM_dd");

    public static void createTodayPartitions(DataSource dataSource) {

        LocalDate today = LocalDate.now();
        LocalDate tomorrow = today.plusDays(1);
        String suffix = today.format(TABLE_FMT);

        createPartitionIfNotExists(
                dataSource,
                "master_candle",
                "master_candle_" + suffix,
                today,
                tomorrow
        );

        createPartitionIfNotExists(
                dataSource,
                "master_candle_15m",
                "master_candle_15m_" + suffix,
                today,
                tomorrow
        );

        createPartitionIfNotExists(
                dataSource,
                "candle_updation_status",
                "candle_updation_status_" + suffix,
                today,
                tomorrow
        );

        // sp_execution_log_YYYY_MM_DD
        createPartitionIfNotExists(
                dataSource,
                "sp_execution_log",
                "sp_execution_log_" + suffix,
                today,
                tomorrow
        );

//        // strategy_1_sell_trades_YYYY_MM_DD
//        createPartitionIfNotExists(
//                dataSource,
//                "strategy_1_sell_trades",
//                "strategy_1_sell_trades_" + suffix,
//                today,
//                tomorrow
//        );

        // st_1_sell_type_b_highest_Sell_fvg_block_YYYY_MM_DD
        createPartitionIfNotExists(
                dataSource,
                "st_7_a_sell_ll_to_lh_breakout",
                "st_7_a_sell_ll_to_lh_breakout_" + suffix,
                today,
                tomorrow
        );
    }

    private static void createPartitionIfNotExists(
            DataSource ds,
            String parentTable,
            String partitionTable,
            LocalDate from,
            LocalDate to) {

        String existsSql =
                "SELECT 1 FROM pg_class WHERE relname = ?";

        String createSql =
                "CREATE TABLE " + partitionTable + " " +
                        "PARTITION OF " + parentTable + " " +
                        "FOR VALUES FROM ('" + from + "') TO ('" + to + "')";

        try (Connection conn = ds.getConnection();
             PreparedStatement check = conn.prepareStatement(existsSql)) {

            check.setString(1, partitionTable);

            try (ResultSet rs = check.executeQuery()) {
                if (rs.next()) {
                    System.out.println("Partition already exists: " + partitionTable);
                    return;
                }
            }

            try (PreparedStatement create = conn.prepareStatement(createSql)) {
                create.execute();
                System.out.println("Created partition: " + partitionTable);
            }

        } catch (Exception e) {
            throw new RuntimeException(
                    "Failed to create partition: " + partitionTable, e);
        }
    }

//    private static void createPartitionIfNotExists(
//            DataSource ds,
//            String parentTable,
//            String partitionTable,
//            LocalDate from,
//            LocalDate to) {
//
//        String existsSql = "SELECT to_regclass(?)";
//
//        String createSql =
//                "CREATE TABLE IF NOT EXISTS " + partitionTable + " " +
//                        "PARTITION OF " + parentTable + " " +
//                        "FOR VALUES FROM (?) TO (?)";
//
//        try (Connection conn = ds.getConnection();
//             PreparedStatement check = conn.prepareStatement(existsSql)) {
//
//            check.setString(1, "public." + partitionTable);
//
//            try (ResultSet rs = check.executeQuery()) {
//                if (rs.next() && rs.getString(1) != null) {
//                    System.out.println("Partition already exists: " + partitionTable);
//                    return;
//                }
//            }
//
//            try (PreparedStatement create = conn.prepareStatement(createSql)) {
//
//                create.setObject(1, from);
//                create.setObject(2, to);
//
//                create.execute();
//
//                System.out.println("Created partition: " + partitionTable);
//            }
//
//        } catch (Exception e) {
//            throw new RuntimeException(
//                    "Failed to create partition: " + partitionTable, e);
//        }
//    }

    public static void createPartitionsForDate(
            DataSource dataSource,
            LocalDate tradeDate
    ) {

        LocalDate nextDay = tradeDate.plusDays(1);
        String suffix = tradeDate.format(TABLE_FMT);

        createPartitionIfNotExists(
                dataSource,
                "master_candle",
                "master_candle_" + suffix,
                tradeDate,
                nextDay
        );

        createPartitionIfNotExists(
                dataSource,
                "master_candle_15m",
                "master_candle_15m_" + suffix,
                tradeDate,
                nextDay
        );

        createPartitionIfNotExists(
                dataSource,
                "candle_updation_status",
                "candle_updation_status_" + suffix,
                tradeDate,
                nextDay
        );

        createPartitionIfNotExists(
                dataSource,
                "sp_execution_log",
                "sp_execution_log_" + suffix,
                tradeDate,
                nextDay
        );

//        createPartitionIfNotExists(
//                dataSource,
//                "strategy_1_sell_trades",
//                "strategy_1_sell_trades_" + suffix,
//                tradeDate,
//                nextDay
//        );

        createPartitionIfNotExists(
                dataSource,
                "st_7_a_sell_ll_to_lh_breakout",
                "st_7_a_sell_ll_to_lh_breakout_" + suffix,
                tradeDate,
                nextDay
        );

    }
}
