package it.fulminazzo.blocksmith.broker.application;

import it.fulminazzo.blocksmith.application.LifecycleApplication;
import it.fulminazzo.blocksmith.broker.MessageBroker;
import it.fulminazzo.blocksmith.broker.MessageChannel;
import it.fulminazzo.blocksmith.broker.MessageChannelSettings;
import it.fulminazzo.blocksmith.broker.config.MessageBrokerConfig;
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
    private MessageBrokerConfig<?> brokerConfig;

    @Broker(dependsOn = "brokerConfig")
    private MessageBroker<MessageChannelSettings> broker;

    @Setter
    private MessageChannelSettings settings;

    @Channel(dependsOn = {"broker", "settings"})
    private MessageChannel messageChannel;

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
