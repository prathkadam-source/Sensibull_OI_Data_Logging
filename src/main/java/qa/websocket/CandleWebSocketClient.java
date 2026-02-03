package qa.websocket;

import org.json.JSONArray;
import org.json.JSONObject;
import qa.commonfuctions.Constants;
import qa.commonfuctions.SymbolConfigLoader;
import qa.commonfuctions.TelegramBotSender;
import qa.database.Candle;
import qa.database.SQL_Query_5min_Batch_CandleInserter;
import qa.database.table_candle_updation_status_queries;
import qa.database.StrategyStoredProcedureCaller;
//import qa.database.StrategyStoredProcedureCaller;
import java.sql.Date;
import java.sql.Time;
import java.time.*;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import java.net.URI;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

import javax.websocket.*;

import static qa.base.BaseTest.prop;
import static qa.database.database_fuctions.dataSource;
import static qa.database.database_fuctions.shutdown;

@ClientEndpoint
public class CandleWebSocketClient {

    private Session session;
    private table_candle_updation_status_queries seeder;
    private SQL_Query_5min_Batch_CandleInserter inserter;
    private StrategyStoredProcedureCaller strategyCaller;
//    private  SQL_Query_5min_Batch_CandleInserter inserter;
//
//    private StrategyStoredProcedureCaller strategyCaller = new StrategyStoredProcedureCaller(dataSource);

//    table_candle_updation_status_queries seeder =
//            new table_candle_updation_status_queries(dataSource, strategyCaller, inserter);
    //private table_candle_updation_status_queries updator;
//    private StrategyStoredProcedureCaller strategyCaller;
    public String currentTimeStamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS"));
    public static Map<String, Long> symbolMap =  SymbolConfigLoader.loadSymbolMap("config/Stocks_Symbol_And_Ids.properties");
    public static List<String> symbols = new ArrayList<>(symbolMap.keySet());
    public static final int EXPECTED_STOCK_COUNT = symbols.size();  // Currently it is 50 , later it will be 210 approx

    // Candle tracking
    private LocalDateTime currentCandleSlot = null;
    private AtomicInteger receivedCount = new AtomicInteger(0);

    // Buffers
    private static final Map<String, Candle> candleBuffer = new ConcurrentHashMap<>();

    // Executors
//    private ExecutorService dbExecutor = Executors.newSingleThreadExecutor(); // batch DB insert
//
//    private  ExecutorService strategyExecutor = Executors.newSingleThreadExecutor(); // SP execution

    //    private int receivedCount = 0;
    //to get sumbol id based on Stock symbol name
    //    Long symbolId = symbolMap.get("BEL");

    // <editor-fold desc="TrueData bar5min interruption detection">

    public enum FeedAlertType {
        FULL_SILENCE,     // no heartbeat + no bar
        BAR_DELAY         // heartbeat ok but bar missing
    }
//    private final EnumSet<FeedAlertType> activeAlerts = EnumSet.noneOf(FeedAlertType.class);
    private final Set<FeedAlertType> activeAlerts =  ConcurrentHashMap.newKeySet();
    private final AtomicLong lastAnyMessageAt = new AtomicLong(System.currentTimeMillis());
    private final AtomicLong lastBar5ReceivedAt = new AtomicLong(System.currentTimeMillis());
    // guards against race between scheduler & websocket thread
    private final Object alertLock = new Object();
    private final ScheduledExecutorService feedMonitor = Executors.newSingleThreadScheduledExecutor();
    private final AtomicBoolean barMonitoringStarted = new AtomicBoolean(false);
    private final AtomicBoolean reconnectInProgress = new AtomicBoolean(false);

    //    Defer Reconnect Instead of Skipping It
    private final AtomicBoolean reconnectDeferred = new AtomicBoolean(false);

    private final ExecutorService reconnectExecutor =
            Executors.newSingleThreadExecutor();

    // Backoff control
    private final AtomicInteger reconnectAttempts = new AtomicInteger(0);
    private static final int MAX_BACKOFF_SECONDS = 60;

    // </editor-fold>

