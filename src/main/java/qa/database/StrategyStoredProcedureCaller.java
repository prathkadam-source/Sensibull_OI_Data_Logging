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

    public StrategyStoredProcedureCaller(DataSource dataSource) {
        this.dataSource = dataSource;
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
                    + " | " + tradeDate + " " + candleTime);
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

    public void ST_1_Sell_Trade_Condition_4_Retesting_Of_iFVG_Block(Date tradeDate, Time candleTime,String macd_filter_conditions) {

        String sql = "CALL sp_wrapper_ST_1_Sell_Trade_Condition_4_Retesting_Of_iFVG_Block(?, ?, ?)";

        try (Connection conn = dataSource.getConnection();
             CallableStatement cs = conn.prepareCall(sql)) {

            cs.setDate(1, tradeDate);
            cs.setTime(2, candleTime);
            cs.setString(3, macd_filter_conditions);

            cs.execute();

            System.out.println("✅ sp_wrapper_ST_1_Sell_Trade_Condition_4_Retesting_Of_iFVG_Block | "
                    + tradeDate + " " + candleTime + " | " + macd_filter_conditions);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void ST_1_Sell_Trade_Condition_4_And_5_MACD_Histo_Validation(Date tradeDate, Time candleTime,String macd_filter_conditions) {

        String sql = "CALL sp_wrapper_ST_1_Sell_Trade_Condition_5_MACD_Hist_Validation(?, ?, ?)";

        try (Connection conn = dataSource.getConnection();
             CallableStatement cs = conn.prepareCall(sql)) {

            cs.setDate(1, tradeDate);
            cs.setTime(2, candleTime);
            cs.setString(3, macd_filter_conditions);

            cs.execute();

            System.out.println("✅ sp_wrapper_ST_1_Sell_Trade_Condition_5_MACD_Hist_Validation | "
                    + tradeDate + " " + candleTime + " | " + macd_filter_conditions);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void ST_1_Sell_Trade_Condition_4_And_5_Post_For_Supertrnd(Date tradeDate, Time candleTime) {

        String sql = "CALL sp_wrapper_ST_1_Sell_Trade_Condition_4_And_5_Post_For_Supertrnd(?, ?, ?)";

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

    public void callAllStoredProcedure(LocalDateTime currentCandleSlot) {

        Date tradeDate  = Date.valueOf(currentCandleSlot.toLocalDate());
        Time candleTime  = Time.valueOf(currentCandleSlot.toLocalTime());

        try {
            // Strictly do not change below sequence of SP execution
            // TODO - Add Steps details andong with logic and table name for easy understanding

            // Step 1
            this.ST_1_Sell_Trade_Condition_4_And_5_MACD_Histo_Validation(tradeDate,candleTime, "condition_5");

            // Step 2
            this.ST_1_Sell_Trade_Condition_Common_Failed_Of_iFVG(tradeDate,candleTime, "condition_2,condition_3,condition_4");

            // Step 3
            this.ST_1_Sell_Trade_Condition_4_And_5_Post_For_Supertrnd(tradeDate,candleTime);

            //Step 4
            this.ST_1_Sell_Trade_Condition_4_Retesting_Of_iFVG_Block(tradeDate,candleTime, "condition_4");

            // Step 5
            this.updateSMA12(tradeDate,candleTime);

            //Step 6
            this.ST_1_Sell_Trade_Condition_3_Price_Closing_Below_SMA(tradeDate,candleTime);

            //Step 7
            this.ST_1_Sell_Trade_Condition_2_iFVG_Formation(tradeDate,candleTime);

            // step 8
            this.ST_1_Sell_Trade_Condition_1_Filter_Buy_FVG(tradeDate,candleTime);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
