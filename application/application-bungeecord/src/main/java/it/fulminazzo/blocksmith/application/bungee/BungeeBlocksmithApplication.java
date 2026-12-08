package it.fulminazzo.blocksmith.application.bungee;

import it.fulminazzo.blocksmith.application.ApplicationErrorDisplayer;
import it.fulminazzo.blocksmith.application.ApplicationException;
import it.fulminazzo.blocksmith.application.ApplicationInitializer;
import it.fulminazzo.blocksmith.application.LifecycleApplication;
import lombok.AccessLevel;
import lombok.Getter;
import net.md_5.bungee.api.plugin.Plugin;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;

/**
 * Entry-point of a Bungeecord plugin that binds with an application initializer
 * to handle the lifecycle of an application.
 * <br>
 * It is advised to be used in combination with {@link BungeeApplication}
 * to minimize the boilerplate code.
 * <br>
 * Usage example:
 * <ul>
 *     <li>the application class:
 *     <pre>{@code
 *     public class MyApplication extends DelegateApplication {
 *         // components here
 *
 *         @Override
 *         public void onStartup() {
 *             // startup logic
 *         }
 *
 *         @Override
 *         public void onShutdown() {
 *             // shutdown logic
 *         }
 *
 *     }
 *     }</pre>
 *     </li>the plugin main class:
 *     <pre>{@code
 *     public class MyPlugin extends BungeeBlocksmithApplication {
 *
 *         public MyPlugin() {
 *             super(new MyApplication());
 *             DelegateApplication application = (DelegateApplication) getApplication();
 *             application.setDelegate(new BungeeApplication(this));
 *         }
 *
 *     }
 *     }</pre>
 * </ul>
 *
 * @see LifecycleApplication
 * @see BungeeApplication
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
            return;
        }
        try {
            initializer.start();
        } catch (Exception e) {
            // normally, catching Exception is bad.
            // however, in this case, we want to catch all exceptions
            // because we want to log them nicely and then fail the application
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
        Logger logger = application.getLogger();
        try {
            initializer.stop();
        } catch (ApplicationException e) {
            Throwable[] suppressed = e.getSuppressed();
            if (suppressed.length > 0) {
                logger.error("{} errors occurred while disabling {}:", suppressed.length, application.getFullName());
                for (Throwable throwable : suppressed)
                    logger.error(" - {}", ApplicationErrorDisplayer.describe(throwable));
            } else
                logger.error(
                        "Could not cleanly shutdown {}: {}",
                        application.getFullName(),
                        ApplicationErrorDisplayer.describe(e)
                );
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
