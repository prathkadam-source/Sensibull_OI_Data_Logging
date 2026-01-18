package qa.testCases;

import qa.base.BaseTest;
import qa.commonfuctions.Constants;
import qa.database.*;
import qa.utils.ReportUtil;
import qa.websocket.CandleWebSocketClient;
import javax.sql.DataSource;
import java.sql.Date;
import java.sql.Time;
import java.time.LocalDateTime;

import static qa.database.TrueDataFileLoader.uploadFileData;

public class DB_Test_Case extends BaseTest {

    public SQL_Query_5min_Batch_CandleInserter CandleInserter;


    // Sell_Trades_From_Retested_iFVG_Strategy
    public void Set_DB_Conncetion_And_Insert_A_data() throws InterruptedException {

        ReportUtil.report( true, "INFO", "-- Test case 1 -- Starting -- Sell_Trades_From_Retested_iFVG_Strategy",  "");

        try {

            Step_1_Set_DB_Conncetion_And_Insert_A_data();


        }catch (Exception e) {

            System.out.println("Test case 1 Sell_Trades_From_Retested_iFVG_Strategy: " + e.getMessage());
            ReportUtil.report( false, "FAIL", "Test case 1 Sell_Trades_From_Retested_iFVG_Strategy, ",  e.getMessage());
        }

        ReportUtil.report( true, "INFO", "-- Test case 1 -- Ending -- Sell_Trades_From_Retested_iFVG_Strategy",  "");

    }

    public void Step_1_Set_DB_Conncetion_And_Insert_A_data() throws InterruptedException {

        ReportUtil.report(true, "INFO", "-- Step 1 -- Starting -- Step_1_Checking_ST1_CONDITION_1_Alerts", "");

        System.out.println("Starting Market Data Application...");

        try {
//            uploadFileData();
            // 1️⃣ Create Database Connection Pool (HikariCP)
            DataSource dataSource = database_fuctions.getDataSource();
            System.out.println("Database connection pool initialized");

            // 🔥 CREATE DAILY PARTITIONS (SAFE TO CALL EVERY START)
            DailyPartitionInitializer.createTodayPartitions(dataSource);
            System.out.println("Daily partitions verified/created");

            // 2️⃣ Create Candle Inserter (DB Writer)
            SQL_Query_5min_Batch_CandleInserter inserter = new SQL_Query_5min_Batch_CandleInserter(dataSource);
            System.out.println("CandleInserter initialized");

            // 2️⃣ Create Candle Inserter (DB Writer)
            SQL_Query_Update_5min_Candle_data_updation_Status updator = new SQL_Query_Update_5min_Candle_data_updation_Status(dataSource);
            System.out.println("CandleInserter initialized");

            StrategyStoredProcedureCaller strategyCaller = new StrategyStoredProcedureCaller(dataSource);
            System.out.println("StrategyStoredProcedureCaller initialized");

//            LocalDateTime testcurrentCandleSlot = LocalDateTime.parse("2026-01-16T14:15:00");
//            updator.upsertStatus(testcurrentCandleSlot.toLocalDate(), testcurrentCandleSlot.toLocalTime(), Constants.DB_UPDATION_STATUS_COMPLETED);
//            LocalDateTime testcurrentCandleSlot = LocalDateTime.parse("2026-01-09T13:40:00");

//            strategyCaller.updateSMA9(Date.valueOf(testcurrentCandleSlot.toLocalDate()),
//                    Time.valueOf(testcurrentCandleSlot.toLocalTime()),
//                    Constants.DB_SP_EXECUTION_PRIORITY_TEXT_HIGH);

//            strategyCaller.ST_1_Sell_Trade_Condition_1_Filter_Buy_FVG(
//                    Date.valueOf(testcurrentCandleSlot.toLocalDate()),
//                    Time.valueOf(testcurrentCandleSlot.toLocalTime()),
//                    Constants.DB_SP_EXECUTION_PRIORITY_TEXT_HIGH);


//            CandleWebSocketClient client = new CandleWebSocketClient(inserter, updator, strategyCaller);
            CandleWebSocketClient client = new CandleWebSocketClient(inserter, strategyCaller);
//            CandleWebSocketClient client = new CandleWebSocketClient(inserter);
            client.connect();
            Thread.currentThread().join();

//            Thread.currentThread().join();

            // 5️⃣ Graceful Shutdown Hook
//            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
//                System.out.println("Shutting down application...");
//
//                try {
//                    if (webSocketClient != null && webSocketClient.isOpen()) {
//                        webSocketClient.close();
//                        System.out.println("WebSocket closed");
//                    }
//                } catch (Exception e) {
//                    e.printStackTrace();
//                }
//
//                database_fuctions.shutdown();
//                System.out.println("Database pool closed");
//            }));

        } catch (Exception e) {
            e.printStackTrace();
        }

        ReportUtil.report(true, "INFO", "-- Step 1 -- Ending -- Step_1_Checking_ST1_CONDITION_1_Alerts", "");
    }


}
