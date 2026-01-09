package qa.websocket;

import org.json.JSONArray;
import org.json.JSONObject;
import qa.base.BaseTest;
import qa.commonfuctions.SymbolConfigLoader;
import qa.database.Candle;
import qa.database.CandleInserter;
import qa.database.StrategyStoredProcedureCaller;

import java.net.URI;
import java.sql.Date;
import java.sql.Time;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import javax.websocket.*;

@ClientEndpoint
public class CandleWebSocketClient extends BaseTest {

    private Session session;
    private final CandleInserter inserter;
    private final StrategyStoredProcedureCaller strategyCaller;
    private static final Map<String, Candle> candleBuffer =
            new ConcurrentHashMap<>();
    private LocalDateTime currentCandleSlot = null;
    private int receivedCount = 0;

    public CandleWebSocketClient(
            CandleInserter inserter,
            StrategyStoredProcedureCaller strategyCaller
    ) {
        this.inserter = inserter;
        this.strategyCaller = strategyCaller;
    }

    // Extract symbols only (TrueData needs names)
    public static List<String> symbols = new ArrayList<>(symbolMap.keySet());
    public static final int EXPECTED_STOCK_COUNT = symbols.size();  // Currently it is 50 , later it will be 210 approx

    //to get sumbol id based on Stock symbol name
    //    Long symbolId = symbolMap.get("BEL");

    // <editor-fold desc="ON OPEN">
    // ===================== ON OPEN =====================
    @OnOpen
    public void onOpen(Session session) {
        this.session = session;
        System.out.println("✅ Connected to TrueData WebSocket");

        System.out.println("📊 Total symbols loaded: " + EXPECTED_STOCK_COUNT);

        // Build JSON
        JSONObject addSymbolJson = new JSONObject();
        addSymbolJson.put("method", "addsymbol");
        addSymbolJson.put("symbols", symbols);

        // Send async (non-blocking)
        session.getAsyncRemote().sendText(addSymbolJson.toString());
        System.out.println("📤 addSymbol sent");
    }
    // </editor-fold>

    // <editor-fold desc="ON MESSAGE">
//    // ===================== ON MESSAGE =====================
//    @OnMessage
//    public void onMessage(String message) {
//        System.out.println("📩 Message: " + message);
//
//        try {
//            JSONObject json = new JSONObject(message);
//
//            // Process only 5-min candle messages
//            if (!json.has("bar5min")) {
//                return;
//            }
//
//            JSONArray bar = json.getJSONArray("bar5min");
//
//            long instrumentId = bar.getLong(0);
//            LocalDateTime ldt = LocalDateTime.parse(bar.getString(1));
//            LocalDate tradeDate = ldt.toLocalDate();
//            LocalTime candleTime = ldt.toLocalTime();
//
//            Candle candle = new Candle(
////                    String.valueOf(instrumentId), // symbol / instrument id
//                    ldt.toLocalDate(),
//                    ldt.toLocalTime(),
//                    bar.getDouble(0), // instrument id
//                    bar.getDouble(2), // open
//                    bar.getDouble(3), // high
//                    bar.getDouble(4), // low
//                    bar.getDouble(5), // close
//                    bar.getDouble(6)  // volume
//            );
//
//            inserter.batchUpsert(Collections.singletonList(candle));
//
//            System.out.println(
//                    "✅ Inserted 5m candle → " +
//                            candle.symbol_id() + " " +
//                            candle.tradeDate() + " " +
//                            candle.candleTime()
//            );
//
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//    }
    // </editor-fold>

    // <editor-fold desc="NEW ON MESSAGE">
    @OnMessage
    public void onMessage(String message) {

        try {
            JSONObject json = new JSONObject(message);

            if (!json.has("bar5min")) return;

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

            String key = instrumentId + "_" + ldt;
            candleBuffer.put(key, candle);
            receivedCount++;

            if (((currentCandleSlot == null || !currentCandleSlot.equals(ldt))
                    && receivedCount >= EXPECTED_STOCK_COUNT))  {

                // 🚀 If Current candle finished → update candle data to database
                  this.insertDataIntoDatabase();

                // 🚀 If Current candle finished → call Stored Procedure
                    this.callStoredProcedure();

                // Reset for new candle
                currentCandleSlot = ldt;
                receivedCount = 0;
                candleBuffer.clear();
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    // </editor-fold>


    // ===================== ERROR =====================
    @OnError
    public void onError(Session session, Throwable thr) {
        thr.printStackTrace();
    }

    // ===================== CLOSE =====================
    @OnClose
    public void onClose(Session session, CloseReason reason) {
        System.out.println("❌ WebSocket closed: " + reason);
    }

    // ===================== CONNECT =====================
    public void connect() throws Exception {
        WebSocketContainer container = ContainerProvider.getWebSocketContainer();
        container.connectToServer(
                this,
                URI.create("wss://push.truedata.in:8086?user=Trial184&password=prathamesh184")
        );
    }

    // ===================== CONNECT =====================
    public void insertDataIntoDatabase() throws Exception {
        List<Candle> batch = new ArrayList<>(candleBuffer.values());
        inserter.batchUpsert(batch);
        System.out.println("🚀 Batch inserted candles: " + batch.size());
    }

    public void callStoredProcedure() throws Exception {

//                    strategyCaller.call5MinStrategy(
//                            Date.valueOf(currentCandleSlot.toLocalDate()),
//                            Time.valueOf(currentCandleSlot.toLocalTime())
//                    );
//                }
    }

}