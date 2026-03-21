//package qa.technicalIndicators;
//
//import org.ta4j.core.BarSeries;
//import org.ta4j.core.BaseBarSeriesBuilder;
//import org.ta4j.core.BaseBar;
//import org.ta4j.core.indicators.EMAIndicator;
//import org.ta4j.core.indicators.MACDIndicator;
//import org.ta4j.core.indicators.helpers.ClosePriceIndicator;
//
//import org.ta4j.core.num.DecimalNum;
//import org.ta4j.core.num.DoubleNum;
//import qa.database.CandlePoint;
//import qa.database.MasterCandleRepository;
//
//import java.math.BigDecimal;
//import java.sql.Connection;
//import java.sql.Date;
//import java.sql.Time;
//import java.time.Duration;
//import java.time.LocalDateTime;
//import java.time.ZonedDateTime;
//import java.time.format.DateTimeFormatter;
//import java.util.List;
//
//public class Ta4j_Lib_Inbuild_Tech_Indicator {
//
//    private static final int FAST = 12;
//    private static final int SLOW = 26;
//    private static final int SIGNAL = 9;
//
//    private static final int MIN_CANDLES = 50;
//
//    private final MasterCandleRepository masterCandleRepo;
//
//    public Ta4j_Lib_Inbuild_Tech_Indicator(MasterCandleRepository repo) {
//        this.masterCandleRepo = repo;
//    }
//
//    /**
//     * MACD Histogram calculation for ALL stocks
//     * Called AFTER candle insertion + base SP execution
//     */
//    public void MacdCalculatorForHistogram(
//            Connection conn,
//            Date tradeDate,
//            Time candleTime
//    ) throws Exception {
//
//        String ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
//        System.out.println("TimeStamp [:" + ts + "] " + "➡ Start SP MacdCalculatorForHistogram at " + tradeDate + " " + candleTime);
//
//        // 1️⃣ Get all stocks for this candle slot
//        List<Long> stockIds =
//                masterCandleRepo.getAllStocksForSlot(tradeDate, candleTime);
//
//        for (Long stockId : stockIds) {
//
//            // 2️⃣ Fetch last 50 closes (oldest → newest)
//            List<Double> closes = masterCandleRepo.getLastNCandlesCloses(stockId, tradeDate, candleTime,MIN_CANDLES);
//            if (closes == null || closes.size() < MIN_CANDLES) {
//                continue;
//            }
//
//            ZonedDateTime time = ZonedDateTime.now().minusMinutes(5L * closes.size());
//
//            // 3️⃣ Build ta4j series
//            BarSeries series = new BaseBarSeriesBuilder()
//                    .withName("MACD_SERIES_" + stockId)
//                    .withNumTypeOf(DoubleNum::valueOf)   // 🔑 THIS FIXES IT
//                    .build();
//
//            for (Double close : closes) {
//                series.addBar(
//                        new BaseBar(
//                                Duration.ofMinutes(5),
//                                time,
//                                close,
//                                close,
//                                close,
//                                close,
//                                0
//                        )
//                );
//                time = time.plusMinutes(5);
//            }
//
//            // 4️⃣ MACD calculation
//            ClosePriceIndicator closePrice = new ClosePriceIndicator(series);
//            MACDIndicator macd = new MACDIndicator(closePrice, FAST, SLOW);
//            EMAIndicator signal = new EMAIndicator(macd, SIGNAL);
//
//            int lastIndex = series.getEndIndex();
//
//            double histogram =
//                    macd.getValue(lastIndex)
//                            .minus(signal.getValue(lastIndex))
//                            .doubleValue();
//
//            // 5️⃣ Update DB
//            masterCandleRepo.updateMacdHistogram(
//                    conn,
//                    stockId,
//                    tradeDate,
//                    candleTime,
//                    histogram
//            );
//
//        }
//        ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
//        System.out.println("TimeStamp [:" + ts + "] " + "✅ End SP MacdCalculatorForHistogram at " + tradeDate + " " + candleTime);
//    }
//}
