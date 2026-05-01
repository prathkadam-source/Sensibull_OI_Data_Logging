package qa.testCases;

import qa.base.BaseTest;
import qa.commonfuctions.Constants;
import qa.database.*;
//import qa.technicalIndicators.Ta4j_Lib_Inbuild_Tech_Indicator;
import qa.utils.ReportUtil;
import qa.websocket.CandleWebSocketClient;
import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.Date;
import java.sql.Time;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.Month;
import java.util.List;

import static qa.database.TrueDataFileLoader.uploadFileData;
import static qa.truedata.TrueData_Data_From_REST_API_And_Direct_Streaming_To_DB.downloadAndUpload;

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
            //Old Function to upload stock text file data of 5 min candle into Database, keeping it for reference purpose
            // uploadFileData();

            //New Function : To download stock data from rst api and upload it to DB
//            downloadAndUpload(
//                    "260116T09:15:00",
//                    "260116T15:40:00"
//            );

            // 1️⃣ Create Database Connection Pool (HikariCP)
            DataSource dataSource = database_fuctions.getDataSource();
            System.out.println("Database connection pool initialized");

            // pre-condition 1
            PreviousTradeDateInitializer.verifyAndFix(dataSource);
//            System.out.println("Previous Trade Date Initialization completed");

            // pre-conditions -2
            // 🔥 CREATE DAILY PARTITIONS (SAFE TO CALL EVERY START)
            DailyPartitionInitializer.createTodayPartitions(dataSource);
            System.out.println("Daily partitions verified/created");

            StrategyStoredProcedureCaller strategyCaller = new StrategyStoredProcedureCaller(dataSource);
            System.out.println("StrategyStoredProcedureCaller initialized");

            // 2️⃣ Create Candle Inserter (DB Writer)
            SQL_Query_5min_Batch_CandleInserter inserter = new SQL_Query_5min_Batch_CandleInserter(dataSource);
            System.out.println("CandleInserter initialized");

            // 🔥 SEED 5-MIN CANDLE SLOTS (SAFE TO CALL EVERY START)
            table_candle_updation_status_queries seeder =
                    new table_candle_updation_status_queries(dataSource, strategyCaller,inserter);
            seeder.upsertTodayCandleSlots();
            System.out.println("Candle updation slots seeded for table candle_updation_status");


            //Testing MACD histogram value
//            LocalTime candleStartTime = LocalTime.parse(prop.getProperty("Candle_Start_Time"));
//            LocalTime candleEndTime   = LocalTime.parse(prop.getProperty("Candle_End_Time"));
//            LocalDate tradeDate = LocalDate.of(2026, 1, 28);
//
//            List<LocalTime> candleTimes = seeder.generate5MinCandles(candleStartTime, candleEndTime);
//
//            for (LocalTime candleTime : candleTimes) {
//                strategyCaller.call_SP_to_update_Tech_Indi_Values_of_master_candle_table_for_a_day
//                        (Date.valueOf(tradeDate), Time.valueOf(candleTime));
//            }
//            Testing MACD histogram value
//            MasterCandleRepository masterRepo = new MasterCandleRepository();
//            Ta4j_Lib_Inbuild_Tech_Indicator macdIndicator = new Ta4j_Lib_Inbuild_Tech_Indicator(masterRepo);
//
//            try (Connection conn = dataSource.getConnection()) {
//
//                java.sql.Date tradeDate = java.sql.Date.valueOf(LocalDate.parse("2026-01-28"));
//                java.sql.Time candleTime = java.sql.Time.valueOf(LocalTime.parse("12:50:00"));
//
//                macdIndicator.MacdCalculatorForHistogram(conn,tradeDate,candleTime);
//
//            } catch (Exception e) {
//                e.printStackTrace();
//            }

            // Used for testing , to be removed later
//            seeder.checkNullStatusAndTriggerDownload();
//            seeder.update_Candle_Updation_Status(LocalDate.parse("2026-01-18"),
//                    LocalTime.parse("09:15:00"), Constants.DB_UPDATION_STATUS_COMPLETED);
//            seeder.update_All_SP_Execution_Completion_Time_for_slot(LocalDate.parse("2026-01-18"),
//                    LocalTime.parse("09:15:00"));


            // Update data for back dates
//            LocalDate startDate = LocalDate.of(2025, 10, 1);
//            LocalDate endDate   = LocalDate.of(2025, 12, 31);
//            LocalDate startDate = LocalDate.of(2026, 4, 2);
//            LocalDate endDate   = LocalDate.of(2026, 4, 6);
////            LocalDate startDate = LocalDate.of(2025, 12, 1);
////            LocalDate endDate   = LocalDate.of(2025, 12, 31);
//            // Step 1: Fix previous trade date mapping
//            PreviousTradeDateInitializer.verifyAndFixRange(dataSource, startDate, endDate);
//
//            // Step 2: RESET INDICATORS (🔥 IMPORTANT)
//            // 5 MIN TABLE, 15 MIN TABLE
////            IndicatorResetService.resetIndicators(dataSource,startDate,endDate,CandleTableConstants.CandleTable.M5.getTable());
////            IndicatorResetService.resetIndicators(dataSource,startDate,endDate,CandleTableConstants.CandleTable.M15.getTable());
////            IndicatorResetService.resetIndicators(dataSource,startDate,endDate,CandleTableConstants.CandleTable.H1.getTable());
//
//            // Step 3: BACKFILL
//            seeder.backfillDataAndRecomputeIndicators(startDate, endDate);


//            LocalDateTime testcurrentCandleSlot = LocalDateTime.parse("2026-01-19T12:30:00");
//            strategyCaller.ST_1_Sell_Trade_Condition_Common_Failed_Of_iFVG(Date.valueOf(testcurrentCandleSlot.toLocalDate()),
//                    Time.valueOf(testcurrentCandleSlot.toLocalTime()), "condition_2,condition_3,condition_4");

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

            // Code to upsert previous trading date table
//            LocalDate startDate = LocalDate.of(2025, Month.DECEMBER, 1);
//            LocalDate endDate   = LocalDate.of(2026, Month.FEBRUARY, 6);
//
//            for (LocalDate d = startDate; !d.isAfter(endDate); d = d.plusDays(1)) {
//                try {
//                    PreviousTradeDateInitializer.verifyAndFix(dataSource, d);
//                } catch (Exception e) {
//                    System.err.println(
//                            "Failed to process previous trade date for: " + d
//                    );
//                    e.printStackTrace();
//                }
//            }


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
