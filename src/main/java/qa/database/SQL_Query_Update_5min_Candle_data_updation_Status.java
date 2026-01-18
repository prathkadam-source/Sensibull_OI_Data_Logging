package qa.database;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import javax.sql.DataSource;
import java.sql.*;

public class SQL_Query_Update_5min_Candle_data_updation_Status {

    public DataSource dataSource;

    public SQL_Query_Update_5min_Candle_data_updation_Status(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public final String INSERT_SQL =
            "INSERT INTO candle_updation_status " +
                    "(trade_date, candle_time, updation_status) " +
                    "VALUES (?, ?, ?) " +
                    "ON CONFLICT (trade_date, candle_time) " +
                    "DO UPDATE SET updation_status = EXCLUDED.updation_status";

//    public  void upsertStatus(LocalDate tradeDate, LocalTime candleTime, String status) {
//
//        try (Connection conn = dataSource.getConnection();
//             PreparedStatement ps = conn.prepareStatement(INSERT_SQL)) {
//
//            conn.setAutoCommit(false);
//
//            ps.setDate(1, Date.valueOf(tradeDate));
//            ps.setTime(2, Time.valueOf(candleTime));
//            ps.setString(3, status);
//
//            ps.executeUpdate();
//
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//    }

    public void upsertStatus(LocalDate tradeDate, LocalTime candleTime, String status) {

        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(INSERT_SQL)) {

           // conn.setAutoCommit(false);

            ps.setDate(1, Date.valueOf(tradeDate));
            ps.setTime(2, Time.valueOf(candleTime));
            ps.setString(3, status);

            ps.executeUpdate();

            conn.commit();   // ✅ THIS WAS MISSING

        } catch (Exception e) {
            e.printStackTrace();
            // rollback must be explicit
            try (Connection conn = dataSource.getConnection()) {
                conn.rollback();
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
    }

}
