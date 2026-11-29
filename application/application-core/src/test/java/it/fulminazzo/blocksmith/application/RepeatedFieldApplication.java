package it.fulminazzo.blocksmith.application;

import it.fulminazzo.blocksmith.application.annotation.Empty;

final class RepeatedFieldApplication extends ConfiguredApplication {

    @Empty
    boolean debug = false;

    @Override
    public void onStartup() {
        // no logic, application for testing purposes
    }

    @Override
    public void onShutdown() {
        // no logic, application for testing purposes
    }

}
