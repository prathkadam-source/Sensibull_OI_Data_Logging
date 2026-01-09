//package qa.database;
//
//import java.time.LocalDate;
//import java.time.LocalTime;
//
//public class Candle {
//
//    public LocalDate tradeDate;
//    public LocalTime candleTime;
//    public String symbol;
//    public double open, high, low, close;
//    public long volume;
//}

package qa.database;

import java.time.LocalDate;
import java.time.LocalTime;

public record Candle(
//        String symbol,
        LocalDate tradeDate,
        LocalTime candleTime,
        double symbol_id,
        double open,
        double high,
        double low,
        double close,
        double volume
) {}
//
//package qa.database;
//
//import java.time.LocalDate;
//import java.time.LocalTime;
//
//public class Candle {
//
//    private final String symbol;
//    private final LocalDate tradeDate;
//    private final LocalTime candleTime;
//    private final double open;
//    private final double high;
//    private final double low;
//    private final double close;
//    private final double volume;
//
//    // 🔑 REQUIRED constructor
//    public Candle(
//            String symbol,
//            LocalDate tradeDate,
//            LocalTime candleTime,
//            double open,
//            double high,
//            double low,
//            double close,
//            double volume
//    ) {
//        this.symbol = symbol;
//        this.tradeDate = tradeDate;
//        this.candleTime = candleTime;
//        this.open = open;
//        this.high = high;
//        this.low = low;
//        this.close = close;
//        this.volume = volume;
//    }
//
//    // Getters
//    public String getSymbol() { return symbol; }
//    public LocalDate getTradeDate() { return tradeDate; }
//    public LocalTime getCandleTime() { return candleTime; }
//    public double getOpen() { return open; }
//    public double getHigh() { return high; }
//    public double getLow() { return low; }
//    public double getClose() { return close; }
//    public double getVolume() { return volume; }
//}
