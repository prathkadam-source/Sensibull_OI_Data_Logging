package qa.truedata;

import qa.database.database_fuctions;
import org.json.JSONObject;
import qa.commonfuctions.SymbolConfigLoader;

import javax.sql.DataSource;
import java.io.*;
import java.math.BigDecimal;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;

public class TrueData_Data_From_REST_API_And_Direct_Streaming_To_DB {

    // ===============================
    // 🔐 AUTH CONFIG
    // ===============================
    private static final String TOKEN_URL =
            "https://auth.truedata.in/token";

    private static final String USERNAME = "tdwsp840";
    private static final String PASSWORD = "prathamesh@840";

    // ===============================
    // 🌐 DATA API CONFIG
    // ===============================
    private static final String BASE_URL =
            "https://history.truedata.in/getbars";

    // ===============================
    // 🚦 RATE LIMIT CONFIG
    // ===============================
    private static final int MAX_RETRIES = 3;
    private static final long BASE_DELAY_MS = 1500;
    private static final int BATCH_SIZE = 500;

    // ===============================
    // 🔑 TOKEN CACHE
    // ===============================
    private static String cachedToken;
    private static long tokenExpiryTime;

    // ===============================
    // 🚀 ENTRY POINT
    // ===============================
    public static void downloadAndUpload(
            String startTime,
            String endTime
    ) throws Exception {

        Map<String, Long> symbolMap =
                SymbolConfigLoader.loadSymbolMap(
                        "config/Stocks_Symbol_And_Ids.properties");

        DataSource ds = database_fuctions.getDataSource();

        for (Map.Entry<String, Long> entry : symbolMap.entrySet()) {

            String rawSymbol = entry.getKey();
            long stockId = entry.getValue();

            boolean success = false;

            for (int attempt = 1; attempt <= MAX_RETRIES; attempt++) {
                try {
                    System.out.println("⬇ Streaming: " + rawSymbol);
                    streamSymbolToDb(rawSymbol, stockId, startTime, endTime, ds);
                    success = true;
                    break;
                } catch (IOException e) {

                    if (e.getMessage().contains("429")) {
                        long wait = BASE_DELAY_MS * attempt * 2;
                        System.out.println(
                                "⏳ Rate limit hit for " + rawSymbol +
                                        ". Retrying in " + wait + " ms (attempt " + attempt + ")");
                        Thread.sleep(wait);
                    } else {
                        throw e;
                    }
                }
            }

            if (!success) {
                System.err.println("🚫 Skipping symbol after retries: " + rawSymbol);
            }

            // Mandatory spacing between symbols
            Thread.sleep(BASE_DELAY_MS);
        }
    }

