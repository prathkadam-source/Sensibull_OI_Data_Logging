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

    // =========================================================
    // ✅ MAIN ENTRY (TODAY)
    // =========================================================
    public static void createTodayPartitions(DataSource dataSource) {

        LocalDate today = LocalDate.now();

        // 🔥 Fetch previous trading date from DB
        LocalDate previousTradeDate = getPreviousTradeDate(dataSource, today);

        System.out.println("Creating partitions for TODAY: " + today +
                " and PREVIOUS: " + previousTradeDate);

        createPartitionsForSingleDate(dataSource, today);
        createPartitionsForSingleDate(dataSource, previousTradeDate);
    }

    // =========================================================
    // ✅ MAIN ENTRY (CUSTOM DATE - BACKTEST SAFE)
    // =========================================================
    public static void createPartitionsForDate(
            DataSource dataSource,
            LocalDate tradeDate
    ) {

        // 🔥 Fetch previous trading date from DB
        LocalDate previousTradeDate = getPreviousTradeDate(dataSource, tradeDate);

        System.out.println("Creating partitions for TRADE DATE: " + tradeDate +
                " and PREVIOUS: " + previousTradeDate);

        createPartitionsForSingleDate(dataSource, tradeDate);
        createPartitionsForSingleDate(dataSource, previousTradeDate);
    }

    // =========================================================
    // 🔁 CORE LOGIC (REUSABLE)
    // =========================================================
    private static void createPartitionsForSingleDate(
            DataSource dataSource,
            LocalDate date
    ) {

        LocalDate nextDay = date.plusDays(1);
        String suffix = date.format(TABLE_FMT);

        createPartitionIfNotExists(
                dataSource,
                "master_candle",
                "master_candle_" + suffix,
                date,
                nextDay
        );

        createPartitionIfNotExists(
                dataSource,
                "master_candle_15m",
                "master_candle_15m_" + suffix,
                date,
                nextDay
        );

        createPartitionIfNotExists(
                dataSource,
                "master_candle_1h",
                "master_candle_1h_" + suffix,
                date,
                nextDay
        );

        createPartitionIfNotExists(
                dataSource,
                "candle_updation_status",
                "candle_updation_status_" + suffix,
                date,
                nextDay
        );

        createPartitionIfNotExists(
                dataSource,
                "sp_execution_log",
                "sp_execution_log_" + suffix,
                date,
                nextDay
        );

        createPartitionIfNotExists(
                dataSource,
                "st_7_a_sell_ll_to_lh_breakout",
                "st_7_a_sell_ll_to_lh_breakout_" + suffix,
                date,
                nextDay
        );

        createPartitionIfNotExists(
                dataSource,
                "st_7_b_sell_15min_ll_to_lh_breakout",
                "st_7_b_sell_15min_ll_to_lh_breakout_" + suffix,
                date,
                nextDay
        );
    }

    // =========================================================
    // 🧠 FETCH PREVIOUS TRADE DATE
    // =========================================================
    public static LocalDate getPreviousTradeDate(DataSource dataSource, LocalDate tradeDate) {

        String sql = "SELECT previous_trade_date FROM previous_trade_date_table WHERE trade_date = ?";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setDate(1, java.sql.Date.valueOf(tradeDate));

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getDate("previous_trade_date").toLocalDate();
                } else {
                    throw new RuntimeException("No previous_trade_date found for " + tradeDate);
                }
            }

        } catch (Exception e) {
            throw new RuntimeException("Error fetching previous_trade_date for " + tradeDate, e);
        }
    }

    // =========================================================
    // 🏗️ CREATE PARTITION IF NOT EXISTS
    // =========================================================
    private static void createPartitionIfNotExists(
            DataSource ds,
            String parentTable,
            String partitionTable,
            LocalDate from,
            LocalDate to) {

        String existsSql = "SELECT 1 FROM pg_class WHERE relname = ?";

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
}