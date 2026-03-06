package qa.database;

import javax.sql.DataSource;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class SQL_Query_5min_Batch_CandleInserter {

    private final DataSource dataSource;

    public SQL_Query_5min_Batch_CandleInserter(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    // ------------------------------------------------------------------
    // 🔹 INSERT / UPDATE 5-min candles
    // ------------------------------------------------------------------
    private static final String INSERT_SQL =
            "INSERT INTO master_candle " +
                    "(trade_date, candle_time, stock_id, open, high, low, close, volume) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?) " +
                    "ON CONFLICT (trade_date, candle_time, stock_id) DO UPDATE SET " +
                    "open = EXCLUDED.open, " +
                    "high = EXCLUDED.high, " +
                    "low = EXCLUDED.low, " +
                    "close = EXCLUDED.close, " +
                    "volume = EXCLUDED.volume";

    public void batchUpsert(List<Candle> candles) {

        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(INSERT_SQL)) {

            conn.setAutoCommit(false);

            for (Candle c : candles) {

                ps.setDate(1, Date.valueOf(c.tradeDate()));
                ps.setTime(2, Time.valueOf(c.candleTime()));
                ps.setDouble(3, c.symbol_id());
                ps.setDouble(4, c.open());
                ps.setDouble(5, c.high());
                ps.setDouble(6, c.low());
                ps.setDouble(7, c.close());
                ps.setDouble(8, c.volume());

                ps.addBatch();
            }

            ps.executeBatch();
            conn.commit();

            System.out.println(
                    "✅ Inserted/Updated candles: " + candles.size()
            );

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ------------------------------------------------------------------
    // 🧹 POST-MARKET CLEANUP
    // Remove 15:30 candle for given trade date
    // ------------------------------------------------------------------
    private static final String DELETE_1530_SQL =
            "DELETE FROM master_candle " +
                    "WHERE trade_date = ? " +
                    "AND candle_time = TIME '15:30:00'";

    /**
     * Post-market cleanup to ensure no partial / corrupt 15:30 candle exists.
     * Safe to run multiple times (idempotent).
     */
    public void cleanup1530Candle(LocalDate tradeDate) {

        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(DELETE_1530_SQL)) {

            ps.setDate(1, Date.valueOf(tradeDate));

            int deleted = ps.executeUpdate();

            String ts = LocalDateTime.now()
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS"));

            if (deleted > 0) {
                System.out.println(
                        "[" + ts + "] 🧹 Post-market cleanup: deleted " +
                                deleted + " record(s) for 15:30 candle on " + tradeDate
                );
            } else {
                System.out.println(
                        "[" + ts + "] 🧹 Post-market cleanup: no 15:30 candle found for " +
                                tradeDate
                );
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ------------------------------------------------------------------
// 🔥 HARD CLEAN: delete all candles for a trade date
// ------------------------------------------------------------------
    private static final String DELETE_BY_DATE_SQL =
            "DELETE FROM st_1_sell_type_b_highest_Sell_fvg_block WHERE st_main_sell_fvg_occurence_date = ?";

    /**
     * Deletes all strategy_1_sell_trades rows for a given trade date.
     * Used for clean re-download scenarios.
     */
    public void delete_Strategy_1_sell_trades_Partition_Date(LocalDate tradeDate) {

        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(DELETE_BY_DATE_SQL)) {

            ps.setDate(1, Date.valueOf(tradeDate));

            int deleted = ps.executeUpdate();

            String ts = LocalDateTime.now()
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS"));

            System.out.println(
                    "[" + ts + "] 🔥 Deleted " + deleted +
                            " rows from st_1_sell_type_b_highest_Sell_fvg_block for st_main_sell_fvg_occurence_date = " + tradeDate
            );

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}
