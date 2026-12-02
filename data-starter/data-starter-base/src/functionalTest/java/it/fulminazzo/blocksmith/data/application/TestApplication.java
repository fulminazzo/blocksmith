package it.fulminazzo.blocksmith.data.application;

import it.fulminazzo.blocksmith.application.LifecycleApplication;
import it.fulminazzo.blocksmith.data.Repository;
import it.fulminazzo.blocksmith.data.RepositoryDataSource;
import it.fulminazzo.blocksmith.data.RepositorySettings;
import it.fulminazzo.blocksmith.data.User;
import it.fulminazzo.blocksmith.data.config.DataSourceConfig;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;

import java.io.File;

/**
 * Mock application for testing purposes.
 */
@Getter
@Slf4j
public final class TestApplication implements LifecycleApplication {

    @Setter
    private DataSourceConfig dataSourceConfig;

    @DataSource(dependsOn = "dataSourceConfig")
    private RepositoryDataSource<RepositorySettings> dataSource;

    @Setter
    private RepositorySettings settings;

    @Database(dependsOn = {"dataSource", "settings"}, entityType = User.class)
    private Repository<User, Long> repository;

    @Override
    public void onStartup() {
        // no logic, testing purposes only
    }

    @Override
    public void onShutdown() {
        // no logic, testing purposes only
    }

    @Override
    public @NotNull String getName() {
        return "TestApplication";
    }

    @Override
    public @NotNull String getVersion() {
        return "1.0";
    }

    @Override
    public @NotNull File getDataFolder() {
        throw new UnsupportedOperationException();
    }

    @Override
    public @NotNull Logger getLogger() {
        return log;
    }

    @Override
    public @NotNull <H> H getHost() {
        throw new UnsupportedOperationException();
    }

}
