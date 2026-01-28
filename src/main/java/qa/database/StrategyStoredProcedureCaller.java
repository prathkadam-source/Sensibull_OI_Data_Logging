package qa.database;

import javax.sql.DataSource;
import java.sql.*;
import java.time.LocalDateTime;

import qa.commonfuctions.Constants;

import static qa.database.database_fuctions.dataSource;


public class StrategyStoredProcedureCaller {
    public DataSource dataSource;

//    private final table_candle_updation_status_queries candleStatusQueries;

    public StrategyStoredProcedureCaller(DataSource dataSource) {
        this.dataSource = dataSource;
        // 👇 create dependency here
//        this.candleStatusQueries =
//                new table_candle_updation_status_queries(dataSource, this);
    }

    public void updateSMA12(Date tradeDate, Time candleTime) {

        String sql = "CALL sp_wrapper_update_sma_12(?, ?)";

        try (Connection conn = dataSource.getConnection();
             CallableStatement cs = conn.prepareCall(sql)) {

            cs.setDate(1, tradeDate);
            cs.setTime(2, candleTime);

            cs.execute();

            System.out.println("✅ SMA-12 updated |"
                    + " | " + tradeDate + " " + candleTime);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void update_macd_26_12_9(Date tradeDate, Time candleTime) {

        String sql = "CALL sp_wrapper_update_macd_26_12_9(?, ?)";

        try (Connection conn = dataSource.getConnection();
             CallableStatement cs = conn.prepareCall(sql)) {

            cs.setDate(1, tradeDate);
            cs.setTime(2, candleTime);

            cs.execute();

            System.out.println("✅ sp_wrapper_update_macd_26_12_9 | "
                    + tradeDate + " " + candleTime + " | ");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void update_atr_14(Date tradeDate, Time candleTime) {

        String sql = "CALL sp_wrapper_update_atr_14(?, ?)";

        try (Connection conn = dataSource.getConnection();
             CallableStatement cs = conn.prepareCall(sql)) {

            cs.setDate(1, tradeDate);
            cs.setTime(2, candleTime);

            cs.execute();

            System.out.println("✅ sp_wrapper_update_atr_14 | "
                    + tradeDate + " " + candleTime + " | ");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void update_atr_regime(Date tradeDate, Time candleTime) {

        String sql = "CALL sp_wrapper_update_atr_regime(?, ?)";

        try (Connection conn = dataSource.getConnection();
             CallableStatement cs = conn.prepareCall(sql)) {

            cs.setDate(1, tradeDate);
            cs.setTime(2, candleTime);

            cs.execute();

            System.out.println("✅ sp_wrapper_update_atr_regime | "
                    + tradeDate + " " + candleTime + " | ");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void update_aggregated_volume(Date tradeDate, Time candleTime) {

        String sql = "CALL sp_wrapper_update_aggregated_volume(?, ?)";

        try (Connection conn = dataSource.getConnection();
             CallableStatement cs = conn.prepareCall(sql)) {

            cs.setDate(1, tradeDate);
            cs.setTime(2, candleTime);

            cs.execute();

            System.out.println("✅ sp_wrapper_update_aggregated_volume | "
                    + tradeDate + " " + candleTime + " | ");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void update_buy_and_sell_fvg_for_slot(Date tradeDate, Time candleTime) {

        String sql = "CALL sp_wrapper_update_buy_and_sell_fvg_for_slot(?, ?)";

        try (Connection conn = dataSource.getConnection();
             CallableStatement cs = conn.prepareCall(sql)) {

            cs.setDate(1, tradeDate);
            cs.setTime(2, candleTime);

            cs.execute();

            System.out.println("✅ sp_wrapper_update_buy_and_sell_fvg_for_slot | "
                    + tradeDate + " " + candleTime + " | ");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void ST_1_Sell_Trade_Condition_1_Filter_Buy_FVG(Connection conn, Date tradeDate, Time candleTime) throws SQLException {

        String sql = "CALL sp_wrapper_ST_1_Sell_Trade_Condition_1_Filter_Buy_FVG(?, ?)";

        try (CallableStatement cs =
                     conn.prepareCall(sql)) {

            cs.setDate(1, tradeDate);
            cs.setTime(2, candleTime);

            cs.execute();

            System.out.println("✅ sp_wrapper_ST_1_Sell_Trade_Condition_1_Filter_Buy_FVG | "
                    + " | " + tradeDate + " " + candleTime);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void ST_1_Sell_Trade_Condition_2_iFVG_Formation(Connection conn, Date tradeDate, Time candleTime) throws SQLException {

        String sql = "CALL sp_wrapper_ST_1_Sell_Trade_Condition_2_iFVG_Formation(?, ?)";

        try (CallableStatement cs =
                     conn.prepareCall(sql)) {

            cs.setDate(1, tradeDate);
            cs.setTime(2, candleTime);

            cs.execute();

            System.out.println("✅ sp_wrapper_ST_1_Sell_Trade_Condition_2_iFVG_Formation | "
                    + " | " + tradeDate + " | " + candleTime);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void ST_1_Sell_Trade_Condition_Common_Failed_Of_iFVG(Connection conn,Date tradeDate, Time candleTime, String filter_conditions) throws SQLException {

        String sql = "CALL sp_wrapper_ST_1_Sell_Trade_Condition_Common_Failed_Of_iFVG(?, ?, ?)";

        try (CallableStatement cs =
                     conn.prepareCall(sql)) {

            cs.setDate(1, tradeDate);
            cs.setTime(2, candleTime);
            cs.setString(3, filter_conditions);

            cs.execute();

            System.out.println("✅ sp_wrapper_ST_1_Sell_Trade_Condition_Common_Failed_Of_iFVG | "
                    + tradeDate + " " + candleTime + " | " + filter_conditions);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void ST_1_Sell_Trade_Condition_3_Price_Closing_Below_SMA(Connection conn, Date tradeDate, Time candleTime) throws SQLException {

        String sql = "CALL sp_wrapper_ST_1_Sell_Trade_Condition_3_Price_Closing_Below_SMA(?, ?)";

        try (CallableStatement cs =
                     conn.prepareCall(sql)) {

            cs.setDate(1, tradeDate);
            cs.setTime(2, candleTime);

            cs.execute();

            System.out.println("✅ sp_wrapper_ST_1_Sell_Trade_Condition_3_Price_Closing_Below_SMA | "
                    + " | " + tradeDate + " " + candleTime);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void ST_1_Sell_Trade_Condition_4_Retesting_Of_iFVG_Block(Connection conn, Date tradeDate, Time candleTime) throws SQLException {

        String sql = "CALL sp_wrapper_ST_1_Sell_Trade_Condition_4_Retesting_Of_iFVG_Block(?, ?)";

        try (CallableStatement cs =
                     conn.prepareCall(sql)) {

            cs.setDate(1, tradeDate);
            cs.setTime(2, candleTime);

            cs.execute();

            System.out.println("✅ sp_wrapper_ST_1_Sell_Trade_Condition_4_Retesting_Of_iFVG_Block | "
                    + tradeDate + " " + candleTime + " | ");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void ST_1_update_trade_rating_for_condition_5_stocks(Date tradeDate, Time candleTime) {

        String sql = "CALL sp_wrapper_ST_1_update_trade_rating_for_condition_5_stocks(?, ?)";

        try (Connection conn = dataSource.getConnection();
             CallableStatement cs = conn.prepareCall(sql)) {

            cs.setDate(1, tradeDate);
            cs.setTime(2, candleTime);

            cs.execute();

            System.out.println("✅ sp_wrapper_ST_1_update_trade_rating_for_condition_5_stocks | "
                    + tradeDate + " " + candleTime + " | ");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void ST_1_Sell_Trade_Condition_5_MACD_Histo_Validation(Connection conn, Date tradeDate, Time candleTime) throws SQLException {

        String sql = "CALL sp_wrapper_ST_1_Sell_Trade_Condition_5_MACD_Hist_Validation(?, ?)";

        try (CallableStatement cs =
                     conn.prepareCall(sql)) {

            cs.setDate(1, tradeDate);
            cs.setTime(2, candleTime);

            cs.execute();

            System.out.println("✅ sp_wrapper_ST_1_Sell_Trade_Condition_5_MACD_Hist_Validation | "
                    + tradeDate + " " + candleTime + " | " );
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void ST_1_Execution_Of_All_Comm_Cndt_For_4_And_5(Connection conn, Date tradeDate, Time candleTime) throws SQLException {

        String sql = "CALL sp_wrapper_ST_1_Execution_Of_All_Comm_Cndt_For_4_And_5(?, ?)";

        try (CallableStatement cs =
                     conn.prepareCall(sql)) {

            cs.setDate(1, tradeDate);
            cs.setTime(2, candleTime);

            cs.execute();

            System.out.println("✅ sp_wrapper_ST_1_Execution_Of_All_Comm_Cndt_For_4_And_5 | "
                    + tradeDate + " " + candleTime + " | " );
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

//    public void execute_all_technical_indicators(Date tradeDate, Time candleTime) {
//
//        String sql = "CALL sp_wrapper_execute_all_technical_indicators(?, ?)";
//
//        try (Connection conn = dataSource.getConnection();
//             CallableStatement cs = conn.prepareCall(sql)) {
//
//            cs.setDate(1, tradeDate);
//            cs.setTime(2, candleTime);
//
//            cs.execute();
//
//            System.out.println("✅ sp_wrapper_execute_all_technical_indicators | "
//                    + tradeDate + " " + candleTime + " | " );
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//    }

    private void execute_all_technical_indicators(Connection conn, Date tradeDate, Time candleTime) throws SQLException {

        String sql = "CALL sp_wrapper_execute_all_technical_indicators(?, ?)";

        try (CallableStatement cs =
                     conn.prepareCall(sql)) {

            cs.setDate(1, tradeDate);
            cs.setTime(2, candleTime);

            System.out.println("➡ About to execute SP at " + tradeDate + " " + candleTime);
//            cs.setQueryTimeout(120);
            cs.execute();

            System.out.println("✅ Finished SP at " + tradeDate + " " + candleTime);

            System.out.println("✅ sp_wrapper_execute_all_technical_indicators | "
                    + tradeDate + " " + candleTime + " | " );
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    //-------------------------------------------------------------------

//    public void callAllStoredProcedure(LocalDateTime currentCandleSlot) {

    public void callAllStoredProcedure(Date tradeDate, Time candleTime) {

//        Date tradeDate  = Date.valueOf(currentCandleSlot.toLocalDate());
//        Time candleTime  = Time.valueOf(currentCandleSlot.toLocalTime());
        try (Connection conn = dataSource.getConnection()) {

//            conn.setAutoCommit(false); // SPs manage transactions internally
            conn.setAutoCommit(true); // SPs manage transactions internally

            execute_all_technical_indicators(conn, tradeDate, candleTime);
            //TODO : add details of banknifty and nifty for exapmle
//            ST_1_Sell_Trade_Condition_Common_Failed_Of_iFVG(conn, tradeDate, candleTime,"condition_2,condition_3,condition_4,condition_5");
            ST_1_Sell_Trade_Condition_Common_Failed_Of_iFVG(conn, tradeDate, candleTime,"condition_3,condition_4,condition_5");
            ST_1_Execution_Of_All_Comm_Cndt_For_4_And_5(conn, tradeDate, candleTime);
            ST_1_Sell_Trade_Condition_5_MACD_Histo_Validation(conn, tradeDate, candleTime);
            ST_1_Sell_Trade_Condition_4_Retesting_Of_iFVG_Block(conn, tradeDate, candleTime);
            ST_1_Execution_Of_All_Comm_Cndt_For_4_And_5(conn, tradeDate, candleTime);
            ST_1_Sell_Trade_Condition_3_Price_Closing_Below_SMA(conn, tradeDate, candleTime);
            ST_1_Sell_Trade_Condition_2_iFVG_Formation(conn, tradeDate, candleTime);
            ST_1_Sell_Trade_Condition_1_Filter_Buy_FVG(conn, tradeDate, candleTime);

//            conn.commit();               // ✅ commit once
//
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

            conn.setAutoCommit(false); // SPs manage transactions internally

            // 1️⃣ Run all technical indicators
            execute_all_technical_indicators(conn, tradeDate, candleTime);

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
