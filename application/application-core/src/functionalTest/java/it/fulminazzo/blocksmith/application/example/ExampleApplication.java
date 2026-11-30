package it.fulminazzo.blocksmith.application.example;

import it.fulminazzo.blocksmith.application.LifecycleApplication;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

/**
 * Mock class representing the entrypoint of the application.
 */
public final class ExampleApplication extends ConfiguredApplication implements LifecycleApplication {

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
