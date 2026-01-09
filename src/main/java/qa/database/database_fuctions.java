package qa.database;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import javax.sql.DataSource;

public class database_fuctions {

    public static HikariDataSource dataSource;

    public static DataSource getDataSource() {

        if (dataSource != null) {
            return dataSource;
        }

        HikariConfig config = new HikariConfig();

        // 🔑 PostgreSQL JDBC URL
        config.setJdbcUrl("jdbc:postgresql://localhost:5432/market_data");

        config.setUsername("postgres");
        config.setPassword("Pra!hamesh200287");

        // 🚀 Performance tuning
        config.setMaximumPoolSize(10);       // Enough for batch inserts
        config.setMinimumIdle(2);
        config.setIdleTimeout(600_000);       // 10 minutes
        config.setConnectionTimeout(30_000);  // 30 seconds
        config.setMaxLifetime(1_800_000);     // 30 minutes

        // ⚡ PostgreSQL optimizations
        config.addDataSourceProperty("reWriteBatchedInserts", "true");
        config.addDataSourceProperty("cachePrepStmts", "true");
        config.addDataSourceProperty("prepStmtCacheSize", "250");
        config.addDataSourceProperty("prepStmtCacheSqlLimit", "2048");

        // 🧠 Leak detection (enable in dev)
        config.setLeakDetectionThreshold(15_000);

        config.setPoolName("MarketData-HikariPool");

        dataSource = new HikariDataSource(config);
        return dataSource;
    }

    // Graceful shutdown
    public static void shutdown() {
        if (dataSource != null) {
            dataSource.close();
        }
    }
}

//public final class database_fuctions {
//
//    public static HikariDataSource dataSource;
//
//    static {
//        try {
//            HikariConfig config = new HikariConfig();
//
//            config.setJdbcUrl("jdbc:postgresql://localhost:5432/market_data");
//            config.setUsername("postgres");
//            config.setPassword("Pra!hamesh200287");
//
//            config.setDriverClassName("org.postgresql.Driver");
//
//            config.setMaximumPoolSize(10);
//            config.setMinimumIdle(2);
//            config.setConnectionTimeout(30000);
//            config.setIdleTimeout(600000);
//            config.setMaxLifetime(1800000);
//
//            config.setAutoCommit(false);
//
//            config.addDataSourceProperty("reWriteBatchedInserts", "true");
//            config.addDataSourceProperty("prepareThreshold", "3");
//            config.addDataSourceProperty("stringtype", "unspecified");
//            config.addDataSourceProperty("cachePrepStmts", "true");
//            config.addDataSourceProperty("prepStmtCacheSize", "250");
//            config.addDataSourceProperty("prepStmtCacheSqlLimit", "2048");
//
//            dataSource = new HikariDataSource(config);
//
//            System.out.println("✅ HikariCP initialized successfully");
//
//        } catch (Exception e) {
//            System.err.println("❌ HikariCP initialization failed");
//            e.printStackTrace();
//        }
//    }
//
//    private database_fuctions() {}
//
////    // Graceful shutdown
////    public static void shutdown() {
////        if (dataSource != null) {
////            dataSource.close();
////        }
////    }
//
//    public static DataSource getDataSource() {
//        return dataSource;
//    }
//}