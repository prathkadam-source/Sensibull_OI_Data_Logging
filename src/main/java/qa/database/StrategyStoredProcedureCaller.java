package qa.database;

import javax.sql.DataSource;
import java.sql.*;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

import qa.commonfuctions.Constants;
import qa.technicalIndicators.Fast_MACD_HFT;

import static qa.database.CandleTableConstants.MASTER_CANDLE_15M;
import static qa.database.CandleTableConstants.MASTER_CANDLE_5M;
import static qa.database.database_fuctions.dataSource;


public class StrategyStoredProcedureCaller {
    public DataSource dataSource;

    // 2️⃣ MACD Histogram (ta4j)
    MasterCandleRepository masterRepo = new MasterCandleRepository();
    String ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

//    Ta4j_Lib_Inbuild_Tech_Indicator macdIndicator = new Ta4j_Lib_Inbuild_Tech_Indicator(masterRepo);
    MasterCandleRepository masterCandleRepository = new MasterCandleRepository();
    Fast_MACD_HFT macdIndicator =  new Fast_MACD_HFT(masterCandleRepository);

//    private final table_candle_updation_status_queries candleStatusQueries;

    public StrategyStoredProcedureCaller(DataSource dataSource) {
        this.dataSource = dataSource;
        // 👇 create dependency here
//        this.candleStatusQueries =
//                new table_candle_updation_status_queries(dataSource, this);
    }

    // 15 min restriction
    private boolean is15MinExecutionTime(Time candleTime) {
        LocalTime t = candleTime.toLocalTime();

        return t.equals(LocalTime.of(9, 25))  ||
                t.equals(LocalTime.of(9, 40))  ||
                t.equals(LocalTime.of(9, 55))  ||
                t.equals(LocalTime.of(10, 10)) ||
                t.equals(LocalTime.of(10, 25)) ||
                t.equals(LocalTime.of(10, 40)) ||
                t.equals(LocalTime.of(10, 55)) ||
                t.equals(LocalTime.of(11, 10)) ||
                t.equals(LocalTime.of(11, 25)) ||
                t.equals(LocalTime.of(11, 40)) ||
                t.equals(LocalTime.of(11, 55)) ||
                t.equals(LocalTime.of(12, 10)) ||
                t.equals(LocalTime.of(12, 25)) ||
                t.equals(LocalTime.of(12, 40)) ||
                t.equals(LocalTime.of(12, 55)) ||
                t.equals(LocalTime.of(13, 10)) ||
                t.equals(LocalTime.of(13, 25)) ||
                t.equals(LocalTime.of(13, 40)) ||
                t.equals(LocalTime.of(13, 55)) ||
                t.equals(LocalTime.of(14, 10)) ||
                t.equals(LocalTime.of(14, 25)) ||
                t.equals(LocalTime.of(14, 40)) ||
                t.equals(LocalTime.of(14, 55)) ||
                t.equals(LocalTime.of(15, 10)) ||
                t.equals(LocalTime.of(15, 25));
    }

    // 1 Hour restriction

    private boolean is1HourExecutionTime(Time candleTime) {
        LocalTime t = candleTime.toLocalTime();

        return t.equals(LocalTime.of(10, 10)) ||
                t.equals(LocalTime.of(11, 10)) ||
                t.equals(LocalTime.of(12, 10)) ||
                t.equals(LocalTime.of(13, 10)) ||
                t.equals(LocalTime.of(14, 10)) ||
                t.equals(LocalTime.of(15, 10)) ||
                t.equals(LocalTime.of(15, 25));
    }

    // <editor-fold desc="master_candle 5 Min candle">
    public void updateSMA12(Connection conn, Date tradeDate, Time candleTime) throws SQLException  {

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + "➡ Start sp_wrapper_update_sma_12 at " + tradeDate + " " + candleTime);

        String sql = "CALL sp_wrapper_update_sma_12(?, ?)";

