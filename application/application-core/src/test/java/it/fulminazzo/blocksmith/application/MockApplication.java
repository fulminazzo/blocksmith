package it.fulminazzo.blocksmith.application;

import it.fulminazzo.blocksmith.application.annotation.OneDependency;
import org.jetbrains.annotations.Nullable;

final class MockApplication extends ConfiguredApplication {

    @OneDependency(dependsOn = "config")
    @Nullable Object database;

    @Override
    public void onStartup() {
        // no logic, application for testing purposes
    }

    @Override
    public void onShutdown() {
        // no logic, application for testing purposes
    }

}
