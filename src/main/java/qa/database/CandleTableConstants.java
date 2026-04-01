package qa.database;

public class CandleTableConstants {
    public static final String MASTER_CANDLE_5M = "master_candle";
    public static final String MASTER_CANDLE_15M = "master_candle_15m";
    public static final String MASTER_CANDLE_1H = "master_candle_1h";

    public enum CandleTable {
        M5("master_candle"),
        M15("master_candle_15m"),
        H1("master_candle_1h");

        private final String table;

        CandleTable(String table) {
            this.table = table;
        }

        public String getTable() {
            return table;
        }
    }
}
