package it.fulminazzo.blocksmith.application;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import it.fulminazzo.blocksmith.application.annotation.Empty;

@SuppressWarnings("unused")
final class RepeatedFieldApplication extends ConfiguredApplication {

    @Empty
    @SuppressFBWarnings("URF_UNREAD_FIELD")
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
