package qa.technicalIndicators;

import qa.database.MasterCandleRepository;

import java.sql.Connection;
import java.sql.Date;
import java.sql.Time;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class Fast_MACD_HFT {

    private static final int FAST = 12;
    private static final int SLOW = 26;
    private static final int SIGNAL = 9;

    // use higher warmup to match TradingView
    private static final int MIN_CANDLES = 200;

    private final MasterCandleRepository masterCandleRepo;

    public Fast_MACD_HFT(MasterCandleRepository repo) {
        this.masterCandleRepo = repo;
    }

    public void MacdCalculatorForHistogram(
            Connection conn,
            Date tradeDate,
            Time candleTime
    ) throws Exception {

        String ts = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

        System.out.println("TimeStamp [" + ts + "] ➡ Start Fast MACD Calculation for "
                + tradeDate + " " + candleTime);

        // multiplier constants
        double fastMultiplier = 2.0 / (FAST + 1.0);
        double slowMultiplier = 2.0 / (SLOW + 1.0);
        double signalMultiplier = 2.0 / (SIGNAL + 1.0);

        // 1️⃣ get all stocks for this slot
        List<Long> stockIds =
                masterCandleRepo.getAllStocksForSlot(tradeDate, candleTime);

        for (Long stockId : stockIds) {

            // 2️⃣ load historical closes
            List<Double> closes =
                    masterCandleRepo.getLastNCandlesCloses(
                            stockId,
                            tradeDate,
                            candleTime,
                            MIN_CANDLES
                    );

            if (closes == null || closes.size() < MIN_CANDLES)
                continue;

            double fastEMA = closes.get(0);
            double slowEMA = closes.get(0);
            double macd = 0;
            double signal = 0;
            double histogram = 0;

            // 3️⃣ iterate candles
            for (double close : closes) {

                fastEMA = (close - fastEMA) * fastMultiplier + fastEMA;
                slowEMA = (close - slowEMA) * slowMultiplier + slowEMA;

                macd = fastEMA - slowEMA;

                signal = (macd - signal) * signalMultiplier + signal;

                histogram = macd - signal;
            }

            // 4️⃣ update DB
            masterCandleRepo.updateMacdHistogram(
                    conn,
                    stockId,
                    tradeDate,
                    candleTime,
                    histogram
            );
        }

        ts = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

        System.out.println("TimeStamp [" + ts + "] ✅ End Fast MACD Calculation");
    }
}