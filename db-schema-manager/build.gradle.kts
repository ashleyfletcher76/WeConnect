plugins {
    java
    application
}

val postgresVersion = "42.7.3"
val flywayVersion = "10.14.0"
val logbackClassic = "1.5.13"
val hikariCp = "5.1.0"
val flywayDatabasePostgresql = "10.14.0"

dependencies {
    implementation("org.flywaydb:flyway-core:$flywayVersion")
    implementation("org.flywaydb:flyway-database-postgresql:$flywayDatabasePostgresql")
    implementation("com.zaxxer:HikariCP:$hikariCp")
    implementation("org.postgresql:postgresql:$postgresVersion")
    implementation("org.slf4j:slf4j-api")
    runtimeOnly("ch.qos.logback:logback-classic:$logbackClassic")
}

application {
    mainClass.set("databaseschemamanager.Main")
}

tasks.register("prepareKotlinBuildScriptModel")