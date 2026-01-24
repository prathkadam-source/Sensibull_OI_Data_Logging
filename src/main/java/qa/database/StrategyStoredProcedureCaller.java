package qa.database;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.CallableStatement;
import java.sql.Time;
import java.sql.Date;
import java.time.LocalDateTime;

import qa.commonfuctions.Constants;


public class StrategyStoredProcedureCaller {
    public DataSource dataSource;

//    public table_candle_updation_status_queries tbl_Cndle_upda_status;

    public StrategyStoredProcedureCaller(DataSource dataSource) {
        this.dataSource = dataSource;
//        this.tbl_Cndle_upda_status =
//                new table_candle_updation_status_queries(this.dataSource);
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

    public void ST_1_Sell_Trade_Condition_1_Filter_Buy_FVG(Date tradeDate, Time candleTime) {

        String sql = "CALL sp_wrapper_ST_1_Sell_Trade_Condition_1_Filter_Buy_FVG(?, ?)";

        try (Connection conn = dataSource.getConnection();
             CallableStatement cs = conn.prepareCall(sql)) {

            cs.setDate(1, tradeDate);
            cs.setTime(2, candleTime);

            cs.execute();

            System.out.println("✅ sp_wrapper_ST_1_Sell_Trade_Condition_1_Filter_Buy_FVG | "
                    + " | " + tradeDate + " " + candleTime);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void ST_1_Sell_Trade_Condition_2_iFVG_Formation(Date tradeDate, Time candleTime) {

        String sql = "CALL sp_wrapper_ST_1_Sell_Trade_Condition_2_iFVG_Formation(?, ?)";

        try (Connection conn = dataSource.getConnection();
             CallableStatement cs = conn.prepareCall(sql)) {

            cs.setDate(1, tradeDate);
            cs.setTime(2, candleTime);

            cs.execute();

            System.out.println("✅ sp_wrapper_ST_1_Sell_Trade_Condition_2_iFVG_Formation | "
                    + " | " + tradeDate + " | " + candleTime);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void ST_1_Sell_Trade_Condition_Common_Failed_Of_iFVG(Date tradeDate, Time candleTime, String filter_conditions) {

        String sql = "CALL sp_wrapper_ST_1_Sell_Trade_Condition_Common_Failed_Of_iFVG(?, ?, ?)";

        try (Connection conn = dataSource.getConnection();
             CallableStatement cs = conn.prepareCall(sql)) {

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

    public void ST_1_Sell_Trade_Condition_3_Price_Closing_Below_SMA(Date tradeDate, Time candleTime) {

        String sql = "CALL sp_wrapper_ST_1_Sell_Trade_Condition_3_Price_Closing_Below_SMA(?, ?)";

        try (Connection conn = dataSource.getConnection();
             CallableStatement cs = conn.prepareCall(sql)) {

            cs.setDate(1, tradeDate);
            cs.setTime(2, candleTime);

            cs.execute();

            System.out.println("✅ sp_wrapper_ST_1_Sell_Trade_Condition_3_Price_Closing_Below_SMA | "
                    + " | " + tradeDate + " " + candleTime);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void ST_1_Sell_Trade_Condition_4_Retesting_Of_iFVG_Block(Date tradeDate, Time candleTime) {

        String sql = "CALL sp_wrapper_ST_1_Sell_Trade_Condition_4_Retesting_Of_iFVG_Block(?, ?)";

        try (Connection conn = dataSource.getConnection();
             CallableStatement cs = conn.prepareCall(sql)) {

            cs.setDate(1, tradeDate);
            cs.setTime(2, candleTime);

            cs.execute();

            System.out.println("✅ sp_wrapper_ST_1_Sell_Trade_Condition_4_Retesting_Of_iFVG_Block | "
                    + tradeDate + " " + candleTime + " | ");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    public void ST_1_Sell_Trade_Condition_4_B_verify_sell_FVG_exist(Date tradeDate, Time candleTime) {

        String sql = "CALL sp_wrapper_ST_1_Sell_Trade_Condition_4_B_verify_sell_FVG_exist(?, ?)";

        try (Connection conn = dataSource.getConnection();
             CallableStatement cs = conn.prepareCall(sql)) {

            cs.setDate(1, tradeDate);
            cs.setTime(2, candleTime);

            cs.execute();

            System.out.println("✅ sp_wrapper_ST_1_Sell_Trade_Condition_4_B_verify_sell_FVG_exist | "
                    + tradeDate + " " + candleTime + " | ");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    public void ST_1_Sell_Trade_Condition_4_C_verify_buy_FVG_exist(Date tradeDate, Time candleTime) {

        String sql = "CALL sp_wrapper_ST_1_Sell_Trade_Condition_4_C_verify_buy_FVG_exist(?, ?)";

        try (Connection conn = dataSource.getConnection();
             CallableStatement cs = conn.prepareCall(sql)) {

            cs.setDate(1, tradeDate);
            cs.setTime(2, candleTime);

            cs.execute();

            System.out.println("✅ sp_wrapper_ST_1_Sell_Trade_Condition_4_C_verify_buy_FVG_exist | "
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

    public void ST_1_Sell_Trade_Condition_5_MACD_Histo_Validation(Date tradeDate, Time candleTime) {

        String sql = "CALL sp_wrapper_ST_1_Sell_Trade_Condition_5_MACD_Hist_Validation(?, ?)";

        try (Connection conn = dataSource.getConnection();
             CallableStatement cs = conn.prepareCall(sql)) {

            cs.setDate(1, tradeDate);
            cs.setTime(2, candleTime);

            cs.execute();

            System.out.println("✅ sp_wrapper_ST_1_Sell_Trade_Condition_5_MACD_Hist_Validation | "
                    + tradeDate + " " + candleTime + " | " );
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void ST_1_Condition_5_B_Price_Closed_Below_Sell_FVG(Date tradeDate, Time candleTime, String filter_condition) {

        String sql = "CALL sp_wrapper_ST_1_Condition_5_B_Price_Closed_Below_Sell_FVG(?, ?, ?)";

        try (Connection conn = dataSource.getConnection();
             CallableStatement cs = conn.prepareCall(sql)) {

            cs.setDate(1, tradeDate);
            cs.setTime(2, candleTime);
            cs.setString(3, filter_condition);

            cs.execute();

            System.out.println("✅ sp_wrapper_ST_1_Condition_5_B_Price_Closed_Below_Sell_FVG | "
                    + tradeDate + " " + candleTime + " | " + filter_condition);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void ST_1_Condition_5_C_Price_Closed_Below_Buy_FVG(Date tradeDate, Time candleTime, String filter_condition) {

        String sql = "CALL sp_wrapper_ST_1_Condition_5_C_Price_Closed_Below_Buy_FVG(?, ?, ?)";

        try (Connection conn = dataSource.getConnection();
             CallableStatement cs = conn.prepareCall(sql)) {

            cs.setDate(1, tradeDate);
            cs.setTime(2, candleTime);
            cs.setString(3, filter_condition);

            cs.execute();

            System.out.println("✅ sp_wrapper_ST_1_Condition_5_C_Price_Closed_Below_Buy_FVG | "
                    + tradeDate + " " + candleTime + " | " + filter_condition);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void ST_1_Condition_5_D_Mark_Completion_Status(Date tradeDate, Time candleTime) {

        String sql = "CALL sp_wrapper_ST_1_Condition_5_D_Mark_Completion_Status(?, ?)";

        try (Connection conn = dataSource.getConnection();
             CallableStatement cs = conn.prepareCall(sql)) {

            cs.setDate(1, tradeDate);
            cs.setTime(2, candleTime);

            cs.execute();

            System.out.println("✅ sp_wrapper_ST_1_Condition_5_D_Mark_Completion_Status | "
                    + tradeDate + " " + candleTime + " | " );
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void ST_1_Condition_5_F_Partial_Completion_Status(Date tradeDate, Time candleTime) {

        String sql = "CALL sp_wrapper_ST_1_Condition_5_F_Partial_Completion_Status(?, ?)";

        try (Connection conn = dataSource.getConnection();
             CallableStatement cs = conn.prepareCall(sql)) {

            cs.setDate(1, tradeDate);
            cs.setTime(2, candleTime);

            cs.execute();

            System.out.println("✅ sp_wrapper_ST_1_Condition_5_F_Partial_Completion_Status | "
                    + tradeDate + " " + candleTime + " | " );
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void execute_all_technical_indicators(Date tradeDate, Time candleTime) {

        String sql = "CALL sp_wrapper_execute_all_technical_indicators(?, ?)";

        try (Connection conn = dataSource.getConnection();
             CallableStatement cs = conn.prepareCall(sql)) {

            cs.setDate(1, tradeDate);
            cs.setTime(2, candleTime);

            cs.execute();

            System.out.println("✅ sp_wrapper_execute_all_technical_indicators | "
                    + tradeDate + " " + candleTime + " | " );
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void update_Supertrnd_Values_For_Stocks_Passed_All_Filter_Conditions(Date tradeDate, Time candleTime) {

        String sql = "CALL sp_wrapper_update_supertrnd_values_for_stocks_passed_all_filter(?, ?)";

        try (Connection conn = dataSource.getConnection();
             CallableStatement cs = conn.prepareCall(sql)) {

            cs.setDate(1, tradeDate);
            cs.setTime(2, candleTime);

            cs.execute();

            System.out.println("✅ sp_wrapper_ST_1_Sell_Trade_Condition_4_And_5_Post_For_Supertrnd | "
                    + tradeDate + " " + candleTime );
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

//    public void callAllStoredProcedure(LocalDateTime currentCandleSlot) {
    public void callAllStoredProcedure(Date tradeDate, Time candleTime) {

//        Date tradeDate  = Date.valueOf(currentCandleSlot.toLocalDate());
//        Time candleTime  = Time.valueOf(currentCandleSlot.toLocalTime());

        try {
            // Strictly do not change below sequence of SP execution
            // TODO - Add Steps details along with logic and table name for easy understanding

            // Step 1 :
            //This is precondition before starting actual validation
            // After getting 5 min candle data from vendor ,
            // calling 3 SP's currently - update date 24 Jan 26
            //1. sp_wrapper_update_buy_and_sell_fvg_for_slot
            //2. sp_wrapper_update_macd_26_12_9
            //3. sp_wrapper_update_supertrnd_values_of_master_candle_table
            this.execute_all_technical_indicators(tradeDate,candleTime);
            //            this.update_buy_and_sell_fvg_for_slot(tradeDate,candleTime);
            //            this.update_macd_26_12_9(tradeDate,candleTime);
            //            this.update_atr_14(tradeDate,candleTime);
            //            this.update_atr_regime(tradeDate,candleTime);
            //            this.update_aggregated_volume(tradeDate,candleTime);

            // Step 2 :
            // In This, we are stopping time slot for which price has closed above their buy FVG block for "condition_2,condition_3,condition_4"
            // TODO : need to update sp to check cndt_validation_status as 'partial completed ' along with 'continue'
            // as we added 'condition_5' in validation
            this.ST_1_Sell_Trade_Condition_Common_Failed_Of_iFVG(tradeDate,candleTime, "condition_2,condition_3,condition_4,condition_5");

            // Step 3 :
            this.ST_1_Condition_5_B_Price_Closed_Below_Sell_FVG(tradeDate,candleTime, "condition_5");
            this.ST_1_Condition_5_C_Price_Closed_Below_Buy_FVG(tradeDate,candleTime,"condition_5");
            this.ST_1_Condition_5_F_Partial_Completion_Status(tradeDate,candleTime);

            this.ST_1_Condition_5_B_Price_Closed_Below_Sell_FVG(tradeDate,candleTime, "condition_4");
            this.ST_1_Condition_5_C_Price_Closed_Below_Buy_FVG(tradeDate,candleTime,"condition_4");

            this.ST_1_Condition_5_D_Mark_Completion_Status(tradeDate,candleTime);

            // Step 3 :
            // In this, validation for condition 4 , Retesting_Of_iFVG_Block
            // where is price high is >= buy FVG
            this.ST_1_Sell_Trade_Condition_4_Retesting_Of_iFVG_Block(tradeDate,candleTime);
            this.ST_1_Sell_Trade_Condition_4_B_verify_sell_FVG_exist(tradeDate,candleTime);
            this.ST_1_Sell_Trade_Condition_4_C_verify_buy_FVG_exist(tradeDate,candleTime);

            // Step 4 :
            // In this, we are starting last condition first , executing condition 5
            this.ST_1_Sell_Trade_Condition_5_MACD_Histo_Validation(tradeDate,candleTime);
            this.ST_1_Condition_5_B_Price_Closed_Below_Sell_FVG(tradeDate,candleTime, "condition_5");
            this.ST_1_Condition_5_C_Price_Closed_Below_Buy_FVG(tradeDate,candleTime,"condition_5");
            this.ST_1_Condition_5_F_Partial_Completion_Status(tradeDate,candleTime);

            //as of now not using ATR and volume , as it is not giving right signal hence commenting out below function
            //this.ST_1_update_trade_rating_for_condition_5_stocks(tradeDate,candleTime);

            //Step 5 :
            // In this, calculation supertrend for completed time slot , selection slot with 'condition_5' and status is 'completed'
            // so in final data, we can segregate received alert stocks on basis of supertrend up and down
            // Not required now as we are updating data directly into master_candle table
            // update date : 24 Jan 26
//            this.update_Supertrnd_Values_For_Stocks_Passed_All_Filter_Conditions(tradeDate,candleTime);

            //Step 6 :
            //In this, validation for condition 3 , Price_Closing_Below_SMA
            this.ST_1_Sell_Trade_Condition_3_Price_Closing_Below_SMA(tradeDate,candleTime);

            //Step 7 :
            //In this, validation for condition 2 , iFVG_Formation
            this.ST_1_Sell_Trade_Condition_2_iFVG_Formation(tradeDate,candleTime);

            // step 8 :
            //In this, validation for condition 1 , Buy_FVG
            this.ST_1_Sell_Trade_Condition_1_Filter_Buy_FVG(tradeDate,candleTime);

            // Update
//            tbl_Cndle_upda_status.update_All_SP_Execution_Completion_Time_for_slot(tradeDate.toLocalDate(), candleTime.toLocalTime());


        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void call_SP_to_update_Tech_Indi_Values_of_master_candle_table_for_a_day(Date tradeDate, Time candleTime) {

        try {

            // Step 1 :
            //This is precondition before starting actual validation
            // After getting 5 min candle data from vendor ,
            // Calculate technical indicator values for sma_12, ema 12 etc and update th master_candle table
//            this.update_macd_26_12_9(tradeDate,candleTime);
//            this.update_atr_14(tradeDate,candleTime);
//            this.update_atr_regime(tradeDate,candleTime);
//            this.update_aggregated_volume(tradeDate,candleTime);
            this.execute_all_technical_indicators(tradeDate,candleTime);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