    // <editor-fold desc="Start and End time execution flag">
//    private  AtomicBoolean tradingActive = new AtomicBoolean(Boolean.parseBoolean(prop.getProperty("Trading_Active", "true")));
    private  boolean enableStartTimeCheck = "true".equalsIgnoreCase(prop.getProperty("Start_Loop_At_Specific_Time", "false"));
    private  boolean enableEndTimeCheck = "true".equalsIgnoreCase(prop.getProperty("Break_For_Loop_After_15_31_PM", "false"));
    private  LocalTime startTime = LocalTime.parse(prop.getProperty("Start_Time", "09:15:25"));
    private  LocalTime endTime= LocalTime.parse(prop.getProperty("End_Time", "15:31:00"));
    // </editor-fold>
    private static LocalDate afterMarketJobDoneForDate = null;

    private final ScheduledExecutorService reconnectWatchdog =
            Executors.newSingleThreadScheduledExecutor();

    public CandleWebSocketClient(
            SQL_Query_5min_Batch_CandleInserter inserter,
            StrategyStoredProcedureCaller strategyCaller
    ) {
        this.inserter = inserter;
        this.strategyCaller = strategyCaller;

        this.seeder = new table_candle_updation_status_queries(
                dataSource,
                strategyCaller,
                inserter
        );
    }

    // <editor-fold desc="ON OPEN">
    // ===================== ON OPEN =====================

    @OnOpen
    public void onOpen(Session session) {

        this.session = session;

        String ts = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS"));

        System.out.println("[" + ts + "] ✅ Connected to TrueData WebSocket");

        // 🔓 Allow reconnects again
        reconnectInProgress.set(false);
        reconnectAttempts.set(0);

        // 🔁 Reset feed tracking state (VERY IMPORTANT)
        barMonitoringStarted.set(false);
        lastAnyMessageAt.set(System.currentTimeMillis());
        lastBar5ReceivedAt.set(System.currentTimeMillis());
        activeAlerts.clear();

        System.out.println("📊 Total symbols loaded: " + EXPECTED_STOCK_COUNT);

        // ------------------------------------------------
        // 📤 Subscribe symbols
        // ------------------------------------------------
        JSONObject addSymbolJson = new JSONObject();
        addSymbolJson.put("method", "addsymbol");
        addSymbolJson.put("symbols", symbols);

        session.getAsyncRemote().sendText(addSymbolJson.toString());
        System.out.println("📤 addSymbol sent");

        // ------------------------------------------------
        // 🩺 Feed health monitor (heartbeat + bar check)
        // ------------------------------------------------
        feedMonitor.scheduleAtFixedRate(
                this::checkFeedHealth,
                10,     // initial delay
                10,     // every 10 seconds
                TimeUnit.SECONDS
        );

        // ------------------------------------------------
        // 🚨 HARD RECONNECT WATCHDOG (cannot be blocked)
        // ------------------------------------------------
        reconnectWatchdog.scheduleAtFixedRate(() -> {

            long now = System.currentTimeMillis();

            if (barMonitoringStarted.get()
                    && now - lastAnyMessageAt.get() > 60_000
                    && !reconnectInProgress.get()) {

                String wts = LocalDateTime.now()
                        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS"));

                System.out.println(
                        "[" + wts + "] 🚨 Watchdog forcing reconnect (no data > 60s)"
                );

                reconnectWebSocketSafely("WATCHDOG_FORCE");
            }

        }, 30, 30, TimeUnit.SECONDS);

        // ------------------------------------------------
        // 🔄 Auto-backfill missed candles (after reconnect)
        // ------------------------------------------------
        //todo : need to work on below logic
//        try {
//            System.out.println("🔄 Checking & backfilling missed candles after reconnect");
//            seeder.checkNullStatusAndTriggerDownload();
//
//            TelegramBotSender.sendTelegramMessage(
//                    "🔄 TrueData reconnected.\n" +
//                            "Checking & backfilling missed candles."
//            );
//
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
    }

