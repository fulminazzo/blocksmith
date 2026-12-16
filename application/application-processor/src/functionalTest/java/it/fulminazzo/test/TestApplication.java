package it.fulminazzo.test;

import it.fulminazzo.blocksmith.application.BlocksmithApplication;
import org.slf4j.Logger;

/**
 * Identifies the test application.
 */
@BlocksmithApplication
public abstract class TestApplication {

    /**
     * Gets the name.
     *
     * @return the name
     */
    public abstract String getName();

    /**
     * Gets the logger.
     *
     * @return the logger
     */
    public abstract Logger getLogger();

    /**
     * Code executed on startup.
     */
    public void onStartup() {
        getLogger().info("{} successfully started", getName());
    }

}
