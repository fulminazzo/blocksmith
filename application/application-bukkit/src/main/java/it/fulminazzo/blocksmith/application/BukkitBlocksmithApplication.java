package it.fulminazzo.blocksmith.application;

import lombok.AccessLevel;
import lombok.Getter;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;

/**
 * Entry-point of a Bukkit plugin that binds with an application initializer
 * to handle the lifecycle of an application.
 *
 * @see LifecycleApplication
 * @see ApplicationInitializer
 */
public abstract class BukkitBlocksmithApplication extends JavaPlugin {
    @Getter(AccessLevel.PROTECTED)
    private final @NotNull LifecycleApplication application;
    private final @NotNull ApplicationInitializer initializer;
    private volatile boolean loadFailed;

    /**
     * Instantiates a new Bukkit blocksmith application.
     *
     * @param application the application to delegate to
     */
    public BukkitBlocksmithApplication(final @NotNull LifecycleApplication application) {
        this.application = application;
        this.initializer = new ApplicationInitializer(application);
    }

    @Override
    public void onLoad() {
        try {
            initializer.initialize();
        } catch (Exception e) {
            // normally, catching Exception is bad.
            // however, in this case, we want to catch all exceptions
            // because we want to log them nicely and then fail the application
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
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        try {
            initializer.start();
        } catch (Exception e) {
            // normally, catching Exception is bad.
            // however, in this case, we want to catch all exceptions
            // because we want to log them nicely and then fail the application
            logger.error("Could not start {}: {}", application.getFullName(), ApplicationErrorDisplayer.describe(e));
            logger.error("Disabling {} to prevent further errors.", application.getName());
            logger.debug("Startup failure details:", e);
            getServer().getPluginManager().disablePlugin(this);
        }
    }

    @Override
    public void onDisable() {
        Logger logger = application.getLogger();
        try {
            initializer.stop();
        } catch (ApplicationException e) {
            Throwable[] suppressed = e.getSuppressed();
            logger.error("{} errors occurred while disabling {}:", suppressed.length, application.getFullName());
            for (Throwable throwable : suppressed)
                logger.error(" - {}", ApplicationErrorDisplayer.describe(throwable));
            logger.debug("Shutdown failure details:", e);
        } catch (Exception e) {
            // normally, catching Exception is bad.
            // however, in this case, we want to catch all exceptions
            // because we want to log them nicely and then fail the application
            logger.error(
                    "Could not shutdown {}: {}",
                    application.getFullName(),
                    ApplicationErrorDisplayer.describe(e)
            );
            logger.debug("Shutdown failure details:", e);
        }
    }

}
