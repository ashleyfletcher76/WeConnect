import javax.sql.DataSource;
import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.output.MigrateResult;
import org.flywaydb.core.api.output.ValidateResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class SchemaManager {

    private static final Logger logger = LoggerFactory.getLogger(SchemaManager.class);

    private SchemaManager() {
        // utility class
    }

    public static void migrateDatabase(DataSource dataSource, String schema, String migrationLocation) {
        logger.info("Preparing Flyway for schema '{}'", schema);

        Flyway flyway = Flyway.configure()
                .dataSource(dataSource)
                .defaultSchema(schema)
                .locations(migrationLocation)
                .group(true)
                .outOfOrder(false)
                .validateMigrationNaming(true)
                .sqlMigrationPrefix("V_")
                .cleanDisabled(true)
                .loggers("slf4j")
                .load();

        ValidateResult validationResult = flyway.validateWithResult();

        if (!validationResult.validationSuccessful) {
            logger.error("Flyway validation failed");

            validationResult.invalidMigrations.forEach(invalidMigration -> {
                logger.error("Invalid migration detected:");
                logger.error("  version: {}", invalidMigration.version);
                logger.error("  path: {}", invalidMigration.filepath);
                logger.error("  description: {}", invalidMigration.description);
                logger.error("  error message: {}", invalidMigration.errorDetails.errorMessage);
            });

            throw new IllegalStateException("Flyway validation failed. Migration aborted.");
        }

        logger.info("Flyway validation passed");

        MigrateResult migrationResult = flyway.migrate();

        logger.info("Flyway migration finished. Migrations executed: {}", migrationResult.migrationsExecuted);
        logger.info("Target schema version: {}", migrationResult.targetSchemaVersion);
    }
}