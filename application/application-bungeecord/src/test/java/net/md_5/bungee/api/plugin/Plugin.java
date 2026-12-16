package net.md_5.bungee.api.plugin;

import lombok.Getter;
import net.md_5.bungee.api.ProxyServer;

import java.io.File;
import java.util.logging.Logger;

/**
 * Shadow class of Bungeecord Plugin for unit testing purposes.
 */
@Getter
public class Plugin {
    private ProxyServer proxy;
    private Logger logger;
    private PluginDescription description;
    private File dataFolder;

    /**
     * Loads the plugin.
     */
    public void onLoad() {
        // override to add functionality
    }

    /**
     * Enables the plugin.
     */
    public void onEnable() {
        // override to add functionality
    }

    /**
     * Disables the plugin.
     */
    public void onDisable() {
        // override to add functionality
    }

}
