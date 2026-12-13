package it.fulminazzo.blocksmith.application;

import it.fulminazzo.blocksmith.application.annotation.Empty;
import org.jetbrains.annotations.Nullable;

@SuppressWarnings("unused")
abstract class MockApplicationHelper extends DelegateApplication {

    @Empty
    @Nullable MockApplicationHelper instance;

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
