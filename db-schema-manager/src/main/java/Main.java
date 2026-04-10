import com.zaxxer.hikari.HikariDataSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Main {

    private static final Logger logger = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {
        String jdbcUrl = requireConfig("DB_URL");
        String username = requireConfig("DB_USER");
        String password = requireConfig("DB_PASSWORD");

        String schema = getConfigOrDefault("DB_SCHEMA", "main_db");
        String migrationLocation = getConfigOrDefault("DB_MIGRATION_LOCATION", "classpath:db/migration");

        logger.info("Starting database schema manager");
        logger.info("Target schema: {}", schema);
        logger.info("Migration location: {}", migrationLocation);

        try (HikariDataSource dataSource = HikariConfigFactory.create(jdbcUrl, username, password)) {
            SchemaManager.migrateDatabase(dataSource, schema, migrationLocation);
            logger.info("Database migration completed successfully");
        } catch (Exception e) {
            logger.error("Database migration failed", e);
            System.exit(1);
        }
    }

    private static String requireConfig(String key) {
        String value = System.getenv(key);

        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Missing required environment variable: " + key);
        }

        return value;
    }

    private static String getConfigOrDefault(String key, String defaultValue) {
        String value = System.getenv(key);
        return (value == null || value.isBlank()) ? defaultValue : value;
    }
}