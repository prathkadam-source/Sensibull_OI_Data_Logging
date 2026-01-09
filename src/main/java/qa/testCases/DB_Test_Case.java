package qa.testCases;

import qa.base.BaseTest;
import qa.commonfuctions.Constants;
import qa.commonfuctions.FileAndFolderFunctions;
import qa.commonfuctions.NewTabsSetUp;
import qa.database.Candle;
import qa.database.CandleInserter;
import qa.database.StrategyStoredProcedureCaller;
import qa.database.database_fuctions;
import qa.pages.AlertPage;
import qa.pages.LoginPage;
import qa.pages.WatchlistPage;
import qa.utils.ReportUtil;
import qa.websocket.CandleWebSocketClient;

import javax.sql.DataSource;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.List;

import java.time.LocalDate;
import java.time.LocalTime;

public class DB_Test_Case extends BaseTest {

    private qa.database.CandleInserter CandleInserter;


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
            // 1️⃣ Create Database Connection Pool (HikariCP)
            DataSource dataSource = database_fuctions.getDataSource();
            System.out.println("Database connection pool initialized");

            // 2️⃣ Create Candle Inserter (DB Writer)
            CandleInserter inserter = new CandleInserter(dataSource);
            System.out.println("CandleInserter initialized");

            StrategyStoredProcedureCaller strategyCaller = new StrategyStoredProcedureCaller(dataSource);
            System.out.println("StrategyStoredProcedureCaller initialized");

            CandleWebSocketClient client = new CandleWebSocketClient(inserter, strategyCaller);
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
