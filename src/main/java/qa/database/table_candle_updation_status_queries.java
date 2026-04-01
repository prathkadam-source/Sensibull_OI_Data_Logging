package qa.database;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.time.LocalDate;
import java.time.LocalTime;
import javax.sql.DataSource;
import java.sql.*;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static qa.truedata.TrueData_Data_From_REST_API_And_Direct_Streaming_To_DB.downloadAndUpload;
import static qa.base.BaseTest.prop;


public class table_candle_updation_status_queries {

    public DataSource dataSource;

    private StrategyStoredProcedureCaller strategyCaller;

    private SQL_Query_5min_Batch_CandleInserter inserter;

    public table_candle_updation_status_queries(
            DataSource dataSource,
            StrategyStoredProcedureCaller strategyCaller,
            SQL_Query_5min_Batch_CandleInserter inserter
    ) {
        this.dataSource = dataSource;
        this.strategyCaller = strategyCaller;
        this.inserter = inserter;
    }

    // Hard coding the candle end time as 15:30 so we get last candle of the day of 15:25 , after that no data is required
    LocalTime candleStartTime = LocalTime.parse(prop.getProperty("Candle_Start_Time"));
    LocalTime candleEndTime   = LocalTime.parse(prop.getProperty("Candle_End_Time"));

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

    private static final String CHECK_NULL_STATUS_SQL =
            "SELECT " +
                    "    COUNT(*) AS null_status_count, " +
                    "    STRING_AGG(candle_time::text, ', ' ORDER BY candle_time) AS candle_times " +
                    "FROM candle_updation_status " +
                    "WHERE data_updation_status IS NULL " +
                    "  AND trade_date = CURRENT_DATE";

    /**
     * Call this AFTER partition creation
     */
    public void upsertTodayCandleSlots() throws SQLException {

        LocalDate tradeDate = LocalDate.now();

        List<LocalTime> candleTimes = generate5MinCandles(
                LocalTime.of(9, 15),
                // Todo: create a final variable in base class file
                LocalTime.of(15, 25)  // As we get last 5 min candle of 15:25 for a day @15:30:05 time, hence this should not be changed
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
        }
    }

