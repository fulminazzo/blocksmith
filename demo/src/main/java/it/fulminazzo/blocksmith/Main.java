package it.fulminazzo.blocksmith;

import it.fulminazzo.blocksmith.application.BlocksmithApplication;
import it.fulminazzo.blocksmith.config.application.Configuration;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;

/**
 * The main class of the plugin.
 */
@BlocksmithApplication
public abstract class Main {

    @Getter
    @Configuration
    private @NotNull PluginConfig config;

    /**
     * Called upon plugin startup.
     */
    public void onStartup() {
        getLogger().info("{} v{} successfully started!", config.getPluginName(), config.getConfigVersion());
    }

    /**
     * The logger of the plugin.
     *
     * @return the logger
     */
    public abstract @NotNull Logger getLogger();

}
