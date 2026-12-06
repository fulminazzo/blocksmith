package it.fulminazzo.blocksmith.data.sql;

import com.zaxxer.hikari.HikariConfig;
import it.fulminazzo.blocksmith.validation.Validator;
import it.fulminazzo.blocksmith.validation.annotation.Port;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jooq.SQLDialect;

import java.util.Locale;
import java.util.Objects;
import java.util.concurrent.ExecutorService;

/**
 * A builder for {@link SqlDataSource} for host-port based databases.
 * <br>
 * Example usage:
 * <pre>{@code
 * SqlDataSource dataSource = SqlDataSource.builder()
 *        .username("username")
 *        .password("password")
 *        .database("test")
 *        .databaseType(databaseType)
 *        .host("0.0.0.0") // defaults to "127.0.0.1"
 *        .port(1337) // defaults to the port of the database type
 *        .mysql() // optimizations for MySQL/MariaDB
 *        .postgres() // optimizations for PostgreSQL
 *        .build();
 * }</pre>
 *
 * @see SqlDataSource
 * @see SqlDataSourceBuilder
 * @see H2DataSourceBuilder
 * @see SqliteDataSourceBuilder
 * @see RemoteDataSourceBuilder
 */
public final class RemoteDataSourceBuilder extends ASqlDataSourceBuilder<RemoteDataSourceBuilder> {
    private final @NotNull IDatabaseType databaseType;
    private @Nullable String host;
    private @Nullable Integer port;

    /**
     * Instantiates a new Remote data source builder.
     *
     * @param config       the config
     * @param database     the database
     * @param executor     the executor
     * @param databaseType the database type
     */
    RemoteDataSourceBuilder(
            final @NotNull HikariConfig config,
            final @Nullable String database,
            final @Nullable ExecutorService executor,
            final @NotNull IDatabaseType databaseType
    ) {
        super(config, database, executor);
        this.databaseType = databaseType;
        host("127.0.0.1").port(databaseType.getPort());
    }

    /**
     * Sets the host to connect to.
     * <br>
     * Default: {@code 127.0.0.1}
     *
     * @param host the host
     * @return this object (for method chaining)
     */
    public @NotNull RemoteDataSourceBuilder host(final @Nullable String host) {
        this.host = host;
        return this;
    }

    /**
     * Sets the port to connect to.
     * <br>
     * Default: {@link IDatabaseType#getPort()}
     *
     * @param port the port
     * @return this object (for method chaining)
     */
    public @NotNull RemoteDataSourceBuilder port(final @Nullable @Port Integer port) {
        if (port != null) {
            Validator.validateMethod(port);
            this.port = port;
        }
        return this;
    }

    /**
     * Sets the internal configuration for MySQL and MariaDB.
     *
     * @return this object (for method chaining)
     */
    public @NotNull RemoteDataSourceBuilder mysql() {
        return addDataSourceProperty("cachePrepStmts", true)
                .addDataSourceProperty("prepStmtCacheSize", 250)
                .addDataSourceProperty("prepStmtCacheSqlLimit", 2048)
                .addDataSourceProperty("useServerPrepStmts", true)
                .addDataSourceProperty("useLocalSessionState", true)
                .addDataSourceProperty("rewriteBatchedStatements", true)
                .addDataSourceProperty("cacheResultSetMetadata", true)
                .addDataSourceProperty("cacheServerConfiguration", true)
                .addDataSourceProperty("elideSetAutoCommits", true)
                .addDataSourceProperty("maintainTimeStats", false);
    }

    /**
     * Sets the internal configuration for Postgres.
     *
     * @return this object (for method chaining)
     */
    public @NotNull RemoteDataSourceBuilder postgres() {
        return addDataSourceProperty("tcpKeepAlive", true)
                .addDataSourceProperty("prepareThreshold", 5);
    }

    @Override
    public @NotNull SqlDataSource build() {
        try {
            Class.forName(databaseType.getDriverClass());
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException(String.format(
                    "Unable to find suitable driver class for database type '%s'. "
                            + "If this is a JAR file, ensure that the driver class has been included.",
                    databaseType
            ));
        }
        return super.build();
    }

    @Override
    protected @NotNull String getJdbcUrl() {
        return String.format("jdbc:%s://%s:%s/%s",
                databaseType.getJdbcName(),
                Objects.requireNonNull(host, "host has not been specified yet"),
                Objects.requireNonNull(port, "port has not been specified yet"),
                getDatabase()
        );
    }

    @Override
    protected @NotNull SQLDialect getSQLDialect() {
        String databaseName = databaseType.getJdbcName().toUpperCase(Locale.ROOT);
        try {
            return SQLDialect.valueOf(databaseName);
        } catch (IllegalArgumentException e) {
            if (databaseName.equals(DatabaseType.POSTGRESQL.name()))
                return SQLDialect.POSTGRES;
            else throw new IllegalArgumentException("Unsupported database type: " + databaseType.getJdbcName());
        }
    }

}
