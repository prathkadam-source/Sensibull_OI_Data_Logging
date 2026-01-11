//package qa.websocket;
//
//import org.json.JSONArray;
//import org.json.JSONObject;
//import qa.base.BaseTest;
//import qa.database.Candle;
//import qa.database.SQL_Query_5min_Batch_CandleInserter;
//import qa.database.SQL_Query_Update_5min_Candle_data_updation_Status;
//import qa.database.StrategyStoredProcedureCaller;
//
//import java.net.URI;
//import java.time.LocalDateTime;
//import java.time.LocalTime;
//import java.time.format.DateTimeFormatter;
//import java.util.ArrayList;
//import java.util.List;
//import java.util.Map;
//import java.util.concurrent.ConcurrentHashMap;
//import java.util.concurrent.ExecutorService;
//import java.util.concurrent.Executors;
//import java.util.concurrent.TimeUnit;
//import java.util.concurrent.atomic.AtomicBoolean;
//import java.util.concurrent.atomic.AtomicInteger;
//
//import javax.websocket.*;
//
//import qa.commonfuctions.*;
//
//@ClientEndpoint
//public class CandleWebSocketClient extends BaseTest {
//
//    private Session session;
//    private  SQL_Query_5min_Batch_CandleInserter inserter;
//    private  SQL_Query_Update_5min_Candle_data_updation_Status updator;
//    private  StrategyStoredProcedureCaller strategyCaller;
//    public String currentTimeStamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS"));
//    public static Map<String, Long> symbolMap =  SymbolConfigLoader.loadSymbolMap("config/Stocks_Symbol_And_Ids.properties");
//    public static List<String> symbols = new ArrayList<>(symbolMap.keySet());
//    public static final int EXPECTED_STOCK_COUNT = symbols.size();  // Currently it is 50 , later it will be 210 approx
//
//    // Candle tracking
//    private LocalDateTime currentCandleSlot = null;
//    private  AtomicInteger receivedCount = new AtomicInteger(0);
//
//    // Buffers
//    private static final Map<String, Candle> candleBuffer = new ConcurrentHashMap<>();
//
//    // Executors
//    private  ExecutorService dbExecutor = Executors.newSingleThreadExecutor(); // batch DB insert
//
//    private  ExecutorService strategyExecutor = Executors.newSingleThreadExecutor(); // SP execution
//
//    //    private int receivedCount = 0;
//    //to get sumbol id based on Stock symbol name
//    //    Long symbolId = symbolMap.get("BEL");
//
//    // <editor-fold desc="Start and End time execution flag">
//    private  AtomicBoolean tradingActive = new AtomicBoolean(Boolean.parseBoolean(prop.getProperty("Trading_Active", "true")));
//    private  boolean enableStartTimeCheck = "true".equalsIgnoreCase(prop.getProperty("Start_Loop_At_Specific_Time", "false"));
//    private  boolean enableEndTimeCheck = "true".equalsIgnoreCase(prop.getProperty("Break_For_Loop_After_3_35_PM", "false"));
//    private  LocalTime startTime = LocalTime.parse(prop.getProperty("Start_Time", "09:15:25"));
//    private  LocalTime endTime= LocalTime.parse(prop.getProperty("End_Time", "15:35:00"));
//    // </editor-fold>
//
//    public CandleWebSocketClient(
//            SQL_Query_5min_Batch_CandleInserter inserter,
//            SQL_Query_Update_5min_Candle_data_updation_Status updator,
//            StrategyStoredProcedureCaller strategyCaller
//    ) {
//        this.inserter = inserter;
//        this.updator = updator;
//        this.strategyCaller = strategyCaller;
//    }
//
//    // <editor-fold desc="ON OPEN">
//    // ===================== ON OPEN =====================
//    @OnOpen
//    public void onOpen(Session session) {
//        this.session = session;
//        System.out.println("✅ Connected to TrueData WebSocket");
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
//    }
//    // </editor-fold>
//
//    // <editor-fold desc="ON MESSAGE">
////    // ===================== ON MESSAGE =====================
////    @OnMessage
////    public void onMessage(String message) {
////        System.out.println("📩 Message: " + message);
////
////        try {
////            JSONObject json = new JSONObject(message);
////
////            // Process only 5-min candle messages
////            if (!json.has("bar5min")) {
////                return;
////            }
////
////            JSONArray bar = json.getJSONArray("bar5min");
////
////            long instrumentId = bar.getLong(0);
////            LocalDateTime ldt = LocalDateTime.parse(bar.getString(1));
////            LocalDate tradeDate = ldt.toLocalDate();
////            LocalTime candleTime = ldt.toLocalTime();
////
////            Candle candle = new Candle(
//////                    String.valueOf(instrumentId), // symbol / instrument id
////                    ldt.toLocalDate(),
////                    ldt.toLocalTime(),
////                    bar.getDouble(0), // instrument id
////                    bar.getDouble(2), // open
////                    bar.getDouble(3), // high
////                    bar.getDouble(4), // low
////                    bar.getDouble(5), // close
////                    bar.getDouble(6)  // volume
////            );
////
////            inserter.batchUpsert(Collections.singletonList(candle));
////
////            System.out.println(
////                    "✅ Inserted 5m candle → " +
////                            candle.symbol_id() + " " +
////                            candle.tradeDate() + " " +
////                            candle.candleTime()
////            );
////
////        } catch (Exception e) {
////            e.printStackTrace();
////        }
////    }
//    // </editor-fold>
//
//    // <editor-fold desc="NEW ON MESSAGE _ 1">
////    @OnMessage
////    public void onMessage(String message) {
////
////        try {
////            JSONObject json = new JSONObject(message);
////
////            if (!json.has("bar5min")) return;
////
////            JSONArray bar = json.getJSONArray("bar5min");
////
////            long instrumentId = bar.getLong(0);
////            LocalDateTime ldt = LocalDateTime.parse(bar.getString(1));
////
////            Candle candle = new Candle(
////                    ldt.toLocalDate(),
////                    ldt.toLocalTime(),
////                    instrumentId,
////                    bar.getDouble(2), // open
////                    bar.getDouble(3), // high
////                    bar.getDouble(4), // low
////                    bar.getDouble(5), // close
////                    bar.getDouble(6)  // volume
////            );
////
////            System.out.println( currentTimeStamp + " : ✅ Inserted 5m candle in HashBuffer → Count '" + receivedCount + "' :" +
////                            candle.symbol_id() + " " + candle.tradeDate() + " " + candle.candleTime());
////
////            String key = instrumentId + "_" + ldt;
////            candleBuffer.put(key, candle);
////            receivedCount++;
////
////            if (((currentCandleSlot == null || !currentCandleSlot.equals(ldt))
////                    && receivedCount >= EXPECTED_STOCK_COUNT))  {
////
////                // Reset for new candle
////                // This candle Time data required to update the completion status in candle_updation_status table
////                currentCandleSlot = ldt;
////
////                // 🚀 If Current candle finished → update candle data to database
////                this.insertDataIntoDatabase(ldt);
////
////                // 🚀 If Current candle finished → call Stored Procedure
////                this.callStoredProcedure();
////
////                // Reset for new candle
////                receivedCount = 0;
////                candleBuffer.clear();
////            }
////
////        } catch (Exception e) {
////            e.printStackTrace();
////        }
////    }
//    // </editor-fold>
////
////    // <editor-fold desc="NEW ON MESSAGE - 2">
//    @OnMessage
//    public void onMessage(String message) {
//
//        try {
//            // -----------------------------
//            // 🚦 MASTER GATE
//            // -----------------------------
//            if (!canProcessNow()) {
//                return;
//            }
//
//            JSONObject json = new JSONObject(message);
//
//            // ✅ Ignore heartbeat / non-candle messages
//            if (!json.has("bar5min")) return;
//
//            JSONArray bar = json.getJSONArray("bar5min");
//
//            long instrumentId = bar.getLong(0);
//            LocalDateTime ldt = LocalDateTime.parse(bar.getString(1));
//
//            Candle candle = new Candle(
//                    ldt.toLocalDate(),
//                    ldt.toLocalTime(),
//                    instrumentId,
//                    bar.getDouble(2), // open
//                    bar.getDouble(3), // high
//                    bar.getDouble(4), // low
//                    bar.getDouble(5), // close
//                    bar.getDouble(6)  // volume
//            );
//
//            // -----------------------------
//            // 🔐 Detect candle slot change
//            // -----------------------------
//            if (currentCandleSlot == null) {
//                currentCandleSlot = ldt;
//            }
//
//            // -----------------------------
//            // 🧺 Buffer candle (FAST)
//            // -----------------------------
//            String key = instrumentId + "_" + ldt;
//            candleBuffer.put(key, candle);
//            int count = receivedCount.incrementAndGet();
//
//            System.out.println( currentTimeStamp + " : ✅ Inserted 5m candle in HashBuffer → Count '" + count + "' :" +
//                    candle.symbol_id() + " " + candle.tradeDate() + " " + candle.candleTime());
//
//            // ---------------------------------------------------
//            // 🚦 If ALL 200 candles received for this slot
//            // ---------------------------------------------------
//            if (count == EXPECTED_STOCK_COUNT) {
//
//                final LocalDateTime completedSlot = currentCandleSlot;
//                // 🔄 Copy buffer for DB thread
//                final List<Candle> batch = new ArrayList<>(candleBuffer.values());
//
//                // 🧹 Reset ingestion state IMMEDIATELY
//                receivedCount.set(0);
//                candleBuffer.clear();
//                currentCandleSlot = null;
//
//                // ---------------------------------------------
//                // 🚀 ASYNC DB BATCH INSERT (NON-BLOCKING)
//                // ---------------------------------------------
//                dbExecutor.submit(() -> {
//                    try {
//                        if (!tradingActive.get()) return;
//                        this.insertDataIntoDatabase(batch, completedSlot);
//
//                        // -----------------------------------------
//                        // 🚀 AFTER DB DONE → STRATEGY EXECUTOR
//                        // -----------------------------------------
//                        strategyExecutor.submit(() -> {
//                            try {
//                                if (!tradingActive.get()) return;
//                                this.callStoredProcedure(completedSlot);
//                            } catch (Exception e) {
//                                throw new RuntimeException(e);
//                            }
//                        });
//
//                    } catch (Exception e) {
//                        e.printStackTrace();
//                    }
//                });
//            }
//
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//    }
//
////    // </editor-fold>
//
//
//
//    // ===================== ERROR =====================
//    @OnError
//    public void onError(Session session, Throwable thr) {
//        thr.printStackTrace();
//    }
//
//    // ===================== CLOSE =====================
//    @OnClose
//    public void onClose(Session session, CloseReason reason) {
//        System.out.println("❌ WebSocket closed: " + reason);
//    }
//
//    // ===================== CONNECT =====================
//    public void connect() throws Exception {
//        WebSocketContainer container = ContainerProvider.getWebSocketContainer();
//        container.connectToServer(
//                this,
//                URI.create("wss://push.truedata.in:8086?user=Trial184&password=prathamesh184")
//        );
//    }
//
//    // ===================== CONNECT =====================
//    public void insertDataIntoDatabase(List<Candle> batch, LocalDateTime currentCandleSlot) throws Exception {
//        //final List<Candle> batch = new ArrayList<>(candleBuffer.values());
//        inserter.batchUpsert(batch);
//        System.out.println(currentTimeStamp + " : 🚀 Batch inserted candles in database : " + batch.size());
//
//        // To update candle_updation_status table with completion status nce 5 min batch data is inserted
//        updator.upsertStatus(currentCandleSlot.toLocalDate(), currentCandleSlot.toLocalTime(),Constants.DB_UPDATION_STATUS_COMPLETED);
//    }
//
//    public void callStoredProcedure(LocalDateTime currentCandleSlot) throws Exception {
//
////                    strategyCaller.call5MinStrategy(
////                            Date.valueOf(currentCandleSlot.toLocalDate()),
////                            Time.valueOf(currentCandleSlot.toLocalTime())
////                    );
////                }
//    }
//
//    //Central Trading Gate
//    public  boolean canProcessNow() {
//
//        if (!tradingActive.get()) {
//            return false;
//        }
//
//        LocalTime now = LocalTime.now();
//
//        if (enableStartTimeCheck && now.isBefore(startTime)) {
//            return false;
//        }
//
//        if (enableEndTimeCheck && now.isAfter(endTime)) {
//            shutdownSystem();
//            return false;
//        }
//
//        return true;
//    }
//    //Shutdown Method
//    public void shutdownSystem() {
//
//        if (!tradingActive.compareAndSet(true, false)) {
//            return;
//        }
//
//        System.out.println("🛑 Trading deactivated via config / cutoff");
//
//        try {
//            if (session != null && session.isOpen()) {
//                session.close();
//            }
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//
//        dbExecutor.shutdown();
//        strategyExecutor.shutdown();
//
//        try {
//            dbExecutor.awaitTermination(30, TimeUnit.SECONDS);
//            strategyExecutor.awaitTermination(30, TimeUnit.SECONDS);
//        } catch (InterruptedException e) {
//            Thread.currentThread().interrupt();
//        }
//
//        System.out.println("✅ Shutdown completed");
//    }
//
//}