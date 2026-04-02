package qa.technicalIndicators;

import qa.database.CandleTableConstants;
import qa.database.MasterCandleRepository;
import qa.database.PreviousMacdValues;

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

    private static final int MIN_CANDLES = 200;

    private final MasterCandleRepository repo;

    public Fast_MACD_HFT(MasterCandleRepository repo) {
        this.repo = repo;
    }

    public void MacdCalculatorForHistogram(Connection conn,Date tradeDate, Time candleTime, String tableName) throws Exception {

        String ts = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("TimeStamp [:" + ts + "] ➡ Start MACD Calculation at "+ tradeDate + " " + candleTime + " | Table=" + tableName);

//        int minCandles;
//        if (tableName.equals(CandleTableConstants.CandleTable.H1.getTable())) {
//            minCandles = 80;   // 👈 ideal for 1H
//        }else {
//            minCandles = 200;  // keep existing behavior for 5m/15m
//        }

        double fastMultiplier = 2.0 / (FAST + 1.0);
        double slowMultiplier = 2.0 / (SLOW + 1.0);
        double signalMultiplier = 2.0 / (SIGNAL + 1.0);

        List<Long> stockIds =
                repo.getAllStocksForSlot(tradeDate, candleTime, tableName);

        for (Long stockId : stockIds) {

            double close =
                    repo.getClosePrice(stockId, tradeDate, candleTime, tableName);

            if (close == 0)
                continue;

            PreviousMacdValues prev =
                    repo.getPreviousMacdValues(stockId, tradeDate, candleTime, tableName);

            double fastEMA;
            double slowEMA;
            double macd;
            double signal;
            double histogram;

            //------------------------------------------------------
            // CASE 1: First time initialization (slow but correct)
            //------------------------------------------------------

            if (prev == null || prev.fastEMA == 0 || prev.slowEMA == 0) {

                List<Double> closes =
                        repo.getLastNCandlesCloses(
                                stockId,
                                tradeDate,
                                candleTime,
                                MIN_CANDLES,
                                tableName
                        );

                if (closes == null || closes.size() < MIN_CANDLES)
                    continue;

                fastEMA = closes.get(0);
                slowEMA = closes.get(0);

                macd = 0;
                signal = 0;
                histogram = 0;

                for (double c : closes) {

                    fastEMA = (c - fastEMA) * fastMultiplier + fastEMA;
                    slowEMA = (c - slowEMA) * slowMultiplier + slowEMA;

                    macd = fastEMA - slowEMA;

                    signal = (macd - signal) * signalMultiplier + signal;

                    histogram = macd - signal;
                }

            }

            //------------------------------------------------------
            // CASE 2: Incremental MACD (very fast)
            //------------------------------------------------------

            else {

                double prevFast = prev.fastEMA;
                double prevSlow = prev.slowEMA;
                double prevSignal = prev.signal;

                fastEMA = prevFast + fastMultiplier * (close - prevFast);
                slowEMA = prevSlow + slowMultiplier * (close - prevSlow);

                macd = fastEMA - slowEMA;

                signal = prevSignal + signalMultiplier * (macd - prevSignal);

                histogram = macd - signal;
            }

            repo.updateMacd(
                    conn,
                    stockId,
                    tradeDate,
                    candleTime,
                    fastEMA,
                    slowEMA,
                    macd,
                    signal,
                    histogram,
                    tableName   // ✅ NEW
            );
        }

        ts = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

        System.out.println("TimeStamp [:" + ts + "] ✅ End MACD Calculation | "
                + tradeDate + " " + candleTime + " | Table=" + tableName);
    }
}