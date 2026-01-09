package qa.database;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.List;
import javax.sql.DataSource;
import java.sql.*;

import static qa.database.database_fuctions.dataSource;

public class CandleInserter {

    private final DataSource dataSource;

    public CandleInserter(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    private static final String INSERT_SQL =
            "INSERT INTO master_candle " +
                    "(trade_date, candle_time, stock_id, open, high, low, close, volume) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?) " +
                    "ON CONFLICT (trade_date, candle_time, stock_id) DO UPDATE SET " +
                    "open = EXCLUDED.open, high = EXCLUDED.high, low = EXCLUDED.low, close = EXCLUDED.close, volume = EXCLUDED.volume";

    public  void batchUpsert(List<Candle> candles) {

        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(INSERT_SQL)) {

            conn.setAutoCommit(false);

            for (Candle c : candles) {
                ps.setDate(1, Date.valueOf(c.tradeDate()));
                ps.setTime(2, Time.valueOf(c.candleTime()));
//                ps.setString(3, c.symbol());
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

            System.out.println("Inserted/Updated candles: " + candles.size());

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
