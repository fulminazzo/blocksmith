package it.fulminazzo.blocksmith.application;

import org.jetbrains.annotations.Nullable;

final class MockApplication extends BlocksmithApplication {

    @Nullable MockConfig config;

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
