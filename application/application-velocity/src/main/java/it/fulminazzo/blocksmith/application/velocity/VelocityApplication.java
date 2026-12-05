package it.fulminazzo.blocksmith.application.velocity;

import it.fulminazzo.blocksmith.application.Application;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Value;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;

import java.io.File;

/**
 * Application implementation that delegates to a {@link VelocityBlocksmithApplication} instance.
 *
 * @see Application
 * @see VelocityBlocksmithApplication
 */
@Value
@RequiredArgsConstructor
public class VelocityApplication implements Application {
    @Getter
    @NotNull String name;
    @Getter
    @NotNull String version;
    @NotNull VelocityBlocksmithApplication plugin;

    @Override
    public @NotNull File getDataFolder() {
        return plugin.getDataDirectory().toFile();
    }

    @Override
    public @NotNull Logger getLogger() {
        return plugin.getLogger();
    }

    @SuppressWarnings("unchecked")
    @Override
    public @NotNull <H> H getHost() {
        return (H) plugin.getServer();
    }

}
