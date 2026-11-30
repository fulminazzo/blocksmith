package it.fulminazzo.blocksmith.application;

import lombok.AccessLevel;
import lombok.Getter;
import net.md_5.bungee.api.plugin.Plugin;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;

/**
 * Entry-point of a Bungeecord plugin that binds with an application initializer
 * to handle the lifecycle of an application.
 *
 * @see LifecycleApplication
 * @see ApplicationInitializer
 */
public abstract class BungeeBlocksmithApplication extends Plugin {
    @Getter(AccessLevel.PROTECTED)
    private final @NotNull LifecycleApplication application;
    private final @NotNull ApplicationInitializer initializer;
    private volatile boolean loadFailed;

    /**
     * Instantiates a new Bungee blocksmith application.
     *
     * @param application the application to delegate to
     */
    public BungeeBlocksmithApplication(final @NotNull LifecycleApplication application) {
        this.application = application;
        this.initializer = new ApplicationInitializer(application);
    }

    @Override
    public void onLoad() {
        try {
            initializer.initialize();
        } catch (ApplicationException e) {
            loadFailed = true;
            Logger logger = application.getLogger();
            logger.error(
                    "Could not initialize {}: {}",
                    application.getFullName(),
                    ApplicationErrorDisplayer.describe(e)
            );
            logger.debug("Initialization failure details:", e);
        }
    }

    @Override
    public void onEnable() {
        Logger logger = application.getLogger();
        if (loadFailed) {
            logger.error(
                    "Skipping the startup of {} because its initialization failed (see the errors above).",
                    application.getFullName()
            );
            return;
        }
        try {
            initializer.start();
        } catch (ApplicationException e) {
            logger.error("Could not start {}: {}", application.getFullName(), ApplicationErrorDisplayer.describe(e));
            logger.error(
                    "{} will stay loaded but functionality will be disabled until these errors are resolved.",
                    application.getFullName()
            );
            logger.debug("Startup failure details:", e);
        }
    }

    @Override
    public void onDisable() {
        try {
            initializer.stop();
        } catch (ApplicationException e) {
            Logger logger = application.getLogger();
            Throwable[] suppressed = e.getSuppressed();
            logger.error("{} errors occurred while disabling {}:", suppressed.length, application.getFullName());
            for (Throwable throwable : suppressed)
                logger.error(" - {}", ApplicationErrorDisplayer.describe(throwable));
            logger.debug("Shutdown failure details:", e);
        }
    }
    
}
