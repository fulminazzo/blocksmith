package it.fulminazzo.test;

import it.fulminazzo.blocksmith.application.BlocksmithApplication;
import it.fulminazzo.blocksmith.application.banner.Banner;
import org.slf4j.Logger;

/**
 * Identifies the test application.
 */
@BlocksmithApplication
@Banner(
        text = "TestApplication",
        font = "ANSI Shadow",
        postLines = "%name% v%version% started in %startup_time%s!"
)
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