    // ===============================
    // 📡 STREAM REST → DB
    // ===============================
    private static void streamSymbolToDb(
            String rawSymbol,
            long stockId,
            String from,
            String to,
            DataSource ds
    ) throws Exception {

        String token = getAccessToken();

        // 🔑 Normalize + URL encode symbol
        String normalizedSymbol = normalizeSymbol(rawSymbol);
        String encodedSymbol =
                URLEncoder.encode(normalizedSymbol, StandardCharsets.UTF_8);

        String apiUrl = BASE_URL +
                "?symbol=" + encodedSymbol +
                "&from=" + from +
                "&to=" + to +
                "&response=csv" +
                "&interval=5min";

        URL url = new URL(apiUrl);
        HttpURLConnection conn =
                (HttpURLConnection) url.openConnection();

        conn.setRequestMethod("GET");
        conn.setConnectTimeout(15_000);
        conn.setReadTimeout(30_000);
        conn.setRequestProperty(
                "Authorization",
                "Bearer " + token);

        int responseCode = conn.getResponseCode();

        if (responseCode == 429) {
            throw new IOException("429 RATE LIMIT");
        }

        if (responseCode != 200) {
            throw new IOException(
                    "HTTP " + responseCode + " for symbol " + rawSymbol);
        }

        try (BufferedReader br =
                     new BufferedReader(
                             new InputStreamReader(conn.getInputStream()));
             Connection con = ds.getConnection()) {

            con.setAutoCommit(false);

            String sql =
                    "INSERT INTO master_candle " +
                            "(trade_date, candle_time, stock_id, open, high, low, close, volume) " +
                            "VALUES (?, ?, ?, ?, ?, ?, ?, ?) " +
                            "ON CONFLICT (trade_date, candle_time, stock_id) DO UPDATE SET " +
                            "open = EXCLUDED.open, " +
                            "high = EXCLUDED.high, " +
                            "low = EXCLUDED.low, " +
                            "close = EXCLUDED.close, " +
                            "volume = EXCLUDED.volume";

            DateTimeFormatter dtf =
                    DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

            try (PreparedStatement ps =
                         con.prepareStatement(sql)) {

                String line;
                boolean headerSkipped = false;
                int batchCount = 0;

                while ((line = br.readLine()) != null) {

                    if (!headerSkipped) {
                        headerSkipped = true;
                        continue;
                    }

                    String[] c = line.split(",");

                    // TrueData format:
                    // Datetime,Open,High,Low,Close,Volume
                    LocalDateTime dateTime =
                            LocalDateTime.parse(c[0], dtf);

                    LocalDate tradeDate = dateTime.toLocalDate();
                    LocalTime candleTime = dateTime.toLocalTime();

                    ps.setDate(1, Date.valueOf(tradeDate));
                    ps.setTime(2, Time.valueOf(candleTime));
                    ps.setLong(3, stockId);
                    ps.setBigDecimal(4, new BigDecimal(c[1]));
                    ps.setBigDecimal(5, new BigDecimal(c[2]));
                    ps.setBigDecimal(6, new BigDecimal(c[3]));
                    ps.setBigDecimal(7, new BigDecimal(c[4]));
                    ps.setLong(8, Long.parseLong(c[5]));

                    ps.addBatch();
                    batchCount++;

                    if (batchCount % BATCH_SIZE == 0) {
                        ps.executeBatch();
                        con.commit();
                    }
                }

                if (batchCount > 0) {
                    ps.executeBatch();
                    con.commit();
                }
            }
        }
    }

    // ===============================
    // 🧠 SYMBOL NORMALIZER
    // ===============================
    private static String normalizeSymbol(String symbol) {

        String s = symbol.trim().toUpperCase();

        if (s.equals("NIFTY BANK") || s.equals("BANK NIFTY")) {
            return "NIFTY BANK";
        }

        if (s.equals("NIFTY 50") || s.equals("NIFTY")) {
            return "NIFTY 50";
        }

        return symbol;
    }

    // ===============================
    // 🔐 TOKEN GENERATOR (CACHED)
    // ===============================
    private static synchronized String getAccessToken()
            throws Exception {

        if (cachedToken != null &&
                System.currentTimeMillis() < tokenExpiryTime) {
            return cachedToken;
        }

        URL url = new URL(TOKEN_URL);
        HttpURLConnection conn =
                (HttpURLConnection) url.openConnection();

        conn.setRequestMethod("POST");
        conn.setDoOutput(true);
        conn.setRequestProperty(
                "Content-Type",
                "application/x-www-form-urlencoded");

        String body =
                "grant_type=password" +
                        "&username=" + USERNAME +
                        "&password=" + PASSWORD;

        try (OutputStream os =
                     conn.getOutputStream()) {
            os.write(body.getBytes(StandardCharsets.UTF_8));
        }

        if (conn.getResponseCode() != 200) {
            throw new RuntimeException(
                    "Token fetch failed, HTTP " +
                            conn.getResponseCode());
        }

        String response =
                new String(
                        conn.getInputStream().readAllBytes(),
                        StandardCharsets.UTF_8);

        JSONObject json = new JSONObject(response);

        cachedToken = json.getString("access_token");
        int expiresIn = json.getInt("expires_in");

        tokenExpiryTime =
                System.currentTimeMillis() +
                        (expiresIn - 60) * 1000L;

        return cachedToken;
    }
}
