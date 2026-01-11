package qa.database;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.CallableStatement;
import java.sql.Time;
import java.sql.Date;

public class StrategyStoredProcedureCaller {
    private final DataSource dataSource;

    public StrategyStoredProcedureCaller(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public void updateSMA9(Date tradeDate, Time candleTime, String exe_Priority) {

        String sql = "CALL sp_wrapper_update_sma_9(?, ?, ?)";

        try (Connection conn = dataSource.getConnection();
             CallableStatement cs = conn.prepareCall(sql)) {

            cs.setDate(1, tradeDate);
            cs.setTime(2, candleTime);
            cs.setString(3, exe_Priority); // ✅ SET PRIORITY

            cs.execute();

            System.out.println("✅ SMA-9 updated | Priority=" + exe_Priority
                    + " | " + tradeDate + " " + candleTime);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void ST_1_Sell_Trade_Condition_1_Filter_Buy_FVG(Date tradeDate, Time candleTime, String exe_Priority) {

        String sql = "CALL sp_wrapper_ST_1_Sell_Trade_Condition_1_Filter_Buy_FVG(?, ?, ?)";

        try (Connection conn = dataSource.getConnection();
             CallableStatement cs = conn.prepareCall(sql)) {

            cs.setDate(1, tradeDate);
            cs.setTime(2, candleTime);
            cs.setString(3, exe_Priority); // ✅ SET PRIORITY

            cs.execute();

            System.out.println("✅ sp_wrapper_ST_1_Sell_Trade_Condition_1_Filter_Buy_FVG | Priority=" + exe_Priority
                    + " | " + tradeDate + " " + candleTime);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}
