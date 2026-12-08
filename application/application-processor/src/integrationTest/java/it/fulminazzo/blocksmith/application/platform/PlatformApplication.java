package it.fulminazzo.blocksmith.application.platform;

import it.fulminazzo.blocksmith.application.Application;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.NonNull;
import org.slf4j.Logger;

import java.io.File;

/**
 * A mock application for testing purposes.
 */
@RequiredArgsConstructor
@Slf4j
public final class PlatformApplication implements Application {
    private final @NotNull PlatformBlocksmithApplication fulminazzoApplication;

    @Override
    public @NotNull String getName() {
        return "Fulminazzo";
    }

    @Override
    public @NotNull String getVersion() {
        return "1.0";
    }

    @Override
    public @NotNull File getDataFolder() {
        return new File("build/resources/integrationTest/fulminazzo-application");
    }

    @Override
    public @NotNull Logger getLogger() {
        return log;
    }

    @SuppressWarnings("unchecked")
    @Override
    public @NonNull <H> H getHost() {
        return (H) fulminazzoApplication;
    }

}
