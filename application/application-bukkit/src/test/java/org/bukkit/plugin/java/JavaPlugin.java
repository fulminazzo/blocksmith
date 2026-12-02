package org.bukkit.plugin.java;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import lombok.Getter;
import org.bukkit.Server;

/**
 * Shadow class of Bukkit JavaPlugin for unit testing purposes.
 */
@Getter
public class JavaPlugin {
    @SuppressFBWarnings("UWF_UNWRITTEN_FIELD")
    private String name;
    @SuppressFBWarnings("UWF_UNWRITTEN_FIELD")
    private Server server;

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
