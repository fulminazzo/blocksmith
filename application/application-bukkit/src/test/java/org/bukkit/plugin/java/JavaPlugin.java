package org.bukkit.plugin.java;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.Server;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.generator.ChunkGenerator;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.PluginDescriptionFile;
import org.bukkit.plugin.PluginLoader;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.File;
import java.io.InputStream;
import java.util.List;
import java.util.logging.Logger;

/**
 * Shadow class of Bukkit JavaPlugin for unit testing purposes.
 */
@Getter
@Setter
public class JavaPlugin implements Plugin {
    private final Logger logger = Logger.getLogger(JavaPlugin.class.getName());
    private final File dataFolder = null;
    private final PluginDescriptionFile description = null;
    private final FileConfiguration config = null;
    @SuppressFBWarnings("SS_SHOULD_BE_STATIC")
    private final boolean enabled = false;
    private final PluginLoader pluginLoader = null;
    
    private String name;
    private Server server;
    private boolean naggable;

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

    @Override
    public void saveConfig() {

    }

    @Override
    public void saveDefaultConfig() {

    }

    @Override
    public void saveResource(final @NotNull String resourcePath, final boolean replace) {

    }

    @Override
    public void reloadConfig() {

    }

    @Override
    public boolean onCommand(
            final @NotNull CommandSender sender,
            final @NotNull Command command, 
            final @NotNull String label,
            final @NotNull String[] args
    ) {
        return false;
    }

    @Override
    public @Nullable List<String> onTabComplete(
            final @NotNull CommandSender sender,
            final @NotNull Command command, 
            final @NotNull String alias, 
            final @NotNull String[] args
    ) {
        return List.of();
    }

    @Override
    public @Nullable ChunkGenerator getDefaultWorldGenerator(
            final @NotNull String worldName,
            final @Nullable String id
    ) {
        return null;
    }

    @Override
    public @Nullable InputStream getResource(final @NotNull String filename) {
        return null;
    }

}
