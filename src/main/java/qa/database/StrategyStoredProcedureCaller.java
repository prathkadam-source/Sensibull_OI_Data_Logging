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

    public void call5MinStrategy(Date tradeDate, Time candleTime) {
        String sql = "CALL calculate_5min_strategy(?, ?)";

        try (Connection conn = dataSource.getConnection();
             CallableStatement cs = conn.prepareCall(sql)) {

            cs.setDate(1, tradeDate);
            cs.setTime(2, candleTime);
            cs.execute();

            System.out.println("⚙️ Strategy executed for "
                    + tradeDate + " " + candleTime);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
