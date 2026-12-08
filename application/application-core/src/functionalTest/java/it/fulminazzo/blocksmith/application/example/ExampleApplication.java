package it.fulminazzo.blocksmith.application.example;

import it.fulminazzo.blocksmith.application.banner.BannerLines;
import it.fulminazzo.blocksmith.application.banner.BannerPhase;
import it.fulminazzo.blocksmith.application.banner.BannerPlaceholder;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

/**
 * Mock class representing the entrypoint of the application.
 */
@BannerLines(
        lines = "%name% successfully started v%my_version% in %startup_time%s!",
        phases = BannerPhase.STARTUP
)
public final class ExampleApplication extends ConfiguredApplication {

    @BannerPlaceholder("my_version")
    static final String VERSION = "1.0.0";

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
