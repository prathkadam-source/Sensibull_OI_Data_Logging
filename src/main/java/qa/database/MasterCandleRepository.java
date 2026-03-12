package qa.database;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Time;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import qa.database.CandlePoint;

import static qa.database.database_fuctions.dataSource;

public class MasterCandleRepository {

    /**
     * Fetch last 50 close prices for a stock
     * IMPORTANT: Returned list is ordered OLDEST → NEWEST
     */
    public List<Double> getLastNCandlesCloses(
            Long stockId,
            Date tradeDate,
            Time candleTime,
            int limit
    ) throws Exception {

        String sql = """
            SELECT close
            FROM master_candle
            WHERE stock_id = ?
              AND (trade_date < ?
                   OR (trade_date = ? AND candle_time <= ?))
            ORDER BY trade_date DESC, candle_time DESC
            LIMIT ?
        """;

        List<Double> closes = new ArrayList<>(limit);

        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, stockId);
            ps.setDate(2, tradeDate);
            ps.setDate(3, tradeDate);
            ps.setTime(4, candleTime);
            ps.setInt(5, limit);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    closes.add(rs.getDouble("close"));
                }
            }
        }

        // 🔴 DB gives newest → oldest, ta4j needs oldest → newest
        Collections.reverse(closes);

        return closes;
    }

    /**
     * Update MACD histogram for a single candle
     */
    public void updateMacdHistogram(
            Connection conn,
            Long stockId,
            Date tradeDate,
            Time candleTime,
            Double histogram
    ) throws Exception {

        String sql = """
            UPDATE master_candle
            SET histogram = ?
            WHERE stock_id = ?
              AND trade_date = ?
              AND candle_time = ?
        """;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setDouble(1, histogram);
            ps.setLong(2, stockId);
            ps.setDate(3, tradeDate);
            ps.setTime(4, candleTime);

            ps.executeUpdate();
        }
    }

    public List<Long> getAllStocksForSlot(
            Date tradeDate,
            Time candleTime
    ) throws Exception {

        String sql = """
        SELECT DISTINCT stock_id
        FROM master_candle
        WHERE trade_date = ?
          AND candle_time = ?
        ORDER BY stock_id
    """;

        List<Long> stockIds = new ArrayList<>();

        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setDate(1, tradeDate);
            ps.setTime(2, candleTime);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    stockIds.add(rs.getLong("stock_id"));
                }
            }
        }

        return stockIds;
    }

    public double getClosePrice(
            long stockId,
            Date tradeDate,
            Time candleTime
    ) throws Exception {

        String sql = """
        SELECT close
        FROM master_candle
        WHERE stock_id = ?
          AND trade_date = ?
          AND candle_time = ?
    """;

        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, stockId);
            ps.setDate(2, tradeDate);
            ps.setTime(3, candleTime);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble("close");
                }
            }
        }

        return 0;
    }

    public PreviousMacdValues getPreviousMacdValues(
            long stockId,
            Date tradeDate,
            Time candleTime
    ) throws Exception {

        String sql = """
        SELECT fast_ema, slow_ema, signal
        FROM master_candle
        WHERE stock_id = ?
          AND (trade_date, candle_time) < (?, ?)
        ORDER BY trade_date DESC, candle_time DESC
        LIMIT 1
    """;

        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, stockId);
            ps.setDate(2, tradeDate);
            ps.setTime(3, candleTime);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    PreviousMacdValues prev = new PreviousMacdValues();

                    prev.fastEMA = rs.getDouble("fast_ema");
                    prev.slowEMA = rs.getDouble("slow_ema");
                    prev.signal = rs.getDouble("signal");

                    return prev;
                }
            }
        }

        return null;
    }

    public void updateMacd(
            Connection conn,
            long stockId,
            Date tradeDate,
            Time candleTime,
            double fastEMA,
            double slowEMA,
            double macd,
            double signal,
            double histogram
    ) throws Exception {

        String sql = """
        UPDATE master_candle
        SET fast_ema = ?,
            slow_ema = ?,
            macd = ?,
            signal = ?,
            histogram = ?
        WHERE stock_id = ?
          AND trade_date = ?
          AND candle_time = ?
    """;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setDouble(1, fastEMA);
            ps.setDouble(2, slowEMA);
            ps.setDouble(3, macd);
            ps.setDouble(4, signal);
            ps.setDouble(5, histogram);

            ps.setLong(6, stockId);
            ps.setDate(7, tradeDate);
            ps.setTime(8, candleTime);

            ps.executeUpdate();
        }
    }

}
