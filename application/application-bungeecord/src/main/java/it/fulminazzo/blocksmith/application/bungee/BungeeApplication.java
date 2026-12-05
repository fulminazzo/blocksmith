package it.fulminazzo.blocksmith.application.bungee;

import it.fulminazzo.blocksmith.application.Application;
import it.fulminazzo.blocksmith.reflect.Reflect;
import lombok.Getter;
import net.md_5.bungee.api.plugin.Plugin;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.jul.JDK14LoggerAdapter;

import java.io.File;

/**
 * Application implementation that delegates to a {@link Plugin} instance.
 *
 * @see Application
 * @see BungeeBlocksmithApplication
 */
public final class BungeeApplication implements Application {
    private final @NotNull Plugin plugin;
    @Getter
    private final @NotNull Logger logger;

    /**
     * Instantiates a new Bungee application.
     *
     * @param plugin the plugin
     */
    public BungeeApplication(final @NotNull Plugin plugin) {
        this.plugin = plugin;
        this.logger = Reflect.on(JDK14LoggerAdapter.class).init(plugin.getLogger()).get();
    }

    @Override
    public @NotNull String getName() {
        return plugin.getDescription().getName();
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
        return (H) plugin.getProxy();
    }

}
