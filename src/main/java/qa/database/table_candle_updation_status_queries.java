package qa.database;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.time.LocalDate;
import java.time.LocalTime;
import javax.sql.DataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class table_candle_updation_status_queries {

    public DataSource dataSource;

    public table_candle_updation_status_queries(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    private final String UPDATE_CANDLE_DATA_UPDATION_STATUS_SQL =
            "UPDATE candle_updation_status " +
                    "SET data_updation_status = ?, " +
                    "    data_updation_time_for_slot = ? " +
                    "WHERE trade_date = ? " +
                    "  AND candle_time = ?";

    private final String UPDATE_ALL_SP_EXECUTION_TIME_SQL =
            "UPDATE candle_updation_status " +
                    "SET sps_exe_completion_time_for_slot = ? " +
                    "WHERE trade_date = ? " +
                    "  AND candle_time = ?";

    private final String INSERT_TODAYS_CANDLE_SLOT_SQL =
            "INSERT INTO candle_updation_status (trade_date, candle_time) " +
                    "SELECT ?, ? " +
                    "WHERE NOT EXISTS ( " +
                    "    SELECT 1 FROM candle_updation_status " +
                    "    WHERE trade_date = ? AND candle_time = ? " +
                    ")";

    /**
     * Call this AFTER partition creation
     */
    public void upsertTodayCandleSlots() throws SQLException {

        LocalDate tradeDate = LocalDate.now();

        List<LocalTime> candleTimes = generate5MinCandles(
                LocalTime.of(9, 15),
                LocalTime.of(15, 30)
        );

        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(INSERT_TODAYS_CANDLE_SLOT_SQL)) {

//            conn.setAutoCommit(false);

            for (LocalTime candleTime : candleTimes) {
                ps.setDate(1, Date.valueOf(tradeDate));
                ps.setTime(2, Time.valueOf(candleTime));
                ps.setDate(3, Date.valueOf(tradeDate));
                ps.setTime(4, Time.valueOf(candleTime));
                ps.addBatch();
            }

            ps.executeBatch();
//            conn.commit();

        } catch (Exception e) {
            throw e; // let caller decide (scheduler / job)
        }
    }

    /**
     * Generates 5-minute candle slots
     */
    public List<LocalTime> generate5MinCandles(
            LocalTime start,
            LocalTime end
    ) {
        List<LocalTime> times = new ArrayList<>();

        for (LocalTime t = start; !t.isAfter(end); t = t.plusMinutes(5)) {
            times.add(t);
        }
        return times;
    }

    public void update_Candle_Updation_Status(LocalDate tradeDate, LocalTime candleTime, String status) {

        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(UPDATE_CANDLE_DATA_UPDATION_STATUS_SQL)) {

           // conn.setAutoCommit(false);

            ps.setString(1, status);
            ps.setTime(2, Time.valueOf(LocalTime.now())); // HH:MM:SS
            ps.setDate(3, Date.valueOf(tradeDate));
            ps.setTime(4, Time.valueOf(candleTime));

            int rowsUpdated = ps.executeUpdate();

//            conn.commit();  // ✅ THIS WAS MISSING

            if (rowsUpdated == 0) {
                System.err.println(
                        "⚠ No row found for trade_date=" + tradeDate +
                                ", candle_time=" + candleTime
                );
            }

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

    public void update_All_SP_Execution_Completion_Time_for_slot(LocalDate tradeDate, LocalTime candleTime) {

        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(UPDATE_ALL_SP_EXECUTION_TIME_SQL)) {

//             conn.setAutoCommit(false);

            ps.setTime(1, Time.valueOf(LocalTime.now())); // HH:MM:SS
            ps.setDate(2, Date.valueOf(tradeDate));
            ps.setTime(3, Time.valueOf(candleTime));

            int rowsUpdated = ps.executeUpdate();

//            conn.commit();  // ✅ THIS WAS MISSING

            if (rowsUpdated == 0) {
                System.err.println(
                        "⚠ No row found for trade_date=" + tradeDate +
                                ", candle_time=" + candleTime
                );
            }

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
