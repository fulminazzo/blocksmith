package it.fulminazzo.blocksmith.data.application;

import it.fulminazzo.blocksmith.application.LifecycleApplication;
import it.fulminazzo.blocksmith.config.ConfigurationFormat;
import it.fulminazzo.blocksmith.config.application.Configuration;
import lombok.Getter;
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

    @Configuration(format = ConfigurationFormat.JSON, name = "application/configuration")
    private ConfigBean configBean;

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
        return new File("build/resources/functionalTest/test-application");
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
