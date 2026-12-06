package it.fulminazzo.blocksmith.data.sql;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.util.Locale;

/**
 * Most commonly used SQL databases.
 * For each one of them, an optimization method is present in {@link RemoteDataSourceBuilder}.
 *
 * @see IDatabaseType
 * @see RemoteDataSourceBuilder
 */
@RequiredArgsConstructor
public enum DatabaseType implements IDatabaseType {
    MYSQL(3306, "com.mysql.cj.jdbc.Driver"),
    MARIADB(3306, "org.mariadb.jdbc.Driver"),
    POSTGRESQL(5432, "org.postgresql.Driver"),
    H2(90922, "org.h2.Driver"),
    SQLITE(-1, "org.sqlite.JDBC")
    ;

    @Getter
    private final int port;

    @Getter
    private final @NotNull String driverClass;

    @Override
    public @NotNull String getJdbcName() {
        return name().toLowerCase(Locale.ROOT);
    }

}
