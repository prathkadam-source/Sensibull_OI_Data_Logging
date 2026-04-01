package qa.database;

import java.math.BigDecimal;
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

    public static String resolveTable(String tableName) {
        return switch (tableName) {
            case "master_candle", "master_candle_15m" , "master_candle_1h" -> tableName;
            default -> throw new IllegalArgumentException("Invalid table: " + tableName);
        };
    }

    /**
     * Fetch last 50 close prices for a stock
     * IMPORTANT: Returned list is ordered OLDEST → NEWEST
     */
    public List<Double> getLastNCandlesCloses(
            Long stockId,
            Date tradeDate,
            Time candleTime,
            int limit,
            String tableName
    ) throws Exception {

        String resolvedTable = resolveTable(tableName);

        String sql =
                "SELECT mc.close " +
                        "FROM public." + resolvedTable + " mc " +
                        "WHERE mc.stock_id = ? " +
                        "AND (mc.trade_date < ? " +
                        "     OR (mc.trade_date = ? AND mc.candle_time <= ?)) " +
                        "ORDER BY mc.trade_date DESC, mc.candle_time DESC " +
                        "LIMIT ?";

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

        Collections.reverse(closes);
        return closes;
    }

    public List<Long> getAllStocksForSlot(
            Date tradeDate,
            Time candleTime,
            String tableName
    ) throws Exception {

        String resolvedTable = resolveTable(tableName);

        String sql =
                "SELECT DISTINCT mc.stock_id " +
                        "FROM public." + resolvedTable + " mc " +
                        "WHERE mc.trade_date = ? " +
                        "AND mc.candle_time = ? " +
                        "ORDER BY mc.stock_id";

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
            Time candleTime,
            String tableName
    ) throws Exception {

        String resolvedTable = resolveTable(tableName);

        String sql =
                "SELECT mc.close " +
                        "FROM public." + resolvedTable + " mc " +
                        "WHERE mc.stock_id = ? " +
                        "AND mc.trade_date = ? " +
                        "AND mc.candle_time = ?";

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
//    public double getClosePrice(
//            long stockId,
//            Date tradeDate,
//            Time candleTime,
//            String tableName
//    ) throws Exception {
//
//        String sql = """
//            SELECT close
//            FROM """ + tableName + """
//            WHERE stock_id = ?
//              AND trade_date = ?
//              AND candle_time = ?
//        """;
//
//        try (Connection conn = dataSource.getConnection();
//             PreparedStatement ps = conn.prepareStatement(sql)) {
//
//            ps.setLong(1, stockId);
//            ps.setDate(2, tradeDate);
//            ps.setTime(3, candleTime);
//
//            try (ResultSet rs = ps.executeQuery()) {
//                if (rs.next()) {
//                    return rs.getDouble("close");
//                }
//            }
//        }
//
//        return 0;
//    }

    public PreviousMacdValues getPreviousMacdValues(
            long stockId,
            Date tradeDate,
            Time candleTime,
            String tableName
    ) throws Exception {

        String resolvedTable = resolveTable(tableName);

        String sql =
                "SELECT mc.fast_ema, mc.slow_ema, mc.signal " +
                        "FROM public." + resolvedTable + " mc " +
                        "WHERE mc.stock_id = ? " +
                        "AND (mc.trade_date, mc.candle_time) < (?, ?) " +
                        "ORDER BY mc.trade_date DESC, mc.candle_time DESC " +
                        "LIMIT 1";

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
            double histogram,
            String tableName
    ) throws Exception {
        String resolvedTable = resolveTable(tableName);

        String sql =
                "UPDATE public." + resolvedTable + " mc " +
                        "SET fast_ema = ?, " +
                        "    slow_ema = ?, " +
                        "    macd = ?, " +
                        "    signal = ?, " +
                        "    histogram = ? " +
                        "WHERE mc.stock_id = ? " +
                        "AND mc.trade_date = ? " +
                        "AND mc.candle_time = ?";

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