        try (CallableStatement cs =
                     conn.prepareCall(sql)) {

            cs.setDate(1, tradeDate);
            cs.setTime(2, candleTime);

            cs.execute();

        } catch (Exception e) {
            e.printStackTrace();
        }

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + " End ✅ SMA-12 updated | "
                + tradeDate + " " + candleTime + " | ");
    }

    public void update_histogram_candle_color_and_crossover_slot(Connection conn, Date tradeDate, Time candleTime) throws SQLException  {

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + "➡ Start sp_wrapper_update_histogram_candle_color_and_crossover_slot at " + tradeDate + " " + candleTime);

        String sql = "CALL sp_wrapper_update_histogram_candle_color_and_crossover_slot(?, ?)";

        try (CallableStatement cs =
                     conn.prepareCall(sql)) {

            cs.setDate(1, tradeDate);
            cs.setTime(2, candleTime);

            cs.execute();

        } catch (Exception e) {
            e.printStackTrace();
        }

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + " End ✅ sp_wrapper_update_histogram_candle_color_and_crossover_slot | "
                + tradeDate + " " + candleTime + " | ");
    }

    public void sp_5m_compute_histo_rg_combo_Curr_lowest_n_prev_highest_value(Connection conn, Date tradeDate, Time candleTime) throws SQLException  {

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + "➡ Start sp_wrapper_5m_compute_histo_rg_combo_Cur_low_n_prev_high_value at " + tradeDate + " " + candleTime);

        String sql = "CALL sp_wrapper_5m_compute_histo_rg_combo_Cur_low_n_prev_high_value(?, ?)";

        try (CallableStatement cs =
                     conn.prepareCall(sql)) {

            cs.setDate(1, tradeDate);
            cs.setTime(2, candleTime);

            cs.execute();

        } catch (Exception e) {
            e.printStackTrace();
        }

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + " End ✅ sp_wrapper_5m_compute_histo_rg_combo_Cur_low_n_prev_high_value | "
                + tradeDate + " " + candleTime + " | ");
    }
    public void sp_5m_compute_histo_gr_combo_Curr_highest_n_prev_lowest_value(Connection conn, Date tradeDate, Time candleTime) throws SQLException  {

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + "➡ Start sp_wrapper_5m_compute_histo_gr_combo_Cur_high_n_prev_low_value at " + tradeDate + " " + candleTime);

        String sql = "CALL sp_wrapper_5m_compute_histo_gr_combo_Cur_high_n_prev_low_value(?, ?)";

        try (CallableStatement cs =
                     conn.prepareCall(sql)) {

            cs.setDate(1, tradeDate);
            cs.setTime(2, candleTime);

            cs.execute();

        } catch (Exception e) {
            e.printStackTrace();
        }

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + " End ✅ sp_wrapper_5m_compute_histo_gr_combo_Cur_high_n_prev_low_value | "
                + tradeDate + " " + candleTime + " | ");
    }

    public void update_sma_12_of_histogram_for_slot(Connection conn, Date tradeDate, Time candleTime) throws SQLException  {

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + "➡ Start sp_wrapper_update_sma_12_of_histogram_for_slot at " + tradeDate + " " + candleTime);

        String sql = "CALL sp_wrapper_update_sma_12_of_histogram_for_slot(?, ?)";

        try (CallableStatement cs =
                     conn.prepareCall(sql)) {

            cs.setDate(1, tradeDate);
            cs.setTime(2, candleTime);

            cs.execute();

        } catch (Exception e) {
            e.printStackTrace();
        }

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + " End ✅ sp_wrapper_update_sma_12_of_histogram_for_slot | "
                + tradeDate + " " + candleTime + " | ");
    }

    public void update_supertrnd_values_of_master_candle_table(Connection conn, Date tradeDate, Time candleTime) throws SQLException  {

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + "➡ Start sp_wrapper_update_supertrnd_values_of_master_candle_table at " + tradeDate + " " + candleTime);

        String sql = "CALL sp_wrapper_update_supertrnd_values_of_master_candle_table(?, ?)";

        try (CallableStatement cs =
                     conn.prepareCall(sql)) {

            cs.setDate(1, tradeDate);
            cs.setTime(2, candleTime);

            cs.execute();

        } catch (Exception e) {
            e.printStackTrace();
        }

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + " End ✅ sp_wrapper_update_supertrnd_values_of_master_candle_table | "
                + tradeDate + " " + candleTime + " | ");
    }

    public void update_buy_and_sell_fvg_for_slot(Connection conn, Date tradeDate, Time candleTime) throws SQLException{

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + "➡ Start sp_wrapper_update_buy_and_sell_fvg_for_slot at " + tradeDate + " " + candleTime);

        String sql = "CALL sp_wrapper_update_buy_and_sell_fvg_for_slot(?, ?)";

        try (CallableStatement cs =
                     conn.prepareCall(sql)) {

            cs.setDate(1, tradeDate);
            cs.setTime(2, candleTime);

            cs.execute();

        } catch (Exception e) {
            e.printStackTrace();
        }

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + " End ✅ sp_wrapper_update_buy_and_sell_fvg_for_slot | "
                + tradeDate + " " + candleTime + " | ");
    }

    public void execute_all_fvgs_sps_of_master_candle_table(Connection conn, Date tradeDate, Time candleTime) throws SQLException{

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + "➡ Start sp_wrapper_execute_all_FVGs_stored_procedure at " + tradeDate + " " + candleTime);

        String sql = "CALL sp_wrapper_execute_all_FVGs_stored_procedure(?, ?)";

        try (CallableStatement cs =
                     conn.prepareCall(sql)) {

            cs.setDate(1, tradeDate);
            cs.setTime(2, candleTime);

            cs.execute();

        } catch (Exception e) {
            e.printStackTrace();
        }

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + " End ✅ sp_wrapper_execute_all_FVGs_stored_procedure | "
                + tradeDate + " " + candleTime + " | ");
    }


    public void update_retesting_status_of_buy_fvg_block(Connection conn, Date tradeDate, Time candleTime) throws SQLException{

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + "➡ Start sp_wrapper_update_retesting_status_of_buy_fvg_block at " + tradeDate + " " + candleTime);

        String sql = "CALL sp_wrapper_update_retesting_status_of_buy_fvg_block(?, ?)";

        try (CallableStatement cs =
                     conn.prepareCall(sql)) {

            cs.setDate(1, tradeDate);
            cs.setTime(2, candleTime);

            cs.execute();

        } catch (Exception e) {
            e.printStackTrace();
        }

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + " End ✅ sp_wrapper_update_retesting_status_of_buy_fvg_block | "
                + tradeDate + " " + candleTime + " | ");
    }

    public void update_retesting_status_of_sell_fvg_block(Connection conn, Date tradeDate, Time candleTime) throws SQLException{

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + "➡ Start sp_wrapper_update_retesting_status_of_sell_fvg_block at " + tradeDate + " " + candleTime);

        String sql = "CALL sp_wrapper_update_retesting_status_of_sell_fvg_block(?, ?)";

        try (CallableStatement cs =
                     conn.prepareCall(sql)) {

            cs.setDate(1, tradeDate);
            cs.setTime(2, candleTime);

            cs.execute();

        } catch (Exception e) {
            e.printStackTrace();
        }

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + " End ✅ sp_wrapper_update_retesting_status_of_sell_fvg_block | "
                + tradeDate + " " + candleTime + " | ");
    }
    // </editor-fold>

    // <editor-fold desc="15 Min candle">
    public void sp_insert_15m_candle_from_5m(Connection conn, Date tradeDate, Time candleTime) throws SQLException{

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + "➡ Start sp_wrapper_sp_insert_15m_candle_from_5m at " + tradeDate + " " + candleTime);

        String sql = "CALL sp_wrapper_sp_insert_15m_candle_from_5m(?, ?)";

        try (CallableStatement cs =
                     conn.prepareCall(sql)) {

            cs.setDate(1, tradeDate);
            cs.setTime(2, candleTime);

            cs.execute();

        } catch (Exception e) {
            e.printStackTrace();
        }

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + " End ✅ sp_wrapper_sp_insert_15m_candle_from_5m | "
                + tradeDate + " " + candleTime + " | ");
    }
    public void sp_15m_execute_all_FVGs_stored_procedure(Connection conn, Date tradeDate, Time candleTime) throws SQLException{

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + "➡ Start sp_wrapper_15m_execute_all_FVGs_stored_procedure at " + tradeDate + " " + candleTime);

        String sql = "CALL sp_wrapper_15m_execute_all_FVGs_stored_procedure(?, ?)";

        try (CallableStatement cs =
                     conn.prepareCall(sql)) {

            cs.setDate(1, tradeDate);
            cs.setTime(2, candleTime);

            cs.execute();

        } catch (Exception e) {
            e.printStackTrace();
        }

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + " End ✅ sp_wrapper_15m_execute_all_FVGs_stored_procedure | "
                + tradeDate + " " + candleTime + " | ");
    }
    public void sp_15m_update_sma_12_for_slot(Connection conn, Date tradeDate, Time candleTime) throws SQLException{

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + "➡ Start sp_wrapper_15m_update_sma_12_for_slot at " + tradeDate + " " + candleTime);

        String sql = "CALL sp_wrapper_15m_update_sma_12_for_slot(?, ?)";

        try (CallableStatement cs =
                     conn.prepareCall(sql)) {

            cs.setDate(1, tradeDate);
            cs.setTime(2, candleTime);

            cs.execute();

        } catch (Exception e) {
            e.printStackTrace();
        }

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + " End ✅ sp_wrapper_15m_update_sma_12_for_slot | "
                + tradeDate + " " + candleTime + " | ");
    }
    public void sp_15m_update_supertrend_hybrid_safe(Connection conn, Date tradeDate, Time candleTime) throws SQLException{

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + "➡ Start sp_wrapper_15m_update_supertrend_hybrid_safe at " + tradeDate + " " + candleTime);

        String sql = "CALL sp_wrapper_15m_update_supertrend_hybrid_safe(?, ?)";

        try (CallableStatement cs =
                     conn.prepareCall(sql)) {

            cs.setDate(1, tradeDate);
            cs.setTime(2, candleTime);

            cs.execute();

        } catch (Exception e) {
            e.printStackTrace();
        }

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + " End ✅ sp_wrapper_15m_update_supertrend_hybrid_safe | "
                + tradeDate + " " + candleTime + " | ");
    }
    public void sp_15m_update_histogram_candle_color_and_crossover_slot(Connection conn, Date tradeDate, Time candleTime) throws SQLException{

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + "➡ Start sp_wrapper_15m_update_histogram_candle_color_and_crossover_slot at " + tradeDate + " " + candleTime);

        String sql = "CALL sp_wrapper_15m_update_histogram_candle_color_and_crossover_slot(?, ?)";

        try (CallableStatement cs =
                     conn.prepareCall(sql)) {

            cs.setDate(1, tradeDate);
            cs.setTime(2, candleTime);

            cs.execute();

        } catch (Exception e) {
            e.printStackTrace();
        }

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + " End ✅ sp_wrapper_15m_update_histogram_candle_color_and_crossover_slot | "
                + tradeDate + " " + candleTime + " | ");
    }
    public void sp_15m_update_sma_12_of_histogram_for_slot(Connection conn, Date tradeDate, Time candleTime) throws SQLException{

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + "➡ Start sp_wrapper_15m_update_sma_12_of_histogram_for_slot at " + tradeDate + " " + candleTime);

        String sql = "CALL sp_wrapper_15m_update_sma_12_of_histogram_for_slot(?, ?)";

        try (CallableStatement cs =
                     conn.prepareCall(sql)) {

            cs.setDate(1, tradeDate);
            cs.setTime(2, candleTime);

            cs.execute();

        } catch (Exception e) {
            e.printStackTrace();
        }

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + " End ✅ sp_wrapper_15m_update_sma_12_of_histogram_for_slot | "
                + tradeDate + " " + candleTime + " | ");
    }
    public void sp_15m_compute_histo_rg_combo_Curr_lowest_n_prev_highest_value(Connection conn, Date tradeDate, Time candleTime) throws SQLException{

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + "➡ Start sp_wrapper_15m_compute_histo_rg_combo_Cur_low_n_prev_high_value at " + tradeDate + " " + candleTime);

        String sql = "CALL sp_wrapper_15m_compute_histo_rg_combo_Cur_low_n_prev_high_value(?, ?)";

        try (CallableStatement cs =
                     conn.prepareCall(sql)) {

            cs.setDate(1, tradeDate);
            cs.setTime(2, candleTime);

            cs.execute();

        } catch (Exception e) {
            e.printStackTrace();
        }

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + " End ✅ sp_wrapper_15m_compute_histo_rg_combo_Cur_low_n_prev_high_value | "
                + tradeDate + " " + candleTime + " | ");
    }
    public void sp_15m_compute_histo_gr_combo_Curr_highest_n_prev_lowest_value(Connection conn, Date tradeDate, Time candleTime) throws SQLException{

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + "➡  sp_wrapper_15m_compute_histo_gr_combo_Cur_high_n_prev_low_value at " + tradeDate + " " + candleTime);

        String sql = "CALL sp_wrapper_15m_compute_histo_gr_combo_Cur_high_n_prev_low_value(?, ?)";

        try (CallableStatement cs =
                     conn.prepareCall(sql)) {

            cs.setDate(1, tradeDate);
            cs.setTime(2, candleTime);

            cs.execute();

        } catch (Exception e) {
            e.printStackTrace();
        }

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + " End ✅ sp_wrapper_15m_compute_histo_gr_combo_Cur_high_n_prev_low_value | "
                + tradeDate + " " + candleTime + " | ");
    }

    // </editor-fold>

    // <editor-fold desc="1 Hour candle">
    public void sp_insert_1h_candle_from_5m(Connection conn, Date tradeDate, Time candleTime) throws SQLException{

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + "➡ Start sp_wrapper_insert_1h_candle_from_5m at " + tradeDate + " " + candleTime);

        String sql = "CALL sp_wrapper_insert_1h_candle_from_5m(?, ?)";

        try (CallableStatement cs =
                     conn.prepareCall(sql)) {

            cs.setDate(1, tradeDate);
            cs.setTime(2, candleTime);

            cs.execute();

        } catch (Exception e) {
            e.printStackTrace();
        }

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + " End ✅ sp_wrapper_insert_1h_candle_from_5m | "
                + tradeDate + " " + candleTime + " | ");
    }
    public void sp_1h_update_sma_12_for_slot(Connection conn, Date tradeDate, Time candleTime) throws SQLException{

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + "➡ Start sp_wrapper_1h_update_sma_12_for_slot at " + tradeDate + " " + candleTime);

        String sql = "CALL sp_wrapper_1h_update_sma_12_for_slot(?, ?)";

        try (CallableStatement cs =
                     conn.prepareCall(sql)) {

            cs.setDate(1, tradeDate);
            cs.setTime(2, candleTime);

            cs.execute();

        } catch (Exception e) {
            e.printStackTrace();
        }

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + " End ✅ sp_wrapper_1h_update_sma_12_for_slot | "
                + tradeDate + " " + candleTime + " | ");
    }
    public void sp_1h_update_histogram_candle_color_and_crossover_slot(Connection conn, Date tradeDate, Time candleTime) throws SQLException{

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + "➡ Start sp_wrapper_1h_update_histogram_candle_color_and_crossover_slot at " + tradeDate + " " + candleTime);

        String sql = "CALL sp_wrapper_1h_update_histogram_candle_color_and_crossover_slot(?, ?)";

        try (CallableStatement cs =
                     conn.prepareCall(sql)) {

            cs.setDate(1, tradeDate);
            cs.setTime(2, candleTime);

            cs.execute();

        } catch (Exception e) {
            e.printStackTrace();
        }

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + " End ✅ sp_wrapper_1h_update_histogram_candle_color_and_crossover_slot | "
                + tradeDate + " " + candleTime + " | ");
    }
    public void sp_1h_update_sma_12_of_histogram_for_slot(Connection conn, Date tradeDate, Time candleTime) throws SQLException{

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + "➡ Start sp_wrapper_1h_update_sma_12_of_histogram_for_slot at " + tradeDate + " " + candleTime);

        String sql = "CALL sp_wrapper_1h_update_sma_12_of_histogram_for_slot(?, ?)";

        try (CallableStatement cs =
                     conn.prepareCall(sql)) {

            cs.setDate(1, tradeDate);
            cs.setTime(2, candleTime);

            cs.execute();

        } catch (Exception e) {
            e.printStackTrace();
        }

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + " End ✅ sp_wrapper_1h_update_sma_12_of_histogram_for_slot | "
                + tradeDate + " " + candleTime + " | ");
    }
    public void sp_1h_compute_histo_rg_combo_Curr_lowest_n_prev_highest_value(Connection conn, Date tradeDate, Time candleTime) throws SQLException{

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + "➡ Start sp_wrapper_1h_compute_histo_rg_combo_Cur_low_n_prev_high_value at " + tradeDate + " " + candleTime);

        String sql = "CALL sp_wrapper_1h_compute_histo_rg_combo_Cur_low_n_prev_high_value(?, ?)";

        try (CallableStatement cs =
                     conn.prepareCall(sql)) {

            cs.setDate(1, tradeDate);
            cs.setTime(2, candleTime);

            cs.execute();

        } catch (Exception e) {
            e.printStackTrace();
        }

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + " End ✅ sp_wrapper_1h_compute_histo_rg_combo_Cur_low_n_prev_high_value | "
                + tradeDate + " " + candleTime + " | ");
    }
    public void sp_1h_compute_histo_gr_combo_Curr_highest_n_prev_lowest_value(Connection conn, Date tradeDate, Time candleTime) throws SQLException{

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + "➡ Start sp_wrapper_1h_compute_histo_gr_combo_Cur_high_n_prev_low_value at " + tradeDate + " " + candleTime);

        String sql = "CALL sp_wrapper_1h_compute_histo_gr_combo_Cur_high_n_prev_low_value(?, ?)";

        try (CallableStatement cs =
                     conn.prepareCall(sql)) {

            cs.setDate(1, tradeDate);
            cs.setTime(2, candleTime);

            cs.execute();

        } catch (Exception e) {
            e.printStackTrace();
        }

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + " End ✅ sp_wrapper_1h_compute_histo_gr_combo_Cur_high_n_prev_low_value | "
                + tradeDate + " " + candleTime + " | ");
    }

    // </editor-fold>

    // <editor-fold desc="Old sps ">
    public void ST_1_Sell_Trade_Condition_1_Filter_Buy_FVG(Connection conn, Date tradeDate, Time candleTime) throws SQLException {

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + "➡ Start sp_wrapper_ST_1_Sell_Trade_Condition_1_Filter_Buy_FVG at " + tradeDate + " " + candleTime);

        String sql = "CALL sp_wrapper_ST_1_Sell_Trade_Condition_1_Filter_Buy_FVG(?, ?)";

        try (CallableStatement cs =
                     conn.prepareCall(sql)) {

            cs.setDate(1, tradeDate);
            cs.setTime(2, candleTime);

            cs.execute();

        } catch (Exception e) {
            e.printStackTrace();
        }
        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + " End ✅ sp_wrapper_ST_1_Sell_Trade_Condition_1_Filter_Buy_FVG | "
                + tradeDate + " " + candleTime + " | ");

    }

    public void ST_1_Sell_Trade_Condition_2_iFVG_Formation(Connection conn, Date tradeDate, Time candleTime) throws SQLException {

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + "➡ Start sp_wrapper_ST_1_Sell_Trade_Condition_2_iFVG_Formation at " + tradeDate + " " + candleTime);

        String sql = "CALL sp_wrapper_ST_1_Sell_Trade_Condition_2_iFVG_Formation(?, ?)";

        try (CallableStatement cs =
                     conn.prepareCall(sql)) {

            cs.setDate(1, tradeDate);
            cs.setTime(2, candleTime);

            cs.execute();

        } catch (Exception e) {
            e.printStackTrace();
        }

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + " End ✅ sp_wrapper_ST_1_Sell_Trade_Condition_2_iFVG_Formation | "
                + tradeDate + " " + candleTime + " | ");
    }

    public void ST_1_Sell_Trade_Condition_Common_Failed_Of_iFVG(Connection conn,Date tradeDate, Time candleTime, String filter_conditions) throws SQLException {

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + "➡ Start sp_wrapper_ST_1_Sell_Trade_Condition_Common_Failed_Of_iFVG at " + tradeDate + " " + candleTime);

        String sql = "CALL sp_wrapper_ST_1_Sell_Trade_Condition_Common_Failed_Of_iFVG(?, ?, ?)";

        try (CallableStatement cs =
                     conn.prepareCall(sql)) {

            cs.setDate(1, tradeDate);
            cs.setTime(2, candleTime);
            cs.setString(3, filter_conditions);

            cs.execute();

        } catch (Exception e) {
            e.printStackTrace();
        }

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + " End ✅ sp_wrapper_ST_1_Sell_Trade_Condition_Common_Failed_Of_iFVG | "
                + tradeDate + " " + candleTime + " | ");

    }

    public void ST_1_Sell_Trade_Condition_3_Price_Closing_Below_SMA(Connection conn, Date tradeDate, Time candleTime) throws SQLException {

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + "➡ Start sp_wrapper_ST_1_Sell_Trade_Condition_3_Price_Closing_Below_SMA at " + tradeDate + " " + candleTime);

        String sql = "CALL sp_wrapper_ST_1_Sell_Trade_Condition_3_Price_Closing_Below_SMA(?, ?)";

        try (CallableStatement cs =
                     conn.prepareCall(sql)) {

            cs.setDate(1, tradeDate);
            cs.setTime(2, candleTime);

            cs.execute();

        } catch (Exception e) {
            e.printStackTrace();
        }

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + " End ✅ sp_wrapper_ST_1_Sell_Trade_Condition_3_Price_Closing_Below_SMA | "
                + tradeDate + " " + candleTime + " | ");

    }

    public void ST_1_Sell_Trade_Condition_4_Retesting_Of_iFVG_Block(Connection conn, Date tradeDate, Time candleTime) throws SQLException {

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + "➡ Start sp_wrapper_ST_1_Sell_Trade_Condition_4_Retesting_Of_iFVG_Block at " + tradeDate + " " + candleTime);

        String sql = "CALL sp_wrapper_ST_1_Sell_Trade_Condition_4_Retesting_Of_iFVG_Block(?, ?)";

        try (CallableStatement cs =
                     conn.prepareCall(sql)) {

            cs.setDate(1, tradeDate);
            cs.setTime(2, candleTime);

            cs.execute();

        } catch (Exception e) {
            e.printStackTrace();
        }

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + " End ✅ sp_wrapper_ST_1_Sell_Trade_Condition_4_Retesting_Of_iFVG_Block | "
                + tradeDate + " " + candleTime + " | ");

    }

    public void ST_1_Cndt_4_A_Validate_setup_after_retest_cndt(Connection conn, Date tradeDate, Time candleTime) throws SQLException {

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + "➡ Start sp_wrapper_ST_1_Cndt_4_A_Validate_setup_after_retest_cndt at " + tradeDate + " " + candleTime);

        String sql = "CALL sp_wrapper_ST_1_Cndt_4_A_Validate_setup_after_retest_cndt(?, ?)";

        try (CallableStatement cs =
                     conn.prepareCall(sql)) {

            cs.setDate(1, tradeDate);
            cs.setTime(2, candleTime);

            cs.execute();

        } catch (Exception e) {
            e.printStackTrace();
        }

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + " End ✅ sp_wrapper_ST_1_Cndt_4_A_Validate_setup_after_retest_cndt | "
                + tradeDate + " " + candleTime + " | ");

    }

    public void ST_1_Sell_Trade_Condition_5_MACD_Histo_Validation(Connection conn, Date tradeDate, Time candleTime) throws SQLException {

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + "➡ Start sp_wrapper_ST_1_Sell_Trade_Condition_5_MACD_Hist_Validation at " + tradeDate + " " + candleTime);

        String sql = "CALL sp_wrapper_ST_1_Sell_Trade_Condition_5_MACD_Hist_Validation(?, ?)";

        try (CallableStatement cs =
                     conn.prepareCall(sql)) {

            cs.setDate(1, tradeDate);
            cs.setTime(2, candleTime);

            cs.execute();

        } catch (Exception e) {
            e.printStackTrace();
        }

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + " End ✅ sp_wrapper_ST_1_Sell_Trade_Condition_5_MACD_Hist_Validation | "
                + tradeDate + " " + candleTime + " | ");

    }

    public void ST_1_Execution_Of_All_Comm_Cndt_For_4_And_5(Connection conn, Date tradeDate, Time candleTime) throws SQLException {

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + "➡ Start sp_wrapper_ST_1_Execution_Of_All_Comm_Cndt_For_4_And_5 at " + tradeDate + " " + candleTime);

        String sql = "CALL sp_wrapper_ST_1_Execution_Of_All_Comm_Cndt_For_4_And_5(?, ?)";

        try (CallableStatement cs =
                     conn.prepareCall(sql)) {

            cs.setDate(1, tradeDate);
            cs.setTime(2, candleTime);

            cs.execute();

        } catch (Exception e) {
            e.printStackTrace();
        }
        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + " End ✅ sp_wrapper_ST_1_Execution_Of_All_Comm_Cndt_For_4_And_5 | "
                + tradeDate + " " + candleTime + " | ");
    }

    //ST_1_Sell_Type_B
    public void ST_1_Sell_Type_A_Cndt_1_Filter_Failed_Sell_iFVG(Connection conn, Date tradeDate, Time candleTime) throws SQLException {

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + "➡ Start sp_wrapper_ST_1_Sell_Type_A_Cndt_1_Filter_Failed_Sell_iFVG at " + tradeDate + " " + candleTime);

        String sql = "CALL sp_wrapper_ST_1_Sell_Type_A_Cndt_1_Filter_Failed_Sell_iFVG(?, ?)";

        try (CallableStatement cs =
                     conn.prepareCall(sql)) {

            cs.setDate(1, tradeDate);
            cs.setTime(2, candleTime);

            cs.execute();

        } catch (Exception e) {
            e.printStackTrace();
        }

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + " End ✅ sp_wrapper_ST_1_Sell_Type_A_Cndt_1_Filter_Failed_Sell_iFVG | "
                + tradeDate + " " + candleTime + " | ");

    }
    public void ST_1_Sell_Type_A_Cndt_2_verify_supporting_FVG(Connection conn, Date tradeDate, Time candleTime) throws SQLException {

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + "➡ Start sp_wrapper_ST_1_Sell_Type_A_Cndt_2_verify_supporting_FVG at " + tradeDate + " " + candleTime);

        String sql = "CALL sp_wrapper_ST_1_Sell_Type_A_Cndt_2_verify_supporting_FVG(?, ?)";

        try (CallableStatement cs =
                     conn.prepareCall(sql)) {

            cs.setDate(1, tradeDate);
            cs.setTime(2, candleTime);

            cs.execute();

        } catch (Exception e) {
            e.printStackTrace();
        }

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + " End ✅ sp_wrapper_ST_1_Sell_Type_A_Cndt_2_verify_supporting_FVG | "
                + tradeDate + " " + candleTime + " | ");

    }
    public void ST_1_Sell_Type_A_Cndt_2_A_verify_Faild_Supprting_FVG(Connection conn, Date tradeDate, Time candleTime) throws SQLException {

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + "➡ Start sp_wrapper_ST_1_Sell_Type_A_Cndt_2_A_verify_Faild_Supprting_FVG at " + tradeDate + " " + candleTime);

        String sql = "CALL sp_wrapper_ST_1_Sell_Type_A_Cndt_2_A_verify_Faild_Supprting_FVG(?, ?)";

        try (CallableStatement cs =
                     conn.prepareCall(sql)) {

            cs.setDate(1, tradeDate);
            cs.setTime(2, candleTime);

            cs.execute();

        } catch (Exception e) {
            e.printStackTrace();
        }

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + " End ✅ sp_wrapper_ST_1_Sell_Type_A_Cndt_2_A_verify_Faild_Supprting_FVG | "
                + tradeDate + " " + candleTime + " | ");

    }

    public void ST_1_Sell_Type_A_Cndt_3_Get_Retested_FVG_After_Setup(Connection conn, Date tradeDate, Time candleTime) throws SQLException {

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + "➡ Start sp_wrapper_ST_1_Sell_Type_A_Cndt_3_Get_Retested_FVG_After_Setup at " + tradeDate + " " + candleTime);

        String sql = "CALL sp_wrapper_ST_1_Sell_Type_A_Cndt_3_Get_Retested_FVG_After_Setup(?, ?)";

        try (CallableStatement cs =
                     conn.prepareCall(sql)) {

            cs.setDate(1, tradeDate);
            cs.setTime(2, candleTime);

            cs.execute();

        } catch (Exception e) {
            e.printStackTrace();
        }

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + " End ✅ sp_wrapper_ST_1_Sell_Type_A_Cndt_3_Get_Retested_FVG_After_Setup | "
                + tradeDate + " " + candleTime + " | ");

    }

    public void ST_1_Sell_Type_A_Cndt_4_Verify_Supporting_FVG_Failed(Connection conn, Date tradeDate, Time candleTime) throws SQLException {

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + "➡ Start sp_wrapper_ST_1_Sell_Type_A_Cndt_4_Verify_Supporting_FVG_Failed at " + tradeDate + " " + candleTime);

        String sql = "CALL sp_wrapper_ST_1_Sell_Type_A_Cndt_4_Verify_Supporting_FVG_Failed(?, ?)";

        try (CallableStatement cs =
                     conn.prepareCall(sql)) {

            cs.setDate(1, tradeDate);
            cs.setTime(2, candleTime);

            cs.execute();

        } catch (Exception e) {
            e.printStackTrace();
        }

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + " End ✅ sp_wrapper_ST_1_Sell_Type_A_Cndt_4_Verify_Supporting_FVG_Failed | "
                + tradeDate + " " + candleTime + " | ");

    }

    public void ST_1_Sell_Type_A_Cndt_5_Chck_Prce_is_belw_S_FVG_agan(Connection conn, Date tradeDate, Time candleTime) throws SQLException {

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + "➡ Start sp_wrapper_ST_1_Sell_Type_A_Cndt_5_Chck_Prce_is_belw_S_FVG_agan at " + tradeDate + " " + candleTime);

        String sql = "CALL sp_wrapper_ST_1_Sell_Type_A_Cndt_5_Chck_Prce_is_belw_S_FVG_agan(?, ?)";

        try (CallableStatement cs =
                     conn.prepareCall(sql)) {

            cs.setDate(1, tradeDate);
            cs.setTime(2, candleTime);

            cs.execute();

        } catch (Exception e) {
            e.printStackTrace();
        }

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + " End ✅ sp_wrapper_ST_1_Sell_Type_A_Cndt_5_Chck_Prce_is_belw_S_FVG_agan | "
                + tradeDate + " " + candleTime + " | ");

    }

    public void ST_1_Sell_Type_A_Cndt_5_A_Chck_Prce_is_Above_S_FVG(Connection conn, Date tradeDate, Time candleTime) throws SQLException {

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + "➡ Start sp_wrapper_ST_1_Sell_Type_A_Cndt_5_A_Chck_Prce_is_Above_S_FVG at " + tradeDate + " " + candleTime);

        String sql = "CALL sp_wrapper_ST_1_Sell_Type_A_Cndt_5_A_Chck_Prce_is_Above_S_FVG(?, ?)";

        try (CallableStatement cs =
                     conn.prepareCall(sql)) {

            cs.setDate(1, tradeDate);
            cs.setTime(2, candleTime);

            cs.execute();

        } catch (Exception e) {
            e.printStackTrace();
        }

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + " End ✅ sp_wrapper_ST_1_Sell_Type_A_Cndt_5_A_Chck_Prce_is_Above_S_FVG | "
                + tradeDate + " " + candleTime + " | ");

    }
    public void ST_1_Sell_Type_A_Cndt_6_Check_Retesting_Below_S_FVG(Connection conn, Date tradeDate, Time candleTime) throws SQLException {

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + "➡ Start sp_wrapper_ST_1_Sell_Type_A_Cndt_6_Check_Retesting_Below_S_FVG at " + tradeDate + " " + candleTime);

        String sql = "CALL sp_wrapper_ST_1_Sell_Type_A_Cndt_6_Check_Retesting_Below_S_FVG(?, ?)";

        try (CallableStatement cs =
                     conn.prepareCall(sql)) {

            cs.setDate(1, tradeDate);
            cs.setTime(2, candleTime);

            cs.execute();

        } catch (Exception e) {
            e.printStackTrace();
        }

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + " End ✅ sp_wrapper_ST_1_Sell_Type_A_Cndt_6_Check_Retesting_Below_S_FVG | "
                + tradeDate + " " + candleTime + " | ");

    }

    public void ST_1_Sell_Type_A_Cndt_7_verify_MACD_Histo_Rollover(Connection conn, Date tradeDate, Time candleTime) throws SQLException {

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + "➡ Start sp_wrapper_ST_1_Sell_Type_A_Cndt_7_verify_MACD_Histo_Rollover at " + tradeDate + " " + candleTime);

        String sql = "CALL sp_wrapper_ST_1_Sell_Type_A_Cndt_7_verify_MACD_Histo_Rollover(?, ?)";

        try (CallableStatement cs =
                     conn.prepareCall(sql)) {

            cs.setDate(1, tradeDate);
            cs.setTime(2, candleTime);

            cs.execute();

        } catch (Exception e) {
            e.printStackTrace();
        }

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + " End ✅ sp_wrapper_ST_1_Sell_Type_A_Cndt_7_verify_MACD_Histo_Rollover | "
                + tradeDate + " " + candleTime + " | ");

    }

    //ST_1_Sell_Type_B
    public void sp_ST_1_Sell_Type_B_Cndt_1_Filter_Retested_highest_Sell_FVG(Connection conn, Date tradeDate, Time candleTime) throws SQLException {

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + "➡ Start sp_wrapper_ST_1_Sell_Type_B_Cndt_1_Filtr_Retstd_Hghst_Sell_FVG at " + tradeDate + " " + candleTime);

        String sql = "CALL sp_wrapper_ST_1_Sell_Type_B_Cndt_1_Filtr_Retstd_Hghst_Sell_FVG(?, ?)";

        try (CallableStatement cs =
                     conn.prepareCall(sql)) {

            cs.setDate(1, tradeDate);
            cs.setTime(2, candleTime);

            cs.execute();

        } catch (Exception e) {
            e.printStackTrace();
        }

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + " End ✅ sp_wrapper_ST_1_Sell_Type_B_Cndt_1_Filtr_Retstd_Hghst_Sell_FVG | "
                + tradeDate + " " + candleTime + " | ");

    }

    public void sp_ST_1_Sell_Type_B_Cndt_2_Verify_Unbroken_Buy_FVG_Exist(Connection conn, Date tradeDate, Time candleTime) throws SQLException {

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + "➡ Start sp_wrapper_ST_1_Sell_Type_B_Cndt_2_Check_Unbroken_Buy_FVG_Exist at " + tradeDate + " " + candleTime);

        String sql = "CALL sp_wrapper_ST_1_Sell_Type_B_Cndt_2_Check_Unbroken_Buy_FVG_Exist(?, ?)";

        try (CallableStatement cs =
                     conn.prepareCall(sql)) {

            cs.setDate(1, tradeDate);
            cs.setTime(2, candleTime);

            cs.execute();

        } catch (Exception e) {
            e.printStackTrace();
        }

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + " End ✅ sp_wrapper_ST_1_Sell_Type_B_Cndt_2_Check_Unbroken_Buy_FVG_Exist | "
                + tradeDate + " " + candleTime + " | ");

    }

    public void sp_ST_1_Sell_Type_B_Cndt_3_Entry_Once_Price_Closed_Below_Setup(Connection conn, Date tradeDate, Time candleTime) throws SQLException {

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + "➡ Start sp_wrapper_ST_1_Sell_Type_B_Cndt_3_Enty_Whn_Prce_is_Belw_Setup at " + tradeDate + " " + candleTime);

        String sql = "CALL sp_wrapper_ST_1_Sell_Type_B_Cndt_3_Enty_Whn_Prce_is_Belw_Setup(?, ?)";

        try (CallableStatement cs =
                     conn.prepareCall(sql)) {

            cs.setDate(1, tradeDate);
            cs.setTime(2, candleTime);

            cs.execute();

        } catch (Exception e) {
            e.printStackTrace();
        }

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + " End ✅ sp_wrapper_ST_1_Sell_Type_B_Cndt_3_Enty_Whn_Prce_is_Belw_Setup | "
                + tradeDate + " " + candleTime + " | ");

    }

    public void sp_ST_1_Sell_Type_B_Cndt_2A_Failing_Of_Setup_Before_Trigger(Connection conn, Date tradeDate, Time candleTime) throws SQLException {

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + "➡ Start sp_wrapper_ST_1_Sell_Type_B_Cndt_2A_Setup_Failed_Before_Trgger at " + tradeDate + " " + candleTime);

        String sql = "CALL sp_wrapper_ST_1_Sell_Type_B_Cndt_2A_Setup_Failed_Before_Trgger(?, ?)";

        try (CallableStatement cs =
                     conn.prepareCall(sql)) {

            cs.setDate(1, tradeDate);
            cs.setTime(2, candleTime);

            cs.execute();

        } catch (Exception e) {
            e.printStackTrace();
        }

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + " End ✅ sp_wrapper_ST_1_Sell_Type_B_Cndt_2A_Setup_Failed_Before_Trgger | "
                + tradeDate + " " + candleTime + " | ");

    }

    public void sp_ST_1_Sell_Type_B_Cndt_3A_Failing_Of_Setup_After_Trigger(Connection conn, Date tradeDate, Time candleTime) throws SQLException {

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + "➡ Start sp_wrapper_ST_1_Sell_Type_B_Cndt_3A_Setup_Failed_After_Trgger at " + tradeDate + " " + candleTime);

        String sql = "CALL sp_wrapper_ST_1_Sell_Type_B_Cndt_3A_Setup_Failed_After_Trgger(?, ?)";

        try (CallableStatement cs =
                     conn.prepareCall(sql)) {

            cs.setDate(1, tradeDate);
            cs.setTime(2, candleTime);

            cs.execute();

        } catch (Exception e) {
            e.printStackTrace();
        }

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + " End ✅ sp_wrapper_ST_1_Sell_Type_B_Cndt_3A_Setup_Failed_After_Trgger | "
                + tradeDate + " " + candleTime + " | ");

    }

    public void sp_ST_1_Sell_Type_B_Cndt_2_B_Update_Confirmed_Setup_Low_Price(Connection conn, Date tradeDate, Time candleTime) throws SQLException {

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + "➡ Start sp_wrapper_ST_1_Sell_Type_B_Cndt_2_B_Update_Setup_Low_Price at " + tradeDate + " " + candleTime);

        String sql = "CALL sp_wrapper_ST_1_Sell_Type_B_Cndt_2_B_Update_Setup_Low_Price(?, ?)";

        try (CallableStatement cs =
                     conn.prepareCall(sql)) {

            cs.setDate(1, tradeDate);
            cs.setTime(2, candleTime);

            cs.execute();

        } catch (Exception e) {
            e.printStackTrace();
        }

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + " End ✅ sp_wrapper_ST_1_Sell_Type_B_Cndt_2_B_Update_Setup_Low_Price | "
                + tradeDate + " " + candleTime + " | ");

    }

    public void sp_ST_1_Sell_Type_B_Cndt_4_MACD_Histo_Rollover(Connection conn, Date tradeDate, Time candleTime) throws SQLException {

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + "➡ Start sp_wrapper_ST_1_Sell_Type_B_Cndt_4_MACD_Histo_Rollover at " + tradeDate + " " + candleTime);

        String sql = "CALL sp_wrapper_ST_1_Sell_Type_B_Cndt_4_MACD_Histo_Rollover(?, ?)";

        try (CallableStatement cs =
                     conn.prepareCall(sql)) {

            cs.setDate(1, tradeDate);
            cs.setTime(2, candleTime);

            cs.execute();

        } catch (Exception e) {
            e.printStackTrace();
        }

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + " End ✅ sp_wrapper_ST_1_Sell_Type_B_Cndt_4_MACD_Histo_Rollover | "
                + tradeDate + " " + candleTime + " | ");

    }

    public void sp_ST_1_Sell_Type_B_Cndt_4A_Failing_Of_Setup_After_Rollover(Connection conn, Date tradeDate, Time candleTime) throws SQLException {

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + "➡ Start sp_wrapper_ST_1_Sell_Type_B_Cndt_4A_Setup_Faild_Aftr_Rollover at " + tradeDate + " " + candleTime);

        String sql = "CALL sp_wrapper_ST_1_Sell_Type_B_Cndt_4A_Setup_Faild_Aftr_Rollover(?, ?)";

        try (CallableStatement cs =
                     conn.prepareCall(sql)) {

            cs.setDate(1, tradeDate);
            cs.setTime(2, candleTime);

            cs.execute();

        } catch (Exception e) {
            e.printStackTrace();
        }

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + " End ✅ sp_wrapper_ST_1_Sell_Type_B_Cndt_4A_Setup_Faild_Aftr_Rollover | "
                + tradeDate + " " + candleTime + " | ");

    }

    //ST_2_A
    public void sp_ST_2_A_Sell_Cndt_1_Find_Highest_High(Connection conn, Date tradeDate, Time candleTime) throws SQLException {

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + "➡ Start sp_wrapper_ST_2_A_Sell_Cndt_1_Find_Highest_High at " + tradeDate + " " + candleTime);

        String sql = "CALL sp_wrapper_ST_2_A_Sell_Cndt_1_Find_Highest_High(?, ?)";

        try (CallableStatement cs =
                     conn.prepareCall(sql)) {

            cs.setDate(1, tradeDate);
            cs.setTime(2, candleTime);

            cs.execute();

        } catch (Exception e) {
            e.printStackTrace();
        }

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + " End ✅ sp_wrapper_ST_2_A_Sell_Cndt_1_Find_Highest_High | "
                + tradeDate + " " + candleTime + " | ");

    }

    public void sp_ST_2_A_Sell_Common_Failed_Of_Higher_High(Connection conn,Date tradeDate, Time candleTime, String filter_conditions) throws SQLException {

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + "➡ Start sp_wrapper_ST_2_A_Sell_Common_Failed_Of_Higher_High at " + tradeDate + " " + candleTime);

        String sql = "CALL sp_wrapper_ST_2_A_Sell_Common_Failed_Of_Higher_High(?, ?, ?)";

        try (CallableStatement cs =
                     conn.prepareCall(sql)) {

            cs.setDate(1, tradeDate);
            cs.setTime(2, candleTime);
            cs.setString(3, filter_conditions);

            cs.execute();

        } catch (Exception e) {
            e.printStackTrace();
        }

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + " End ✅ sp_wrapper_ST_2_A_Sell_Common_Failed_Of_Higher_High | "
                + tradeDate + " " + candleTime + " | ");

    }

    public void sp_ST_2_A_Sell_Cndt_3A_Failing_Of_Retested_FVG(Connection conn,Date tradeDate, Time candleTime, String filter_conditions) throws SQLException {

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + "➡ Start sp_wrapper_ST_2_A_Sell_Cndt_3A_Failing_Of_Retested_FVG at " + tradeDate + " " + candleTime);

        String sql = "CALL sp_wrapper_ST_2_A_Sell_Cndt_3A_Failing_Of_Retested_FVG(?, ?, ?)";

        try (CallableStatement cs =
                     conn.prepareCall(sql)) {

            cs.setDate(1, tradeDate);
            cs.setTime(2, candleTime);
            cs.setString(3, filter_conditions);

            cs.execute();

        } catch (Exception e) {
            e.printStackTrace();
        }

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + " End ✅ sp_wrapper_ST_2_A_Sell_Cndt_3A_Failing_Of_Retested_FVG | "
                + tradeDate + " " + candleTime + " | ");

    }

    public void sp_ST_2_A_Sell_Cndt_2_Find_Lowest_High(Connection conn, Date tradeDate, Time candleTime) throws SQLException {

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + "➡ Start sp_wrapper_ST_2_A_Sell_Cndt_2_Find_Lowest_High at " + tradeDate + " " + candleTime);

        String sql = "CALL sp_wrapper_ST_2_A_Sell_Cndt_2_Find_Lowest_High(?, ?)";

        try (CallableStatement cs =
                     conn.prepareCall(sql)) {

            cs.setDate(1, tradeDate);
            cs.setTime(2, candleTime);

            cs.execute();

        } catch (Exception e) {
            e.printStackTrace();
        }

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + " End ✅ sp_wrapper_ST_2_A_Sell_Cndt_2_Find_Lowest_High | "
                + tradeDate + " " + candleTime + " | ");

    }

    public void sp_ST_2_A_Sell_Cndt_3_Get_Retested_FVG_After_LH(Connection conn, Date tradeDate, Time candleTime) throws SQLException {

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + "➡ Start sp_wrapper_ST_2_A_Sell_Cndt_3_Get_Retested_FVG_After_LH at " + tradeDate + " " + candleTime);

        String sql = "CALL sp_wrapper_ST_2_A_Sell_Cndt_3_Get_Retested_FVG_After_LH(?, ?)";

        try (CallableStatement cs =
                     conn.prepareCall(sql)) {

            cs.setDate(1, tradeDate);
            cs.setTime(2, candleTime);

            cs.execute();

        } catch (Exception e) {
            e.printStackTrace();
        }

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + " End ✅ sp_wrapper_ST_2_A_Sell_Cndt_3_Get_Retested_FVG_After_LH | "
                + tradeDate + " " + candleTime + " | ");

    }

    public void sp_ST_2_A_Sell_Cndt_2_And_3_Price_Closed_Below_Setup(Connection conn, Date tradeDate, Time candleTime) throws SQLException {

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + "➡ Start sp_wrapper_ST_2_A_Sell_Cndt_2_And_3_Price_Closed_Below_Setup at " + tradeDate + " " + candleTime);

        String sql = "CALL sp_wrapper_ST_2_A_Sell_Cndt_2_And_3_Price_Closed_Below_Setup(?, ?)";

        try (CallableStatement cs =
                     conn.prepareCall(sql)) {

            cs.setDate(1, tradeDate);
            cs.setTime(2, candleTime);

            cs.execute();

        } catch (Exception e) {
            e.printStackTrace();
        }

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + " End ✅ sp_wrapper_ST_2_A_Sell_Cndt_2_And_3_Price_Closed_Below_Setup | "
                + tradeDate + " " + candleTime + " | ");

    }

    public void sp_ST_2_A_Sell_Cndt_4_MACD_Histo_Rollover(Connection conn, Date tradeDate, Time candleTime) throws SQLException {

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + "➡ Start sp_wrapper_ST_2_A_Sell_Cndt_4_MACD_Histo_Rollover at " + tradeDate + " " + candleTime);

        String sql = "CALL sp_wrapper_ST_2_A_Sell_Cndt_4_MACD_Histo_Rollover(?, ?)";

        try (CallableStatement cs =
                     conn.prepareCall(sql)) {

            cs.setDate(1, tradeDate);
            cs.setTime(2, candleTime);

            cs.execute();

        } catch (Exception e) {
            e.printStackTrace();
        }

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + " End ✅ sp_wrapper_ST_2_A_Sell_Cndt_4_MACD_Histo_Rollover | "
                + tradeDate + " " + candleTime + " | ");

    }
    // </editor-fold>

    // <editor-fold desc="Latest Live SPs in framework ">
    // <editor-fold desc="ST_7_ 5 min "> //ST_7_ 5 min
    public void sp_ST_7_A_Sell_Cndt_1_Find_Lowest_Low(Connection conn, Date tradeDate, Time candleTime) throws SQLException {

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + "➡ Start sp_wrapper_ST_7_A_Sell_Cndt_1_Find_Lowest_Low at " + tradeDate + " " + candleTime);

        String sql = "CALL sp_wrapper_ST_7_A_Sell_Cndt_1_Find_Lowest_Low(?, ?)";

        try (CallableStatement cs =
                     conn.prepareCall(sql)) {

            cs.setDate(1, tradeDate);
            cs.setTime(2, candleTime);

            cs.execute();

        } catch (Exception e) {
            e.printStackTrace();
        }

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + " End ✅ sp_wrapper_ST_7_A_Sell_Cndt_1_Find_Lowest_Low | "
                + tradeDate + " " + candleTime + " | ");

    }

    public void sp_ST_7_A_Sell_Cndt_2_Price_Closed_Above_LH(Connection conn, Date tradeDate, Time candleTime) throws SQLException {

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + "➡ Start sp_wrapper_ST_7_A_Sell_Cndt_2_Price_Closed_Above_LH at " + tradeDate + " " + candleTime);

        String sql = "CALL sp_wrapper_ST_7_A_Sell_Cndt_2_Price_Closed_Above_LH(?, ?)";

        try (CallableStatement cs =
                     conn.prepareCall(sql)) {

            cs.setDate(1, tradeDate);
            cs.setTime(2, candleTime);

            cs.execute();

        } catch (Exception e) {
            e.printStackTrace();
        }

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + " End ✅ sp_wrapper_ST_7_A_Sell_Cndt_2_Price_Closed_Above_LH | "
                + tradeDate + " " + candleTime + " | ");

    }

    public void sp_ST_7_A_Sell_Cndt_3_Higher_High_Formed(Connection conn, Date tradeDate, Time candleTime) throws SQLException {

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + "➡ Start sp_wrapper_ST_7_A_Sell_Cndt_3_Higher_High_Formed at " + tradeDate + " " + candleTime);

        String sql = "CALL sp_wrapper_ST_7_A_Sell_Cndt_3_Higher_High_Formed(?, ?)";

        try (CallableStatement cs =
                     conn.prepareCall(sql)) {

            cs.setDate(1, tradeDate);
            cs.setTime(2, candleTime);

            cs.execute();

        } catch (Exception e) {
            e.printStackTrace();
        }

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + " End ✅ sp_wrapper_ST_7_A_Sell_Cndt_3_Higher_High_Formed | "
                + tradeDate + " " + candleTime + " | ");

    }
    public void sp_ST_7_A_Sell_Cndt_4_Price_Closed_Below_LL(Connection conn, Date tradeDate, Time candleTime) throws SQLException {

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + "➡ Start sp_wrapper_ST_7_A_Sell_Cndt_4_Price_Closed_Below_LL at " + tradeDate + " " + candleTime);

        String sql = "CALL sp_wrapper_ST_7_A_Sell_Cndt_4_Price_Closed_Below_LL(?, ?)";

        try (CallableStatement cs =
                     conn.prepareCall(sql)) {

            cs.setDate(1, tradeDate);
            cs.setTime(2, candleTime);

            cs.execute();

        } catch (Exception e) {
            e.printStackTrace();
        }

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + " End ✅ sp_wrapper_ST_7_A_Sell_Cndt_4_Price_Closed_Below_LL | "
                + tradeDate + " " + candleTime + " | ");

    }
    public void sp_ST_7_A_Sell_Cndt_5_Get_Retested_FVG_After_Setup_Breakout(Connection conn, Date tradeDate, Time candleTime) throws SQLException {

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + "➡ Start sp_wrapper_ST_7_A_Sell_Cndt_5_Get_Retstd_FVG_Aftr_Setup_Brakout at " + tradeDate + " " + candleTime);

        String sql = "CALL sp_wrapper_ST_7_A_Sell_Cndt_5_Get_Retstd_FVG_Aftr_Setup_Brakout(?, ?)";

        try (CallableStatement cs =
                     conn.prepareCall(sql)) {

            cs.setDate(1, tradeDate);
            cs.setTime(2, candleTime);

            cs.execute();

        } catch (Exception e) {
            e.printStackTrace();
        }

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + " End ✅ sp_wrapper_ST_7_A_Sell_Cndt_5_Get_Retstd_FVG_Aftr_Setup_Brakout | "
                + tradeDate + " " + candleTime + " | ");

    }
    public void sp_ST_7_A_Sell_Cndt_5B_Calculate_15_Min_low_Zone_details(Connection conn, Date tradeDate, Time candleTime) throws SQLException {

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + "➡ Start sp_wrapper_ST_7_A_Sell_Cndt_5B_Calculate_15Min_low_Zone_details at " + tradeDate + " " + candleTime);

        String sql = "CALL sp_wrapper_ST_7_A_Sell_Cndt_5B_Calculate_15Min_low_Zone_details(?, ?)";

        try (CallableStatement cs =
                     conn.prepareCall(sql)) {

            cs.setDate(1, tradeDate);
            cs.setTime(2, candleTime);

            cs.execute();

        } catch (Exception e) {
            e.printStackTrace();
        }

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + " End ✅ sp_wrapper_ST_7_A_Sell_Cndt_5B_Calculate_15Min_low_Zone_details | "
                + tradeDate + " " + candleTime + " | ");

    }
    public void sp_ST_7_A_Sell_Cndt_6_MACD_Histo_Rollover(Connection conn, Date tradeDate, Time candleTime) throws SQLException {

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + "➡ Start sp_wrapper_ST_7_A_Sell_Cndt_6_MACD_Histo_Rollover at " + tradeDate + " " + candleTime);

        String sql = "CALL sp_wrapper_ST_7_A_Sell_Cndt_6_MACD_Histo_Rollover(?, ?)";

        try (CallableStatement cs =
                     conn.prepareCall(sql)) {

            cs.setDate(1, tradeDate);
            cs.setTime(2, candleTime);

            cs.execute();

        } catch (Exception e) {
            e.printStackTrace();
        }

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + " End ✅ sp_wrapper_ST_7_A_Sell_Cndt_6_MACD_Histo_Rollover | "
                + tradeDate + " " + candleTime + " | ");

    }

    public void sp_ST_7_A_Sell_Cndt_6_B_Rank_The_Retested_FVG(Connection conn, Date tradeDate, Time candleTime) throws SQLException {

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + "➡ Start sp_wrapper_ST_7_A_Sell_Cndt_6_B_Rank_The_Retested_FVG at " + tradeDate + " " + candleTime);

        String sql = "CALL sp_wrapper_ST_7_A_Sell_Cndt_6_B_Rank_The_Retested_FVG(?, ?)";

        try (CallableStatement cs =
                     conn.prepareCall(sql)) {

            cs.setDate(1, tradeDate);
            cs.setTime(2, candleTime);

            cs.execute();

        } catch (Exception e) {
            e.printStackTrace();
        }

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + " End ✅ sp_wrapper_ST_7_A_Sell_Cndt_6_B_Rank_The_Retested_FVG | "
                + tradeDate + " " + candleTime + " | ");

    }

    public void sp_ST_7_A_Sell_Cndt_1A_2A_Failing_Of_LL_Structure(Connection conn,Date tradeDate, Time candleTime, String filter_conditions) throws SQLException {

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + "➡ Start sp_wrapper_ST_7_A_Sell_Cndt_1A_2A_Failing_Of_LL_Structure at " + tradeDate + " " + candleTime);

        String sql = "CALL sp_wrapper_ST_7_A_Sell_Cndt_1A_2A_Failing_Of_LL_Structure(?, ?, ?)";

        try (CallableStatement cs =
                     conn.prepareCall(sql)) {

            cs.setDate(1, tradeDate);
            cs.setTime(2, candleTime);
            cs.setString(3, filter_conditions);

            cs.execute();

        } catch (Exception e) {
            e.printStackTrace();
        }

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + " End ✅ sp_wrapper_ST_7_A_Sell_Cndt_1A_2A_Failing_Of_LL_Structure | "
                + tradeDate + " " + candleTime + " | ");

    }

    public void sp_ST_7_A_Sell_Cndt_3A_4A_Failing_Of_HH_Structure(Connection conn,Date tradeDate, Time candleTime, String filter_conditions) throws SQLException {

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + "➡ Start sp_wrapper_ST_7_A_Sell_Cndt_3A_4A_Failing_Of_HH_Structure at " + tradeDate + " " + candleTime);

        String sql = "CALL sp_wrapper_ST_7_A_Sell_Cndt_3A_4A_Failing_Of_HH_Structure(?, ?, ?)";

        try (CallableStatement cs =
                     conn.prepareCall(sql)) {

            cs.setDate(1, tradeDate);
            cs.setTime(2, candleTime);
            cs.setString(3, filter_conditions);

            cs.execute();

        } catch (Exception e) {
            e.printStackTrace();
        }

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + " End ✅ sp_wrapper_ST_7_A_Sell_Cndt_3A_4A_Failing_Of_HH_Structure | "
                + tradeDate + " " + candleTime + " | ");

    }

    public void sp_ST_7_A_Sell_Cndt_5A_6A_Failing_Of_Retested_FVG(Connection conn,Date tradeDate, Time candleTime, String filter_conditions) throws SQLException {

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + "➡ Start sp_wrapper_ST_7_A_Sell_Cndt_5A_6A_Failing_Of_Retested_FVG at " + tradeDate + " " + candleTime);

        String sql = "CALL sp_wrapper_ST_7_A_Sell_Cndt_5A_6A_Failing_Of_Retested_FVG(?, ?, ?)";

        try (CallableStatement cs =
                     conn.prepareCall(sql)) {

            cs.setDate(1, tradeDate);
            cs.setTime(2, candleTime);
            cs.setString(3, filter_conditions);

            cs.execute();

        } catch (Exception e) {
            e.printStackTrace();
        }

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + " End ✅ sp_wrapper_ST_7_A_Sell_Cndt_5A_6A_Failing_Of_Retested_FVG | "
                + tradeDate + " " + candleTime + " | ");

    }

    public void sp_ST_7_A_Sell_Cndt_6_15_Min_MACD_Histo_Rollover(Connection conn, Date tradeDate, Time candleTime) throws SQLException {

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + "➡ Start sp_wrapper_ST_7_A_Sell_Cndt_6_15_Min_MACD_Histo_Rollover at " + tradeDate + " " + candleTime);

        String sql = "CALL sp_wrapper_ST_7_A_Sell_Cndt_6_15_Min_MACD_Histo_Rollover(?, ?)";

        try (CallableStatement cs =
                     conn.prepareCall(sql)) {

            cs.setDate(1, tradeDate);
            cs.setTime(2, candleTime);

            cs.execute();

        } catch (Exception e) {
            e.printStackTrace();
        }

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + " End ✅ sp_wrapper_ST_7_A_Sell_Cndt_6_15_Min_MACD_Histo_Rollover | "
                + tradeDate + " " + candleTime + " | ");

    }
    public void sp_ST_7_A_Sell_Cndt_7_Confirm_5_Min_Histogram_is_RED_For_Entry(Connection conn, Date tradeDate, Time candleTime) throws SQLException {

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + "➡ Start sp_wrapper_ST_7_A_Sell_Cndt_7_Check_5Min_Histo_is_RED_For_Entry at " + tradeDate + " " + candleTime);

        String sql = "CALL sp_wrapper_ST_7_A_Sell_Cndt_7_Check_5Min_Histo_is_RED_For_Entry(?, ?)";

        try (CallableStatement cs =
                     conn.prepareCall(sql)) {

            cs.setDate(1, tradeDate);
            cs.setTime(2, candleTime);

            cs.execute();

        } catch (Exception e) {
            e.printStackTrace();
        }

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + " End ✅ sp_wrapper_ST_7_A_Sell_Cndt_7_Check_5Min_Histo_is_RED_For_Entry | "
                + tradeDate + " " + candleTime + " | ");

    }
    // </editor-fold>

    // <editor-fold desc="ST_7_ 15 min "> //ST_7_ 15 min
    public void sp_ST_7_B_Sell_15Min_Cndt_1_Find_Lowest_Low(Connection conn, Date tradeDate, Time candleTime) throws SQLException {

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + "➡ Start sp_wrapper_ST_7_B_Sell_15Min_Cndt_1_Find_Lowest_Low at " + tradeDate + " " + candleTime);

        String sql = "CALL sp_wrapper_ST_7_B_Sell_15Min_Cndt_1_Find_Lowest_Low(?, ?)";

        try (CallableStatement cs =
                     conn.prepareCall(sql)) {

            cs.setDate(1, tradeDate);
            cs.setTime(2, candleTime);

            cs.execute();

        } catch (Exception e) {
            e.printStackTrace();
        }

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + " End ✅ sp_wrapper_ST_7_B_Sell_15Min_Cndt_1_Find_Lowest_Low | "
                + tradeDate + " " + candleTime + " | ");

    }

    public void sp_ST_7_B_Sell_15Min_Cndt_2_Price_Closed_Above_LH(Connection conn, Date tradeDate, Time candleTime) throws SQLException {

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + "➡ Start sp_wrapper_ST_7_B_Sell_15Min_Cndt_2_Price_Closed_Above_LH at " + tradeDate + " " + candleTime);

        String sql = "CALL sp_wrapper_ST_7_B_Sell_15Min_Cndt_2_Price_Closed_Above_LH(?, ?)";

        try (CallableStatement cs =
                     conn.prepareCall(sql)) {

            cs.setDate(1, tradeDate);
            cs.setTime(2, candleTime);

            cs.execute();

        } catch (Exception e) {
            e.printStackTrace();
        }

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + " End ✅ sp_wrapper_ST_7_B_Sell_15Min_Cndt_2_Price_Closed_Above_LH | "
                + tradeDate + " " + candleTime + " | ");

    }

    public void sp_ST_7_B_Sell_15Min_Cndt_3_Higher_High_Formed(Connection conn, Date tradeDate, Time candleTime) throws SQLException {

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + "➡ Start sp_wrapper_ST_7_B_Sell_15Min_Cndt_3_Higher_High_Formed at " + tradeDate + " " + candleTime);

        String sql = "CALL sp_wrapper_ST_7_B_Sell_15Min_Cndt_3_Higher_High_Formed(?, ?)";

        try (CallableStatement cs =
                     conn.prepareCall(sql)) {

            cs.setDate(1, tradeDate);
            cs.setTime(2, candleTime);

            cs.execute();

        } catch (Exception e) {
            e.printStackTrace();
        }

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + " End ✅ sp_wrapper_ST_7_B_Sell_15Min_Cndt_3_Higher_High_Formed | "
                + tradeDate + " " + candleTime + " | ");

    }

    public void sp_ST_7_B_Sell_15Min_Cndt_1A_2A_Failing_Of_LL_Structure(Connection conn,Date tradeDate, Time candleTime, String filter_conditions) throws SQLException {

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + "➡ Start sp_wrapper_ST_7_B_Sell_15Min_Cndt_1A_2A_Failing_Of_LL_Structure at " + tradeDate + " " + candleTime);

        String sql = "CALL sp_wrapper_ST_7_B_Sell_15Min_Cndt_1A_2A_Failing_Of_LL_Structure(?, ?, ?)";

        try (CallableStatement cs =
                     conn.prepareCall(sql)) {

            cs.setDate(1, tradeDate);
            cs.setTime(2, candleTime);
            cs.setString(3, filter_conditions);

            cs.execute();

        } catch (Exception e) {
            e.printStackTrace();
        }

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + " End ✅ sp_wrapper_ST_7_B_Sell_15Min_Cndt_1A_2A_Failing_Of_LL_Structure | "
                + tradeDate + " " + candleTime + " | ");

    }

    public void sp_ST_7_B_Sell_15Min_Cndt_3A_4A_Failing_Of_HH_Structure(Connection conn,Date tradeDate, Time candleTime, String filter_conditions) throws SQLException {

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + "➡ Start sp_wrapper_ST_7_B_Sell_15Min_Cndt_3A_4A_Failing_Of_HH_Structure at " + tradeDate + " " + candleTime);

        String sql = "CALL sp_wrapper_ST_7_B_Sell_15Min_Cndt_3A_4A_Failing_Of_HH_Structure(?, ?, ?)";

        try (CallableStatement cs =
                     conn.prepareCall(sql)) {

            cs.setDate(1, tradeDate);
            cs.setTime(2, candleTime);
            cs.setString(3, filter_conditions);

            cs.execute();

        } catch (Exception e) {
            e.printStackTrace();
        }

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + " End ✅ sp_wrapper_ST_7_B_Sell_15Min_Cndt_3A_4A_Failing_Of_HH_Structure | "
                + tradeDate + " " + candleTime + " | ");

    }
    public void sp_ST_7_B_Sell_15Min_Cndt_6A_Failing_Of_MACD_Rollover(Connection conn,Date tradeDate, Time candleTime, String filter_conditions) throws SQLException {

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + "➡ Start sp_wrapper_ST_7_B_Sell_15Min_Cndt_6A_Failing_Of_MACD_Rollover at " + tradeDate + " " + candleTime);

        String sql = "CALL sp_wrapper_ST_7_B_Sell_15Min_Cndt_6A_Failing_Of_MACD_Rollover(?, ?, ?)";

        try (CallableStatement cs =
                     conn.prepareCall(sql)) {

            cs.setDate(1, tradeDate);
            cs.setTime(2, candleTime);
            cs.setString(3, filter_conditions);

            cs.execute();

        } catch (Exception e) {
            e.printStackTrace();
        }

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + " End ✅ sp_wrapper_ST_7_B_Sell_15Min_Cndt_6A_Failing_Of_MACD_Rollover | "
                + tradeDate + " " + candleTime + " | ");

    }
    public void sp_ST_7_B_Sell_15Min_Cndt_4_Price_Closed_Below_LL(Connection conn, Date tradeDate, Time candleTime) throws SQLException {

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + "➡ Start sp_wrapper_ST_7_B_Sell_15Min_Cndt_4_Price_Closed_Below_LL at " + tradeDate + " " + candleTime);

        String sql = "CALL sp_wrapper_ST_7_B_Sell_15Min_Cndt_4_Price_Closed_Below_LL(?, ?)";

        try (CallableStatement cs =
                     conn.prepareCall(sql)) {

            cs.setDate(1, tradeDate);
            cs.setTime(2, candleTime);

            cs.execute();

        } catch (Exception e) {
            e.printStackTrace();
        }

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + " End ✅ sp_wrapper_ST_7_B_Sell_15Min_Cndt_4_Price_Closed_Below_LL | "
                + tradeDate + " " + candleTime + " | ");

    }
    public void sp_ST_7_B_Sell_15Min_Cndt_4_B_Verify_Green_Histogram(Connection conn, Date tradeDate, Time candleTime) throws SQLException {

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + "➡ Start sp_wrapper_ST_7_B_Sell_15Min_Cndt_4_B_Verify_Green_Histogram at " + tradeDate + " " + candleTime);

        String sql = "CALL sp_wrapper_ST_7_B_Sell_15Min_Cndt_4_B_Verify_Green_Histogram(?, ?)";

        try (CallableStatement cs =
                     conn.prepareCall(sql)) {

            cs.setDate(1, tradeDate);
            cs.setTime(2, candleTime);

            cs.execute();

        } catch (Exception e) {
            e.printStackTrace();
        }

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + " End ✅ sp_wrapper_ST_7_B_Sell_15Min_Cndt_4_B_Verify_Green_Histogram | "
                + tradeDate + " " + candleTime + " | ");

    }
    public void sp_ST_7_B_Sell_15Min_Cndt_4_C_Update_HH_after_Setup_Breakout(Connection conn, Date tradeDate, Time candleTime) throws SQLException {

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + "➡ Start sp_wrapper_ST_7_B_Sell_15Min_Cndt_4_C_Set_HH_aftr_Setup_Brakout at " + tradeDate + " " + candleTime);

        String sql = "CALL sp_wrapper_ST_7_B_Sell_15Min_Cndt_4_C_Set_HH_aftr_Setup_Brakout(?, ?)";

        try (CallableStatement cs =
                     conn.prepareCall(sql)) {

            cs.setDate(1, tradeDate);
            cs.setTime(2, candleTime);

            cs.execute();

        } catch (Exception e) {
            e.printStackTrace();
        }

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + " End ✅ sp_wrapper_ST_7_B_Sell_15Min_Cndt_4_C_Set_HH_aftr_Setup_Brakout | "
                + tradeDate + " " + candleTime + " | ");

    }
    public void sp_ST_7_B_Sell_15Min_Cndt_5_MACD_Rollover(Connection conn, Date tradeDate, Time candleTime) throws SQLException {

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + "➡ Start sp_wrapper_ST_7_B_Sell_15Min_Cndt_5_MACD_Rollover at " + tradeDate + " " + candleTime);

        String sql = "CALL sp_wrapper_ST_7_B_Sell_15Min_Cndt_5_MACD_Rollover(?, ?)";

        try (CallableStatement cs =
                     conn.prepareCall(sql)) {

            cs.setDate(1, tradeDate);
            cs.setTime(2, candleTime);

            cs.execute();

        } catch (Exception e) {
            e.printStackTrace();
        }

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + " End ✅ sp_wrapper_ST_7_B_Sell_15Min_Cndt_5_MACD_Rollover | "
                + tradeDate + " " + candleTime + " | ");

    }
    public void sp_ST_7_B_Sell_15Min_Cndt_6_Entry_Price_Closed_Below_LL(Connection conn, Date tradeDate, Time candleTime) throws SQLException {

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + "➡ Start sp_wrapper_ST_7_B_Sell_15Min_Cndt_6_Entry_Price_Closed_Below_LL at " + tradeDate + " " + candleTime);

        String sql = "CALL sp_wrapper_ST_7_B_Sell_15Min_Cndt_6_Entry_Price_Closed_Below_LL(?, ?)";

        try (CallableStatement cs =
                     conn.prepareCall(sql)) {

            cs.setDate(1, tradeDate);
            cs.setTime(2, candleTime);

            cs.execute();

        } catch (Exception e) {
            e.printStackTrace();
        }

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + " End ✅ sp_wrapper_ST_7_B_Sell_15Min_Cndt_6_Entry_Price_Closed_Below_LL | "
                + tradeDate + " " + candleTime + " | ");

    }
    public void sp_ST_7_B_Sell_15Min_Cndt_6_B_Update_Stop_Loss_Price(Connection conn, Date tradeDate, Time candleTime) throws SQLException {

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + "➡ Start sp_wrapper_ST_7_B_Sell_15Min_Cndt_6_B_Update_Stop_Loss_Price at " + tradeDate + " " + candleTime);

        String sql = "CALL sp_wrapper_ST_7_B_Sell_15Min_Cndt_6_B_Update_Stop_Loss_Price(?, ?)";

        try (CallableStatement cs =
                     conn.prepareCall(sql)) {

            cs.setDate(1, tradeDate);
            cs.setTime(2, candleTime);

            cs.execute();

        } catch (Exception e) {
            e.printStackTrace();
        }

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + " End ✅ sp_wrapper_ST_7_B_Sell_15Min_Cndt_6_B_Update_Stop_Loss_Price | "
                + tradeDate + " " + candleTime + " | ");

    }
    public void sp_ST_7_B_Sell_15Min_Cndt_6_C_calculate_trade_risk_with_charges(Connection conn, Date tradeDate, Time candleTime) throws SQLException {

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + "➡ Start sp_wrapper_ST_7_B_Sell_15Min_Cndt_6_C_get_sell_trade_risk_amunt at " + tradeDate + " " + candleTime);

        String sql = "CALL sp_wrapper_ST_7_B_Sell_15Min_Cndt_6_C_get_sell_trade_risk_amunt(?, ?)";

        try (CallableStatement cs =
                     conn.prepareCall(sql)) {

            cs.setDate(1, tradeDate);
            cs.setTime(2, candleTime);

            cs.execute();

        } catch (Exception e) {
            e.printStackTrace();
        }

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + " End ✅ sp_wrapper_ST_7_B_Sell_15Min_Cndt_6_C_get_sell_trade_risk_amunt | "
                + tradeDate + " " + candleTime + " | ");

    }

    // (Higher time frame) 1 Hour histogram details updation for triggered alert stocks
    public void sp_ST_7_B_Sell_1h_Cndt_6_D_update_prev_1hour_details(Connection conn, Date tradeDate, Time candleTime) throws SQLException {

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + "➡ Start sp_wrapper_ST_7_B_Sell_1h_Cndt_6_D_update_prev_1hour_details at " + tradeDate + " " + candleTime);

        String sql = "CALL sp_wrapper_ST_7_B_Sell_1h_Cndt_6_D_update_prev_1hour_details(?, ?)";

        try (CallableStatement cs =
                     conn.prepareCall(sql)) {

            cs.setDate(1, tradeDate);
            cs.setTime(2, candleTime);

            cs.execute();

        } catch (Exception e) {
            e.printStackTrace();
        }

        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] " + " End ✅ sp_wrapper_ST_7_B_Sell_1h_Cndt_6_D_update_prev_1hour_details | "
                + tradeDate + " " + candleTime + " | ");

    }
    // </editor-fold>

    // </editor-fold>

    public void callAllStoredProcedure(Date tradeDate, Time candleTime) {

//        Date tradeDate  = Date.valueOf(currentCandleSlot.toLocalDate());
//        Time candleTime  = Time.valueOf(currentCandleSlot.toLocalTime());
        long startTime = System.currentTimeMillis();   // ⏱️ START
        System.out.println("\n🚀 SLOT START → " + tradeDate + " " + candleTime);

        try (Connection conn = dataSource.getConnection()) {

            conn.setAutoCommit(false);  // SPs manage transactions internally

            // <editor-fold desc="5 min master_candle">

                // <editor-fold desc="5 min common sps">
//                execute_all_fvgs_sps_of_master_candle_table(conn, tradeDate, candleTime);
//
//                updateSMA12(conn, tradeDate, candleTime);
//
//                update_supertrnd_values_of_master_candle_table(conn, tradeDate, candleTime);
//
//                macdIndicator.MacdCalculatorForHistogram(conn, tradeDate, candleTime, CandleTableConstants.CandleTable.M5.getTable());
//                update_sma_12_of_histogram_for_slot(conn, tradeDate, candleTime);
//
//                update_histogram_candle_color_and_crossover_slot(conn, tradeDate, candleTime);
//                sp_5m_compute_histo_rg_combo_Curr_lowest_n_prev_highest_value(conn, tradeDate, candleTime);
//                sp_5m_compute_histo_gr_combo_Curr_highest_n_prev_lowest_value(conn, tradeDate, candleTime);
                // </editor-fold>

                // <editor-fold desc="5 min strategies sps">
                //Note : Keep 'condition_1' only DO NOT ADD 'condition_2' , otherwise code won't work
//                sp_ST_7_A_Sell_Cndt_1A_2A_Failing_Of_LL_Structure(conn, tradeDate, candleTime,"condition_1");
//                sp_ST_7_A_Sell_Cndt_3A_4A_Failing_Of_HH_Structure(conn, tradeDate, candleTime,"condition_3,condition_4");
//                sp_ST_7_A_Sell_Cndt_5A_6A_Failing_Of_Retested_FVG(conn, tradeDate, candleTime,"condition_5,condition_6,condition_7");
//
//                sp_ST_7_A_Sell_Cndt_1_Find_Lowest_Low(conn, tradeDate, candleTime);
//                sp_ST_7_A_Sell_Cndt_2_Price_Closed_Above_LH(conn, tradeDate, candleTime);
//                sp_ST_7_A_Sell_Cndt_3_Higher_High_Formed(conn, tradeDate, candleTime);
//                sp_ST_7_A_Sell_Cndt_4_Price_Closed_Below_LL(conn, tradeDate, candleTime);
//                sp_ST_7_A_Sell_Cndt_5_Get_Retested_FVG_After_Setup_Breakout(conn, tradeDate, candleTime);

//                sp_ST_7_A_Sell_Cndt_6_B_Rank_The_Retested_FVG(conn, tradeDate, candleTime);

                // </editor-fold>

            // </editor-fold>

            // <editor-fold desc="15 min master_candle">
                // 15 min candle calculation
                if (is15MinExecutionTime(candleTime)) {

                    Time executionTime = candleTime;

                    Time candle15mTime = Time.valueOf(candleTime.toLocalTime().minusMinutes(10));

                    ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
                    System.out.println("⏱️ 15-min execution time → " + ts +
                            " Updating 15-Min candle of time slot : " + candle15mTime);

                    if (candleTime.toLocalTime().equals(LocalTime.of(15, 30))) {
                        System.out.println("⏱️ Special handling for 15:30 candle");
                    }

                    // <editor-fold desc="15 min common sps">
                        // ONLY trigger 15-min SP here
                        // Note : If candleTime is 9:30 then we have to build 9:15 15min candle data from
                                //(09:15, 09:20, 09:25) 5 mins candle , hence keeping the time as same
                        // Build 15m candle
//                        sp_insert_15m_candle_from_5m(conn, tradeDate, executionTime);
//
//                        // Note : If candleTime is 9:30 then we have to operate on 9:15 15min candle data
//                        // Run all logic on actual 15m candle
//                        sp_15m_update_sma_12_for_slot(conn, tradeDate, candle15mTime);
//                        sp_15m_update_supertrend_hybrid_safe(conn, tradeDate, candle15mTime);
//                        sp_15m_execute_all_FVGs_stored_procedure(conn, tradeDate, candle15mTime);

                        // ✅ commit before MACD
//                        conn.commit();

//                        macdIndicator.MacdCalculatorForHistogram(conn, tradeDate, candle15mTime, CandleTableConstants.CandleTable.M15.getTable());
////
//                        sp_15m_update_histogram_candle_color_and_crossover_slot(conn, tradeDate, candle15mTime);
//                        sp_15m_update_sma_12_of_histogram_for_slot(conn, tradeDate, candle15mTime);
//                        sp_15m_compute_histo_rg_combo_Curr_lowest_n_prev_highest_value(conn, tradeDate, candle15mTime);
//                        sp_15m_compute_histo_gr_combo_Curr_highest_n_prev_lowest_value(conn, tradeDate, candle15mTime);
//
//                        conn.commit();
                    // </editor-fold>

                    // <editor-fold desc="15 min strategies sps">

                    sp_ST_7_B_Sell_15Min_Cndt_1A_2A_Failing_Of_LL_Structure(conn, tradeDate, candle15mTime,"condition_1");
                    sp_ST_7_B_Sell_15Min_Cndt_3A_4A_Failing_Of_HH_Structure(conn, tradeDate, candle15mTime,"condition_3,condition_4,condition_5");
                    sp_ST_7_B_Sell_15Min_Cndt_6A_Failing_Of_MACD_Rollover(conn, tradeDate, candle15mTime,"condition_6");

                    sp_ST_7_B_Sell_15Min_Cndt_1_Find_Lowest_Low(conn, tradeDate, candle15mTime);
                    sp_ST_7_B_Sell_15Min_Cndt_2_Price_Closed_Above_LH(conn, tradeDate, candle15mTime);
                    sp_ST_7_B_Sell_15Min_Cndt_3_Higher_High_Formed(conn, tradeDate, candle15mTime);
                    sp_ST_7_B_Sell_15Min_Cndt_4_Price_Closed_Below_LL(conn, tradeDate, candle15mTime);
                    sp_ST_7_B_Sell_15Min_Cndt_4_B_Verify_Green_Histogram(conn, tradeDate, candle15mTime);
                    sp_ST_7_B_Sell_15Min_Cndt_4_C_Update_HH_after_Setup_Breakout(conn, tradeDate, candle15mTime);
                    sp_ST_7_B_Sell_15Min_Cndt_5_MACD_Rollover(conn, tradeDate, candle15mTime);
                    sp_ST_7_B_Sell_15Min_Cndt_6_Entry_Price_Closed_Below_LL(conn, tradeDate, candle15mTime);
                    sp_ST_7_B_Sell_15Min_Cndt_6_B_Update_Stop_Loss_Price(conn, tradeDate, candle15mTime);
                    sp_ST_7_B_Sell_15Min_Cndt_6_C_calculate_trade_risk_with_charges(conn, tradeDate, candle15mTime);

                    // (Higher time frame) 1 Hour histogram details updation for triggered alert stocks
                    sp_ST_7_B_Sell_1h_Cndt_6_D_update_prev_1hour_details(conn, tradeDate, candle15mTime);

                    // </editor-fold>

                }

                // <editor-fold desc=" Below Sps are from ST_7_A_Sell 5 MIN candle strategy , hence commneting for time being">
                // Below Sps are from ST_7_A_Sell 5 MIN candle strategy , hence commneting for time being
//                sp_ST_7_A_Sell_Cndt_5B_Calculate_15_Min_low_Zone_details(conn, tradeDate, candleTime);
//                sp_ST_7_A_Sell_Cndt_6_15_Min_MACD_Histo_Rollover(conn, tradeDate, candleTime);  // new for 15 min time frame
//                sp_ST_7_A_Sell_Cndt_7_Confirm_5_Min_Histogram_is_RED_For_Entry(conn, tradeDate, candleTime);
                // </editor-fold>

            // </editor-fold>

            // <editor-fold desc="1 Hour master_candle">

                if (is1HourExecutionTime(candleTime)) {

                    Time executionTime = candleTime;
                    Time candle1hTime = null;

                    // to handle special case for 1 hour time frame , as last candle is of only 15 min
                    if (candleTime.toLocalTime().equals(LocalTime.of(15, 25))) {
                        candle1hTime = Time.valueOf(LocalTime.of(15, 15));
                    } else {
                        candle1hTime = Time.valueOf(candleTime.toLocalTime().minusMinutes(55));
                    }

                    ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
                    System.out.println("⏱️ 1-Hour execution time → " + ts +
                            " Updating 1-Hour candle of time slot : " + candle1hTime);

                    //<editor-fold desc="1 Hour common sps">
//                        sp_insert_1h_candle_from_5m(conn, tradeDate, executionTime);

//                        sp_1h_update_sma_12_for_slot(conn, tradeDate, candle1hTime);

//                     ✅ commit before MACD
//                        conn.commit();
//
//                        macdIndicator.MacdCalculatorForHistogram(conn, tradeDate, candle1hTime, CandleTableConstants.CandleTable.H1.getTable());
//
//                        sp_1h_update_histogram_candle_color_and_crossover_slot(conn, tradeDate, candle1hTime);
//                        sp_1h_update_sma_12_of_histogram_for_slot(conn, tradeDate, candle1hTime);

                        // not need now hence keep it commented
//                        sp_1h_compute_histo_rg_combo_Curr_lowest_n_prev_highest_value(conn, tradeDate, candle1hTime);
//                        sp_1h_compute_histo_gr_combo_Curr_highest_n_prev_lowest_value(conn, tradeDate, candle1hTime);

//                        conn.commit();
                    // </editor-fold>

                }

            // </editor-fold>

            long endTime = System.currentTimeMillis();   // ⏱️ END

            long diff = endTime - startTime;

            double seconds = diff / 1000.0;
            double minutes = seconds / 60.0;

            System.out.println("🚀  SLOT END → " + tradeDate + " " + candleTime +
                    " | Total Time = " + diff + " ms (" +
                    seconds + " sec, " +
                    minutes + " min)");

            conn.commit();               // ✅ commit once

            // <editor-fold desc="old sps">
            //-----------------------------
            //step 1:
//            sp_ST_2_A_Sell_Common_Failed_Of_Higher_High(conn, tradeDate, candleTime,"condition_1,condition_2");
//            sp_ST_2_A_Sell_Cndt_3A_Failing_Of_Retested_FVG(conn, tradeDate, candleTime,"condition_3,condition_4");
//
//            sp_ST_2_A_Sell_Cndt_1_Find_Highest_High(conn, tradeDate, candleTime);
//            sp_ST_2_A_Sell_Cndt_2_Find_Lowest_High(conn, tradeDate, candleTime);
//            sp_ST_2_A_Sell_Cndt_3_Get_Retested_FVG_After_LH(conn, tradeDate, candleTime);
//            sp_ST_2_A_Sell_Cndt_2_And_3_Price_Closed_Below_Setup(conn, tradeDate, candleTime);
//            sp_ST_2_A_Sell_Cndt_4_MACD_Histo_Rollover(conn, tradeDate, candleTime);
            //-----------------------------

//            sp_ST_1_Sell_Type_B_Cndt_2A_Failing_Of_Setup_Before_Trigger(conn, tradeDate, candleTime);
//            sp_ST_1_Sell_Type_B_Cndt_3A_Failing_Of_Setup_After_Trigger(conn, tradeDate, candleTime);
//            sp_ST_1_Sell_Type_B_Cndt_4A_Failing_Of_Setup_After_Rollover(conn, tradeDate, candleTime);
//
//           // step 2:
//            sp_ST_1_Sell_Type_B_Cndt_1_Filter_Retested_highest_Sell_FVG(conn, tradeDate, candleTime);
//            sp_ST_1_Sell_Type_B_Cndt_2_Verify_Unbroken_Buy_FVG_Exist(conn, tradeDate, candleTime);
//            sp_ST_1_Sell_Type_B_Cndt_2_B_Update_Confirmed_Setup_Low_Price(conn, tradeDate, candleTime);
//            sp_ST_1_Sell_Type_B_Cndt_3_Entry_Once_Price_Closed_Below_Setup(conn, tradeDate, candleTime);
//            sp_ST_1_Sell_Type_B_Cndt_4_MACD_Histo_Rollover(conn, tradeDate, candleTime);

            // Add MACD step here
//            ST_1_Sell_Type_A_Cndt_7_verify_MACD_Histo_Rollover(conn, tradeDate, candleTime);

            //ST_1_Sell_Type_A
//            ST_1_Sell_Type_A_Cndt_5_A_Chck_Prce_is_Above_S_FVG(conn, tradeDate, candleTime);
//            ST_1_Sell_Type_A_Cndt_2_A_verify_Faild_Supprting_FVG(conn, tradeDate, candleTime);
//            ST_1_Sell_Type_A_Cndt_1_Filter_Failed_Sell_iFVG(conn, tradeDate, candleTime);
//            ST_1_Sell_Type_A_Cndt_2_verify_supporting_FVG(conn, tradeDate, candleTime);
//            ST_1_Sell_Type_A_Cndt_3_Get_Retested_FVG_After_Setup(conn, tradeDate, candleTime);
//            ST_1_Sell_Type_A_Cndt_4_Verify_Supporting_FVG_Failed(conn, tradeDate, candleTime);
//            ST_1_Sell_Type_A_Cndt_5_Chck_Prce_is_belw_S_FVG_agan(conn, tradeDate, candleTime);
//            ST_1_Sell_Type_A_Cndt_6_Check_Retesting_Below_S_FVG(conn, tradeDate, candleTime);


//
//            //TODO : details of exapmle date 28 Jan 26 for nifty 50 time 14:20 , bank nifty time 14:35
//            ST_1_Sell_Trade_Condition_Common_Failed_Of_iFVG(conn, tradeDate, candleTime,"condition_2,condition_3,condition_4,condition_5");
//            ST_1_Sell_Trade_Condition_Common_Failed_Of_iFVG(conn, tradeDate, candleTime,"condition_3,condition_4,condition_5");
//            ST_1_Execution_Of_All_Comm_Cndt_For_4_And_5(conn, tradeDate, candleTime);
//            ST_1_Sell_Trade_Condition_5_MACD_Histo_Validation(conn, tradeDate, candleTime);
//            ST_1_Sell_Trade_Condition_4_Retesting_Of_iFVG_Block(conn, tradeDate, candleTime);
//            ST_1_Cndt_4_A_Validate_setup_after_retest_cndt(conn, tradeDate, candleTime);
//            ST_1_Execution_Of_All_Comm_Cndt_For_4_And_5(conn, tradeDate, candleTime);
//            ST_1_Sell_Trade_Condition_3_Price_Closing_Below_SMA(conn, tradeDate, candleTime);
//            ST_1_Sell_Trade_Condition_2_iFVG_Formation(conn, tradeDate, candleTime);
//            ST_1_Sell_Trade_Condition_1_Filter_Buy_FVG(conn, tradeDate, candleTime);
            // </editor-fold>


        } catch (Exception e) {
            e.printStackTrace();
        }

    }
