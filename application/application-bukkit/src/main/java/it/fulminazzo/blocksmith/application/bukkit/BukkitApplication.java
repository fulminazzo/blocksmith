package it.fulminazzo.blocksmith.application.bukkit;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import it.fulminazzo.blocksmith.application.Application;
import it.fulminazzo.blocksmith.reflect.Reflect;
import lombok.Getter;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.jul.JDK14LoggerAdapter;

import java.io.File;

/**
 * Application implementation that delegates to a {@link Plugin} instance.
 *
 * @see Application
 * @see BukkitBlocksmithApplication
 */
public final class BukkitApplication implements Application {
    private final @NotNull Plugin plugin;
    @Getter
    private final @NotNull Logger logger;

    /**
     * Instantiates a new Bukkit application.
     *
     * @param plugin the plugin
     */
    @SuppressFBWarnings("EI_EXPOSE_REP2")
    public BukkitApplication(final @NotNull Plugin plugin) {
        this.plugin = plugin;
        this.logger = Reflect.on(JDK14LoggerAdapter.class).init(plugin.getLogger()).get();
    }

    @Override
    public @NotNull String getName() {
        return plugin.getName();
    }

    @Override
    public @NotNull String getVersion() {
        return plugin.getDescription().getVersion();
    }

    @Override
    public @NotNull File getDataFolder() {
        return plugin.getDataFolder();
    }

    @SuppressWarnings("unchecked")
    @Override
    public @NotNull <H> H getHost() {
        return (H) plugin.getServer();
    }

}
