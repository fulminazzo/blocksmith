package net.md_5.bungee.api.plugin;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import lombok.Getter;
import net.md_5.bungee.api.ProxyServer;

import java.io.File;
import java.util.logging.Logger;

/**
 * Shadow class of Bungeecord Plugin for unit testing purposes.
 */
@Getter
public class Plugin {
    @SuppressFBWarnings("UWF_UNWRITTEN_FIELD")
    private ProxyServer proxy;
    @SuppressFBWarnings("UWF_UNWRITTEN_FIELD")
    private Logger logger;
    @SuppressFBWarnings("UWF_UNWRITTEN_FIELD")
    private PluginDescription description;
    @SuppressFBWarnings("UWF_UNWRITTEN_FIELD")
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