//    public void callAllStoredProcedure(Date tradeDate, Time candleTime) {
//
////        Date tradeDate  = Date.valueOf(currentCandleSlot.toLocalDate());
////        Time candleTime  = Time.valueOf(currentCandleSlot.toLocalTime());
//
//        try {
//            // Strictly do not change below sequence of SP execution
//            // TODO - Add Steps details along with logic and table name for easy understanding
//
//            // Step 1 :
//            //This is precondition before starting actual validation
//            // After getting 5 min candle data from vendor ,
//            // calling 3 SP's currently - update date 24 Jan 26
//            //1. sp_wrapper_update_buy_and_sell_fvg_for_slot
//            //2. sp_wrapper_update_macd_26_12_9
//            //3. sp_wrapper_update_supertrnd_values_of_master_candle_table
//            this.execute_all_technical_indicators(tradeDate,candleTime);
//
//            // Step 2 :
//            // In This, we are stopping time slot for which price has closed above their buy FVG block for "condition_2,condition_3,condition_4"
//            this.ST_1_Sell_Trade_Condition_Common_Failed_Of_iFVG(tradeDate,candleTime, "condition_2,condition_3,condition_4,condition_5");
//
//            // Step 3 :
//            this.ST_1_Execution_Of_All_Comm_Cndt_For_4_And_5(tradeDate,candleTime);
//
//            // Step 4 :
//            // In this, we are starting last condition first , executing condition 5
//            this.ST_1_Sell_Trade_Condition_5_MACD_Histo_Validation(tradeDate,candleTime);
//
//            // Step 5 :
//            // In this, validation for condition 4 , Retesting_Of_iFVG_Block
//            // where is price high is >= buy FVG
//            this.ST_1_Sell_Trade_Condition_4_Retesting_Of_iFVG_Block(tradeDate,candleTime);
//
//            // Step 6 : executing again
//            this.ST_1_Execution_Of_All_Comm_Cndt_For_4_And_5(tradeDate,candleTime);
//
//            // Step 4 :
//            // In this, we are starting last condition first , executing condition 5
////            this.ST_1_Sell_Trade_Condition_5_MACD_Histo_Validation(tradeDate,candleTime);
//
//
//            //as of now not using ATR and volume , as it is not giving right signal hence commenting out below function
//            //this.ST_1_update_trade_rating_for_condition_5_stocks(tradeDate,candleTime);
//
//            //Step 5 :
//            // In this, calculation supertrend for completed time slot , selection slot with 'condition_5' and status is 'completed'
//            // so in final data, we can segregate received alert stocks on basis of supertrend up and down
//            // Not required now as we are updating data directly into master_candle table
//            // update date : 24 Jan 26
////            this.update_Supertrnd_Values_For_Stocks_Passed_All_Filter_Conditions(tradeDate,candleTime);
//
//            //Step 7 :
//            //In this, validation for condition 3 , Price_Closing_Below_SMA
//            this.ST_1_Sell_Trade_Condition_3_Price_Closing_Below_SMA(tradeDate,candleTime);
//
//            //Step 8 :
//            //In this, validation for condition 2 , iFVG_Formation
//            this.ST_1_Sell_Trade_Condition_2_iFVG_Formation(tradeDate,candleTime);
//
//            // step 9 :
//            //In this, validation for condition 1 , Buy_FVG
//            this.ST_1_Sell_Trade_Condition_1_Filter_Buy_FVG(tradeDate,candleTime);
//
//            // Update
////            tbl_Cndle_upda_status.update_All_SP_Execution_Completion_Time_for_slot(tradeDate.toLocalDate(), candleTime.toLocalTime());
//
//
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//    }

    public void call_SP_to_update_Tech_Indi_Values_of_master_candle_table_for_a_day(Date tradeDate, Time candleTime) {

        try (Connection conn = dataSource.getConnection()) {

            conn.setAutoCommit(false); ; // SPs manage transactions internally

            // 1️⃣ Run all technical indicators

            //Commenting out below as there an issue for MACD histgram calculation
            //hence calling indicator separately
//            execute_all_technical_indicators(conn, tradeDate, candleTime);

            update_buy_and_sell_fvg_for_slot(conn, tradeDate, candleTime);
            update_retesting_status_of_buy_fvg_block(conn, tradeDate, candleTime);
            update_retesting_status_of_sell_fvg_block(conn, tradeDate, candleTime);
            updateSMA12(conn, tradeDate, candleTime);
            macdIndicator.MacdCalculatorForHistogram(conn, tradeDate, candleTime,MASTER_CANDLE_5M);
            update_supertrnd_values_of_master_candle_table(conn, tradeDate, candleTime);

            conn.commit();               // ✅ commit once

        } catch (Exception e) {
            e.printStackTrace();
        }

//        try {
//
//            // Step 1 :
//            //This is precondition before starting actual validation
//            // After getting 5 min candle data from vendor ,
//            // Calculate technical indicator values for sma_12, ema 12 etc and update th master_candle table
////            this.update_macd_26_12_9(tradeDate,candleTime);
////            this.update_atr_14(tradeDate,candleTime);
////            this.update_atr_regime(tradeDate,candleTime);
////            this.update_aggregated_volume(tradeDate,candleTime);
//            this.execute_all_technical_indicators(tradeDate,candleTime);
//
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
    }
}
