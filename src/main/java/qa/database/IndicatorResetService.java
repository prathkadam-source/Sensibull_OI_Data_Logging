package qa.database;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.time.LocalDate;

public class IndicatorResetService {

    public static String resolveTable(String tableName) {
        return switch (tableName) {
            case "master_candle", "master_candle_15m" , "master_candle_1h" -> tableName;
            default -> throw new IllegalArgumentException("Invalid table: " + tableName);
        };
    }

    public static void resetIndicators(
            DataSource dataSource,
            LocalDate startDate,
            LocalDate endDate,
            String tableName
    ) throws Exception {

        String resolvedTable = resolveTable(tableName);

        String sql =
                "UPDATE public." + resolvedTable + " mc " +
                        "SET " +
                        "sma_12 = NULL, " +
                        "histogram = NULL, " +
                        "fast_ema = NULL, " +
                        "slow_ema = NULL, " +
                        "macd = NULL, " +
                        "signal = NULL, " +

                        "histogram_candle_color = NULL, " +
                        "sma_12_of_histogram = NULL, " +
                        "prev_sma_12_of_histogram = NULL, " +
                        "second_prev_sma_12_of_histogram = NULL, " +
                        "is_histogram_candle_crossed_below_0 = NULL, " +
                        "is_histogram_candle_crossed_above_0 = NULL, " +

                        "histo_red_green_candle_combo_formed = NULL, " +
                        "is_red_candle_below_0_in_histo_r_g_combo = NULL, " +
                        "lowest_value_from_curr_r_g_combo_to_prev_g_r_combo = NULL, " +
                        "lowest_candle_date_from_curr_r_g_combo_to_prev_g_r_combo = NULL, " +
                        "lowest_candle_time_from_curr_r_g_combo_to_prev_g_r_combo = NULL, " +

                        "histo_green_red_candle_combo_formed = NULL, " +
                        "is_green_candle_above_0_in_histo_g_r_combo = NULL, " +
                        "highest_value_from_curr_g_r_combo_to_prev_r_g_combo = NULL, " +
                        "highest_candle_date_from_curr_g_r_combo_to_prev_r_g_combo = NULL, " +
                        "highest_candle_time_from_curr_g_r_combo_to_prev_r_g_combo = NULL, " +

                        "prev_lowest_value_from_curr_r_g_combo_to_prev_g_r_combo = NULL, " +
                        "prev_lowest_candle_date_from_curr_r_g_combo_to_prev_g_r_combo = NULL, " +
                        "prev_lowest_candle_time_from_curr_r_g_combo_to_prev_g_r_combo = NULL, " +

                        "prev_highest_value_from_curr_g_r_combo_to_prev_r_g_combo = NULL, " +
                        "prev_highest_candle_date_from_curr_g_r_combo_to_prev_r_g_combo = NULL, " +
                        "prev_highest_candle_time_from_curr_g_r_combo_to_prev_r_g_combo = NULL, " +

                        "prev_histogram = NULL, " +
                        "second_prev_histogram = NULL, " +
                        "prev_histogram_candle_color = NULL, " +

                        "supertrend_45_308 = NULL, " +
                        "supertrend_cndle_trend = NULL, " +

                        "buy_fvg_for_slot = NULL, " +
                        "sell_fvg_for_slot = NULL, " +
                        "buy_fvg_high = NULL, " +
                        "buy_fvg_low = NULL, " +
                        "sell_fvg_high = NULL, " +
                        "sell_fvg_low = NULL, " +

                        "buy_fvg_occurence_time_slot = NULL, " +
                        "buy_fvg_occurence_date = NULL, " +
                        "sell_fvg_occurence_time_slot = NULL, " +
                        "sell_fvg_occurence_date = NULL, " +

                        "buy_fvg_block_retesting_status = NULL, " +
                        "buy_fvg_block_retesting_time_slot = NULL, " +
                        "buy_fvg_block_retesting_date = NULL, " +

                        "sell_fvg_block_retesting_status = NULL, " +
                        "sell_fvg_block_retesting_time_slot = NULL, " +
                        "sell_fvg_block_retesting_date = NULL, " +

                        "is_buy_ifvg_exist = NULL, " +
                        "buy_ifvg_occurence_time_slot = NULL, " +
                        "buy_ifvg_occurence_date = NULL, " +

                        "is_sell_ifvg_exist = NULL, " +
                        "sell_ifvg_occurence_time_slot = NULL, " +
                        "sell_ifvg_occurence_date = NULL, " +

                        "buy_ifvg_block_retesting_status = NULL, " +
                        "buy_ifvg_block_retesting_time_slot = NULL, " +
                        "buy_ifvg_block_retesting_date = NULL, " +

                        "sell_ifvg_block_retesting_status = NULL, " +
                        "sell_ifvg_block_retesting_time_slot = NULL, " +
                        "sell_ifvg_block_retesting_date = NULL, " +

                        "is_buy_ifvg_failed = NULL, " +
                        "buy_ifvg_failed_time_slot = NULL, " +
                        "buy_ifvg_failed_date = NULL, " +

                        "is_sell_ifvg_failed = NULL, " +
                        "sell_ifvg_failed_time_slot = NULL, " +
                        "sell_ifvg_failed_date = NULL, " +

                        "prev_high = NULL, " +
                        "second_prev_high = NULL " +

                        "WHERE mc.trade_date >= ? " +
                        "AND mc.trade_date <= ?";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setObject(1, startDate);
            ps.setObject(2, endDate);

            int updated = ps.executeUpdate();

            System.out.println("✅ Indicator reset completed for table: "
                    + tableName + " | Rows affected: " + updated);
        }
    }
}