    // old function , need to be removed once new is working fine
//    public void onOpen(Session session) {
//        this.session = session;
//        System.out.println("✅ Connected to TrueData WebSocket");
//
//        // 🔓 Allow future reconnects
//        reconnectInProgress.set(false);
//
//        System.out.println("📊 Total symbols loaded: " + EXPECTED_STOCK_COUNT);
//
//        // Build JSON
//        JSONObject addSymbolJson = new JSONObject();
//        addSymbolJson.put("method", "addsymbol");
//        addSymbolJson.put("symbols", symbols);
//
//        // Send async (non-blocking)
//        session.getAsyncRemote().sendText(addSymbolJson.toString());
//        System.out.println("📤 addSymbol sent");
//
//        // To start health check function , to confirm true data send message or not
//        feedMonitor.scheduleAtFixedRate(
//                this::checkFeedHealth,
//                10,     // initial delay
//                10,     // repeat every 10 seconds
//                TimeUnit.SECONDS
//        );
//    }
    // </editor-fold>

    // <editor-fold desc="NEW ON MESSAGE">
    //    WHAT THIS VERSION GUARANTEES
    //    Ignore heartbeat	✅
    //    Start monitoring only after first bar	✅
    //    No alerts before first bar	✅
    //    Clear alerts only on real bar	✅
    //    Allow reconnect again after recovery	✅
    //    No alert spam	✅
    //    Thread-safe behavior	✅
    //    Works with reconnect logic	✅
    @OnMessage
    public void onMessage(String message) {

        System.out.println("📩 Message: " + message);

        try {
            // -----------------------------
            // 🚦 MASTER GATE
            // -----------------------------
            if (!canProcessNow()) {
                return;
            }

            // update last-seen timestamp for ANY message
            lastAnyMessageAt.set(System.currentTimeMillis());

            JSONObject json = new JSONObject(message);

            // ✅ Ignore heartbeat / non-candle messages
            if (!json.has("bar5min")) return;

            // ------------------------------------------------
            // 🟢 FIRST BAR ARRIVAL → ARM MONITORING (ONCE)
            // ------------------------------------------------
            if (barMonitoringStarted.compareAndSet(false, true)) {
                System.out.println("🟢 Bar monitoring started (first bar received)");
            }

            // ------------------------------------------------
            // ✅ REAL 5-MIN BAR RECEIVED
            // ------------------------------------------------
            lastBar5ReceivedAt.set(System.currentTimeMillis());

            // 🔓 Clear alerts & allow future reconnects
            // 🔓 RESET reconnect state on recovery
            reconnectAttempts.set(0);        // reset backoff counter
            activeAlerts.clear();            // clear FULL_SILENCE / BAR_DELAY
            reconnectInProgress.set(false);  // allow future reconnects

            // ------------------------------------------------
            // 📊 Parse candle
            // ------------------------------------------------

            JSONArray bar = json.getJSONArray("bar5min");

            long instrumentId = bar.getLong(0);
            LocalDateTime ldt = LocalDateTime.parse(bar.getString(1));

            Candle candle = new Candle(
                    ldt.toLocalDate(),
                    ldt.toLocalTime(),
                    instrumentId,
                    bar.getDouble(2), // open
                    bar.getDouble(3), // high
                    bar.getDouble(4), // low
                    bar.getDouble(5), // close
                    bar.getDouble(6)  // volume
            );

            // -----------------------------
            // 🔐 Detect candle slot change
            // -----------------------------
            if (currentCandleSlot == null) {
                currentCandleSlot = ldt;
            }

            // -----------------------------
            // 🧺 Buffer candle (FAST)
            // -----------------------------
            String key = instrumentId + "_" + ldt;
            candleBuffer.put(key, candle);
            int count = receivedCount.incrementAndGet();

            System.out.println(
                    currentTimeStamp + " : ✅ Inserted 5m candle → Count " + count +
                            " | " + candle.symbol_id() +
                            " " + candle.tradeDate() +
                            " " + candle.candleTime()
            );

            // ---------------------------------------------------
            // 🚦 If ALL 200 candles received for this slot
            // ---------------------------------------------------
            if (count == EXPECTED_STOCK_COUNT) {

                final LocalDateTime completedSlot = currentCandleSlot;
                // 🔄 Copy buffer for DB thread
                final List<Candle> batch = new ArrayList<>(candleBuffer.values());

                // UPSERT all 5 min candles data into database
                this.insertDataIntoDatabase(batch, completedSlot);

                //Call to stored procedure to precess the candle data and filter the stocks
                Date tradeDate  = Date.valueOf(currentCandleSlot.toLocalDate());
                Time candleTime  = Time.valueOf(currentCandleSlot.toLocalTime());
                strategyCaller.callAllStoredProcedure(tradeDate, candleTime);

                // Update
                seeder.update_All_SP_Execution_Completion_Time_for_slot(tradeDate.toLocalDate(), candleTime.toLocalTime());

                // 🧹 Reset ingestion state IMMEDIATELY
                receivedCount.set(0);
                candleBuffer.clear();
                currentCandleSlot = null;

                // ---------------------------------------------
                // 🚀 ASYNC DB BATCH INSERT (NON-BLOCKING)
                // ---------------------------------------------
////                dbExecutor.submit(() -> {
//                    try {
//                        if (!tradingActive.get()) return;
//                        this.insertDataIntoDatabase(batch, completedSlot);
//                        strategyCaller.callAllStoredProcedure(completedSlot);
//                        // -----------------------------------------
//                        // 🚀 AFTER DB DONE → STRATEGY EXECUTOR
//                        // -----------------------------------------
////                        strategyExecutor.submit(() -> {
////                            try {
////                                if (!tradingActive.get()) return;
////                                strategyCaller.callAllStoredProcedure(completedSlot);
////                            } catch (Exception e) {
////                                throw new RuntimeException(e);
////                            }
////                        });
//
//                    } catch (Exception e) {
//                        e.printStackTrace();
//                    }
                };

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    // </editor-fold>

    // ===================== ERROR =====================
    @OnError
    public void onError(Session session, Throwable thr) throws Exception {

        thr.printStackTrace();
        currentTimeStamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS"));
        System.out.println("[" + currentTimeStamp + " : Execution Stopped -due to error" );
        TelegramBotSender.sendTelegramMessage("[" + currentTimeStamp + "] [ :Test Execution Failed]  Execution Stopped -due to error");
    }

    // ===================== CLOSE =====================
    @OnClose
    public void onClose(Session session, CloseReason reason) throws Exception {

        currentTimeStamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS"));

        System.out.println("[" + currentTimeStamp + " : ❌ WebSocket closed: " + reason );
//        TelegramBotSender.sendTelegramMessage(
//                "[" + currentTimeStamp + "] [ : Test Execution Failed] Execution Stopped - " + reason);
    }

    // ===================== CONNECT =====================
    public void connect() throws Exception {
        WebSocketContainer container = ContainerProvider.getWebSocketContainer();
        container.connectToServer(
                this,
                URI.create("wss://push.truedata.in:8084?user=tdwsp840&password=prathamesh@840")
        );
    }

    // ===================== CONNECT =====================
    public void insertDataIntoDatabase(List<Candle> batch, LocalDateTime currentCandleSlot) throws Exception {
        //final List<Candle> batch = new ArrayList<>(candleBuffer.values());
        inserter.batchUpsert(batch);
        System.out.println(currentTimeStamp + " : 🚀 Batch inserted candles in database : " + batch.size());

        // To update candle_updation_status table with completion status nce 5 min batch data is inserted
        seeder.update_Candle_Updation_Status(currentCandleSlot.toLocalDate(), currentCandleSlot.toLocalTime(), Constants.DB_UPDATION_STATUS_COMPLETED);
    }

//    Central Trading Gate
public boolean canProcessNow() throws Exception {

    LocalTime now = LocalTime.now();
    LocalDate today = LocalDate.now();

    if (enableStartTimeCheck && now.isBefore(startTime)) {
        return false;
    }

    if (enableEndTimeCheck && now.isAfter(endTime)) {

        // 🔁 AFTER-MARKET JOB (RUN ONCE PER DATE)
        if ("true".equalsIgnoreCase(
                prop.getProperty("Update_Master_Candle_Table_After_Market_Hours"))) {

            if (!today.equals(afterMarketJobDoneForDate)) {

                System.out.println(
                        "Market closed at " + now +
                                ". Running after-market master candle backfill for " + today
                );

                // AFTER market close
                seeder.checkNullStatusAndTriggerDownload();

                // 🧹 Remove dirty 15:30 candle if exist
                inserter.cleanup1530Candle(today);

                // Latch so it runs only once
                afterMarketJobDoneForDate = today;

            } else {
                // Optional debug log
                System.out.println(
                        "After-market job already executed for " + today + ". Skipping."
                );
            }
        }

        // 🔍 VERIFY SMA-12 (SAFE TO RUN MULTIPLE TIMES)
        //Todo : enable below line after holiday
//        verifySma12AndShutdownIfReady(today);

        return false;
    }

    return true;
}


    private void verifySma12AndShutdownIfReady(LocalDate tradeDate) throws Exception {

        final int MAX_WAIT_MINUTES = 20;
        final int RETRY_INTERVAL_MINUTES = 2;

        int waitedMinutes = 0;

        while (waitedMinutes < MAX_WAIT_MINUTES) {

            if (!seeder.isSma12Missing(tradeDate)) {


                shutdown(); // close DB connections

                System.out.println(
                        "SMA-12 verified for " + tradeDate +
                                ". Shutting down system."
                );

//                TelegramBotSender.sendTelegramMessage(
//                        "[" + currentTimeStamp +
//                                "] [ : Test Execution Stopped ] - Market closed & SMA verified"
//                );

                System.exit(0); // 🚨 final exit
            }

            System.out.println(
                    "SMA-12 still missing for " + tradeDate +
                            ". Retrying in " + RETRY_INTERVAL_MINUTES + " minutes..."
            );

            Thread.sleep(RETRY_INTERVAL_MINUTES * 60 * 1000L);
            waitedMinutes += RETRY_INTERVAL_MINUTES;
        }

        // ❌ Timeout reached
        TelegramBotSender.sendTelegramMessage(
                "[" + currentTimeStamp +
                        "] ❌ SMA-12 still missing after " +
                        MAX_WAIT_MINUTES + " minutes. Manual intervention required."
        );
    }

    // old fuction to be removed once new is working fine
//    private void checkFeedHealth() {
//
//        // ⛔ Do NOTHING until first bar arrives
//        if (!barMonitoringStarted.get()) {
//            return;
//        }
//
//        long now = System.currentTimeMillis();
//        long silenceMs = now - lastAnyMessageAt.get();
//        long barGapMs = now - lastBar5ReceivedAt.get();
//
//        try {
//           // ❌ FULL SILENCE (no heartbeat, no bar)
//            if (silenceMs > 30_000) {
//
//                if (activeAlerts.add(FeedAlertType.FULL_SILENCE)) {
//                    try {
////                        TelegramBotSender.sendTelegramMessage(
////                                "[" + currentTimeStamp + "] ❌ TrueData FEED DOWN\n" +
////                                        "No heartbeat or bar data for 30+ seconds.\n" +
////                                "Execution stopped." );
//                        System.out.println(
//                                "[" + currentTimeStamp + "] ❌ TrueData FEED DOWN\n" +
//                                        "No heartbeat or bar data for 30+ seconds.\n" +
//                                        "Execution stopped."
//                        );
//                    } catch (Exception e) {
//                        e.printStackTrace(); // NEVER let scheduler die
//                    }
//
//                    // 🔁 Reconnect ONCE
////                    reconnectWebSocketOnce("FULL_SILENCE");
//                    reconnectWebSocketSafely("FULL_SILENCE");
//                }
//                return; // strongest alert wins
//            }
//
//            // ⚠️ BAR DELAY (heartbeat ok, bar missing)
//            if (barGapMs > 6 * 60_000) {
//
//                if (activeAlerts.add(FeedAlertType.BAR_DELAY)) {
//                    try {
//                        TelegramBotSender.sendTelegramMessage(
//                                "[" + currentTimeStamp + "] ⚠️ TrueData BAR DELAY\n" +
//                                        "Heartbeat active but 5-min candle missing > 6 minutes."
//                        );
//                    } catch (Exception e) {
//                        e.printStackTrace();
//                    }
//
//                    // 🔁 Reconnect ONCE
//                    //TODO activate it later
//                  //  reconnectWebSocketOnce("BAR_DELAY");
//                }
//            }
//
//        } catch (Exception e) {
//            // SAFETY NET: never allow scheduler thread to crash
//            e.printStackTrace();
//        }
//    }
    private void checkFeedHealth() {

        // ⛔ Do NOTHING until first bar arrives
        if (!barMonitoringStarted.get()) {
            return;
        }

        long now = System.currentTimeMillis();
        long silenceMs = now - lastAnyMessageAt.get();
        long barGapMs = now - lastBar5ReceivedAt.get();

        try {
            // ❌ FULL SILENCE
            if (silenceMs > 30_000) {

                if (activeAlerts.add(FeedAlertType.FULL_SILENCE)) {

                    String ts = LocalDateTime.now()
                            .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS"));

                    System.out.println(
                            "[" + ts + "] 🔁 TrueData FEED INTERRUPTED – recovery in progress"
                    );

//                    TelegramBotSender.sendTelegramMessage(
//                            "[" + ts + "] ❌ TrueData FEED DOWN\n" +
//                                    "No heartbeat or bar data for 30+ seconds.\n" +
//                                    "Recovery attempts started."
//                    );

                    reconnectWebSocketSafely("FULL_SILENCE");
                }
                return;
            }

            // ⚠️ BAR DELAY
            if (barGapMs > 6 * 60_000) {

                if (activeAlerts.add(FeedAlertType.BAR_DELAY)) {

                    String ts = LocalDateTime.now()
                            .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS"));

//                    TelegramBotSender.sendTelegramMessage(
//                            "[" + ts + "] ⚠️ TrueData BAR DELAY\n" +
//                                    "Heartbeat active but 5-min candle missing > 6 minutes."
//                    );
                    //TODO activate it later
//                    reconnectWebSocketSafely("FULL_SILENCE");
                }
            }

        } catch (Exception e) {
            e.printStackTrace(); // scheduler must NEVER die
        }
    }

    //old function need to remove once new is working fine
//    private void reconnectWebSocketSafely(String reason) {
//
//        long now = System.currentTimeMillis();
//
//        // 🚦 Skip reconnect near candle boundary
//        if (isInBarBoundaryWindow(now)) {
//            if (reconnectDeferred.compareAndSet(false, true)) {
//                System.out.println(
//                        "[RECONNECT-DEFERRED] " + reason +
//                                " | Inside 5-min boundary window."
//                );
//            }
//            return;
//        }
//
//        reconnectDeferred.set(false);
//
//        // 🚀 Submit reconnect to separate thread
//        reconnectExecutor.submit(() -> reconnectWebSocketOnce(reason));
//    }

    private void reconnectWebSocketSafely(String reason) {

        long now = System.currentTimeMillis();

        if (isInBarBoundaryWindow(now)) {

            if (reconnectDeferred.compareAndSet(false, true)) {
                System.out.println(
                        "[RECONNECT-DEFERRED] " + reason +
                                " | Inside 5-min boundary window"
                );
            }

            // 🔁 AUTO RETRY AFTER BOUNDARY
            feedMonitor.schedule(() -> {
                if (reconnectDeferred.get() && !reconnectInProgress.get()) {
                    reconnectDeferred.set(false);
                    reconnectWebSocketSafely("POST_BOUNDARY_RETRY");
                }
            }, 10, TimeUnit.SECONDS);

            return;
        }

        reconnectDeferred.set(false);
        reconnectExecutor.submit(() -> reconnectWebSocketOnce(reason));
    }


    // old function to be romved once new is working fine
//    private void reconnectWebSocketOnce(String reason) {
//
//        // 🔒 Ensure ONLY ONE reconnect at a time
//        if (!reconnectInProgress.compareAndSet(false, true)) {
//            return;
//        }
//
//        try {
//            int attempt = reconnectAttempts.incrementAndGet();
//            int backoff = Math.min(attempt * 5, MAX_BACKOFF_SECONDS);
//
//            String ts = LocalDateTime.now()
//                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS"));
//
//            System.out.println(
//                    "[" + ts + "] 🔁 Reconnecting WebSocket (" + reason +
//                            "), attempt=" + attempt +
//                            ", backoff=" + backoff + "s"
//            );
//
//            // Close old session safely
//            if (session != null && session.isOpen()) {
//                try {
//                    session.close();
//                } catch (Exception ignored) {}
//            }
//
//            // ⏳ Backoff (NOT scheduler thread)
//            Thread.sleep(backoff * 1000L);
//
//            // 🔌 Connect
//            connect();
//
//        } catch (Exception e) {
//
//            e.printStackTrace();
//
//            // ❌ Notify if reconnect keeps failing
//            if (reconnectAttempts.get() >= 5) {
//
//                String ts = LocalDateTime.now()
//                        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS"));
//                try {
//                    TelegramBotSender.sendTelegramMessage(
//                            "[" + ts + "] ❌ TrueData reconnect failed " +
//                                    reconnectAttempts.get() + " times.\n" +
//                                    "Manual intervention required."
//                    );
//                } catch (Exception ef) {
//                    ef.printStackTrace();
//                }
//
//            }
//
//        } finally {
//            reconnectInProgress.set(false);
//        }
//    }

    private void reconnectWebSocketOnce(String reason) {

        if (!reconnectInProgress.compareAndSet(false, true)) {
            return;
        }

        try {
            int attempt = reconnectAttempts.incrementAndGet();
            int backoff = Math.min(attempt * 5, MAX_BACKOFF_SECONDS);

            String ts = LocalDateTime.now()
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS"));

            System.out.println(
                    "[" + ts + "] 🔁 Reconnecting WebSocket (" + reason +
                            "), attempt=" + attempt +
                            ", backoff=" + backoff + "s"
            );

            // 🔁 RESET ALL FEED STATE
            barMonitoringStarted.set(false);
            lastAnyMessageAt.set(System.currentTimeMillis());
            lastBar5ReceivedAt.set(System.currentTimeMillis());
            activeAlerts.clear();

            if (session != null && session.isOpen()) {
                try { session.close(); } catch (Exception ignored) {}
            }

            Thread.sleep(backoff * 1000L);

            connect();

        } catch (Exception e) {

            e.printStackTrace();

            if (reconnectAttempts.get() >= 5) {

                String ts = LocalDateTime.now()
                        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS"));

//                TelegramBotSender.sendTelegramMessage(
//                        "[" + ts + "] ❌ TrueData reconnect failed " +
//                                reconnectAttempts.get() + " times.\n" +
//                                "System still retrying automatically."
//                );
            }

        } finally {
            reconnectInProgress.set(false);
        }
    }

    //Define a 5-Minute Boundary Guard
    //    Example blocked windows:
    //            14:34:45 → 14:35:05
    //            14:39:45 → 14:40:05
    private boolean isInBarBoundaryWindow(long nowMillis) {
        ZonedDateTime now = Instant.ofEpochMilli(nowMillis)
                .atZone(ZoneId.of("Asia/Kolkata"));

        int second = now.getSecond();
        int minute = now.getMinute();

        // 5-min boundary minute
        boolean isBoundaryMinute = (minute % 5 == 0);

        // Block reconnect from :45 before to :05 after
        return isBoundaryMinute && (second >= 45 || second <= 5);
    }

// todo need to work on below
//    private void detectAndAlertDataGap(LocalDate tradeDate) throws Exception {
//
//        if (seeder.hasMissingCandles(tradeDate)) {
//
//            TelegramBotSender.sendTelegramMessage(
//                    "❌ DATA GAP DETECTED\n" +
//                            "Missing 5-min candles found.\n" +
//                            "Backfill triggered automatically."
//            );
//
//            seeder.checkNullStatusAndTriggerDownload();
//        }
//    }

    private void sendRecoveryIfNeeded() {
        synchronized (alertLock) {
            if (!activeAlerts.isEmpty()) {
                activeAlerts.clear();
                try {
                    TelegramBotSender.sendTelegramMessage(
                            "[" + currentTimeStamp + "] ✅ TrueData feed RECOVERED"
                    );
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
    }
}