    public void checkNullStatusAndTriggerDownload() {

        LocalDate tradeDate = LocalDate.now();

        List<LocalTime> candleTimes = generate5MinCandles(candleStartTime, candleEndTime);

//        List<LocalTime> candleTimes = generate5MinCandles(
//                LocalTime.of(9, 15),
//                LocalTime.of(15, 30)
//        );

        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(CHECK_NULL_STATUS_SQL);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {

                int nullStatusCount = rs.getInt("null_status_count");
                String nullcandleTimes = rs.getString("candle_times");

                System.out.println("🔍 Null Status Count = " + nullStatusCount);

                if (nullStatusCount > 0) {

                    System.out.println("⚠ Missing candle data for times: " + nullcandleTimes);

                    // Build start & end time
//                    String startTime = buildDateTimeString(candleStartTime.toString());
//                    String endTime   = buildDateTimeString(candleEndTime.toString());

                    String startTime = buildDateTimeString(tradeDate,"09:15:00");
                    String endTime   = buildDateTimeString(tradeDate,"15:30:00");

                    System.out.println("🚀 Triggering downloadAndUpload");
                    System.out.println("StartTime = " + startTime);
                    System.out.println("EndTime   = " + endTime);

                    // 🔒 HARD BLOCK until download fully finishes
                    // Issue was , stock data was downloading, and we are starting the stored procedures
//                    downloadAndUploadBlocking(tradeDate, startTime, endTime);

                    // 🧹 Remove dirty 15:30 candle if exists in master_candle table
                    inserter.cleanup1530Candle(tradeDate);

                    System.out.println("✅ downloadAndUpload COMPLETED");

                    // 🔥 HARD RESET: delete today's strategy_1_sell_trades partition table
                    // TODO create new class file for strategy_1_sell_trades table queries
                    inserter.delete_Strategy_1_sell_trades_Partition_Date(tradeDate);

                    // 4️⃣ Run SPs candle-wise
                    int candleCounter = 0;
                    for (LocalTime candleTime : candleTimes) {

                        strategyCaller.callAllStoredProcedure(
                                Date.valueOf(tradeDate),
                                Time.valueOf(candleTime)
                        );

                        candleCounter++;

                        // 🧊 Optional micro cool-down every 25 candles
                        if (candleCounter % 15 == 0) {
                            try {
                                Thread.sleep(3000); // 2000 ms
                            } catch (InterruptedException ie) {
                                Thread.currentThread().interrupt();
                                throw new RuntimeException("Backfill interrupted", ie);
                            }
                        }
                    }

                    System.out.println("🏁 Indicator recomputation completed for " + tradeDate);

                    // 🧊🧊 BIG cool-down after one full trading day
                    try {
                        System.out.println("🧊 Cooling down JVM & DB after " + tradeDate);
                        System.gc();              // hint GC (ok for batch jobs)
                        Thread.sleep(7000);       // 5 seconds (tune if needed)
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        throw new RuntimeException("Backfill interrupted during cooldown", ie);
                    }
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Having issue in below function as downloading is still in progress, and we are starting the validation
    // hence validation is not proper as data is not completely downloaded
    // hence commenting out the function

//    public void downloadAndUploadBlocking(String startTime, String endTime) throws Exception {
//
//        ExecutorService executor = Executors.newSingleThreadExecutor();
//
//        Future<?> future = executor.submit(() -> {
//            try {
//                downloadAndUpload(startTime, endTime);
//            } catch (Exception e) {
//                throw new RuntimeException(e);
//            }
//        });
//
//        // ⛔ BLOCK until fully complete
//        future.get();
//
//        executor.shutdown();
//    }

     //This function is used to download data form backdates and process it to give stocks alerts for those days

    public void downloadAndUploadBlocking( LocalDate tradeDate,String startTime, String endTime) throws Exception {

        System.out.println("⬇ Starting downloadAndUpload (BLOCKING)");

        // 🔒 This MUST NOT return until all streaming is done
        downloadAndUpload(startTime, endTime);

        // ✅ Mark DB status AFTER download is 100% done
        markAllCandleSlotsCompleted(tradeDate);

        System.out.println("✅ downloadAndUpload FULLY COMPLETED");
    }

    public void markAllCandleSlotsCompleted(LocalDate tradeDate) {

        String sql =
                "UPDATE candle_updation_status " +
                        "SET data_updation_status = 'completed', " +
                        "    data_updation_time_for_slot = CURRENT_TIME " +
                        "WHERE trade_date = ? " +
                        "AND data_updation_status IS NULL";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setDate(1, Date.valueOf(tradeDate));
            int updated = ps.executeUpdate();

            System.out.println("✅ Marked " + updated + " candle slots as COMPLETED");

        } catch (Exception e) {
            throw new RuntimeException("Failed to mark candle slots completed", e);
        }
    }

    // this function exhauisted the ram and commented out
//    public void backfillDataAndRecomputeIndicators( LocalDate startDate,LocalDate endDate) throws Exception {
//
//        List<LocalTime> candleTimes = generate5MinCandles(
//                LocalTime.of(9, 15),
//                LocalTime.of(15, 30)
//        );
//
//        for (LocalDate tradeDate = startDate;
//             !tradeDate.isAfter(endDate);
//             tradeDate = tradeDate.plusDays(1)) {
//
//            // 🚫 Skip weekends
//            if (tradeDate.getDayOfWeek().getValue() >= 6) {
//                System.out.println("⏭ Skipping weekend: " + tradeDate);
//                continue;
//            }
//
//            System.out.println("\n📅 Processing trade date: " + tradeDate);
//
//            // 1️⃣ Create partitions for this trade date
//            DailyPartitionInitializer.createPartitionsForDate(
//                    dataSource,
//                    tradeDate
//            );
//
//            // 2️⃣ Download data DAY-BY-DAY
//            String startTime = buildDateTimeString(tradeDate, "09:15:00");
//            String endTime   = buildDateTimeString(tradeDate, "15:40:00");
//
//            System.out.println("⬇ Downloading data from TrueData");
//            downloadAndUploadBlocking(startDate,startTime, endTime);
//            System.out.println("✅ Download completed");
//
//            // 3️⃣ Only proceed if data exists
//            if (!isMasterCandleDataPresent(tradeDate)) {
//                System.out.println("⚠ No data in master_candle for " + tradeDate +
//                        ", skipping indicator computation");
//                continue;
//            }
//
//            // 4️⃣ Run all indicators SPs
//            for (LocalTime candleTime : candleTimes) {
//                strategyCaller.callAllStoredProcedure(
//                        Date.valueOf(tradeDate),
//                        Time.valueOf(candleTime)
//                );
//            }
//
//            System.out.println("🏁 Indicator recomputation completed for " + tradeDate);
//        }
//    }

    public void backfillDataAndRecomputeIndicators(LocalDate startDate,LocalDate endDate) throws Exception {

        List<LocalTime> candleTimes = generate5MinCandles(candleStartTime, candleEndTime);

        for (LocalDate tradeDate = startDate;
             !tradeDate.isAfter(endDate);
             tradeDate = tradeDate.plusDays(1)) {

            // 🚫 Skip weekends
//            if (tradeDate.getDayOfWeek().getValue() >= 6) {
//                System.out.println("⏭ Skipping weekend: " + tradeDate);
//                continue;
//            }

            // 🔥 HARD RESET: delete today's strategy_1_sell_trades partition table
            // TODO create new class file for strategy_1_sell_trades table queries
//            inserter.delete_Strategy_1_sell_trades_Partition_Date(tradeDate);

            // 1️⃣ Create partitions
            DailyPartitionInitializer.createPartitionsForDate(
                    dataSource,
                    tradeDate
            );

            // 2️⃣ Download data
//            String startTime = buildDateTimeString(candleStartTime.toString());
//            String endTime   = buildDateTimeString(candleEndTime.toString());

            String startTime = buildDateTimeString(tradeDate,"09:15:00");
            String endTime   = buildDateTimeString(tradeDate,"15:30:00");

//            // Download file
//            System.out.println("⬇ Downloading data from TrueData");
//            downloadAndUploadBlocking(tradeDate, startTime, endTime);
//            System.out.println("✅ Download completed");

            // 🧹 Remove dirty 15:30 candle if exists in master_candle table
            inserter.cleanup1530Candle(tradeDate);

            System.out.println("✅ downloadAndUpload COMPLETED");



            // 3️⃣ Check data
            if (!isMasterCandleDataPresent(tradeDate)) {
                System.out.println("⚠ No data in master_candle for " + tradeDate +
                        ", skipping indicator computation");
                continue;
            }

            // 4️⃣ Run SPs candle-wise
            int candleCounter = 0;
            for (LocalTime candleTime : candleTimes) {

                strategyCaller.callAllStoredProcedure(
                        Date.valueOf(tradeDate),
                        Time.valueOf(candleTime)
                );


                candleCounter++;

                // 🧊 Optional micro cool-down every 25 candles
                if (candleCounter % 15 == 0) {
                    try {
                        Thread.sleep(3000); // 2000 ms
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        throw new RuntimeException("Backfill interrupted", ie);
                    }
                }
            }

            System.out.println("🏁 Indicator recomputation completed for " + tradeDate);

            // 🚦 DO NOT MOVE TO NEXT DATE UNTIL SMA-12 IS READY
//            waitUntilSma12ReadyOrFail(tradeDate);

            // 🧊🧊 BIG cool-down after one full trading day
            try {
                System.out.println("🧊 Cooling down JVM & DB after " + tradeDate);
                System.gc();              // hint GC (ok for batch jobs)
                Thread.sleep(7000);       // 5 seconds (tune if needed)
            } catch (InterruptedException ie) {
                Thread.currentThread().interrupt();
                throw new RuntimeException("Backfill interrupted during cooldown", ie);
            }
        }
    }

    private void waitUntilSma12ReadyOrFail(LocalDate tradeDate) throws Exception {

        final int MAX_WAIT_MINUTES = 10;      // smaller than live mode
        final int RETRY_INTERVAL_SECONDS = 30;

        int waitedSeconds = 0;
        int maxWaitSeconds = MAX_WAIT_MINUTES * 60;

        while (waitedSeconds < maxWaitSeconds) {

            if (!isSma12Missing(tradeDate)) {
                System.out.println("✅ SMA-12 verified for " + tradeDate);
                return; // ✅ SAFE TO MOVE TO NEXT DATE
            }

            System.out.println(
                    "⏳ SMA-12 still missing for " + tradeDate +
                            ". Retrying in " + RETRY_INTERVAL_SECONDS + " seconds..."
            );

            Thread.sleep(RETRY_INTERVAL_SECONDS * 1000L);
            waitedSeconds += RETRY_INTERVAL_SECONDS;
        }

        // ❌ HARD FAIL — DO NOT CONTINUE TO NEXT DATE
        throw new IllegalStateException(
                "❌ SMA-12 still missing after "
                        + MAX_WAIT_MINUTES + " minutes for trade date " + tradeDate
        );
    }


    private boolean isMasterCandleDataPresent(LocalDate tradeDate) {

        String sql =
                "SELECT 1 " +
                        "FROM master_candle " +
                        "WHERE trade_date = ? " +
                        "LIMIT 1";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setDate(1, Date.valueOf(tradeDate));

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    // =========================================================
    // HELPER: Builds "yyMMdd'T'HH:mm:ss"
    // Example: 260116T09:15:00
    // =========================================================
//    private String buildDateTimeString(String time) {
//
//        LocalDate today = LocalDate.now();
//        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyMMdd");
//
//        return today.format(dateFormatter) + "T" + time;
//    }

    private String buildDateTimeString(LocalDate date, String time) {

        DateTimeFormatter dateFormatter =
                DateTimeFormatter.ofPattern("yyMMdd");

        return date.format(dateFormatter) + "T" + time;
    }

    public boolean isSma12Missing(LocalDate tradeDate) throws SQLException {
        return !getNullSma12Count(tradeDate).isEmpty();
    }
    public Map<String, Integer> getNullSma12Count(
            LocalDate tradeDate
    ) throws SQLException {

        String sql =
                "SELECT stock_id, COUNT(*) AS null_sma_12_count " +
                        "FROM master_candle " +
                        "WHERE trade_date = ? " +
                        "  AND stock_id IN ('200000001', '200000004') " +
                        "  AND sma_12 IS NULL " +
                        "GROUP BY stock_id";

        Map<String, Integer> result = new HashMap<>();

        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setDate(1, Date.valueOf(tradeDate));

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.put(
                            rs.getString("stock_id"),
                            rs.getInt("null_sma_12_count")
                    );
                }
            }
        }

        return result;
    }

}
