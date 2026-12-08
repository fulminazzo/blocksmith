package it.fulminazzo.blocksmith.application.example;

import it.fulminazzo.blocksmith.application.banner.BannerLines;
import it.fulminazzo.blocksmith.application.banner.BannerPhase;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

/**
 * Mock class representing the entrypoint of the application.
 */
@BannerLines(
        lines = "%name% successfully started!",
        phases = BannerPhase.STARTUP
)
public final class ExampleApplication extends ConfiguredApplication {

    @Getter
    @DatabaseAnnotation(dependsOn = "config.database")
    private final @NotNull Database database = new Database();

    @Getter
    private boolean enabled;

    @Override
    public void onStartup() {
        enabled = true;
    }

    @Override
    public void onShutdown() {
        enabled = false;
    }

}
