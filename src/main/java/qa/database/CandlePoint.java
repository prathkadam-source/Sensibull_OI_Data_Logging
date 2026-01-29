package qa.database;
import java.time.ZonedDateTime;

public class CandlePoint {

    private final ZonedDateTime time;
    private final double close;

    public CandlePoint(ZonedDateTime time, double close) {
        this.time = time;
        this.close = close;
    }

    public ZonedDateTime getTime() {
        return time;
    }

    public double getClose() {
        return close;
    }
}