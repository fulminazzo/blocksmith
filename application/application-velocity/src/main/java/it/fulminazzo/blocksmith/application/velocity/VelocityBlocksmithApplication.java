package it.fulminazzo.blocksmith.application.velocity;

import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.proxy.ProxyInitializeEvent;
import com.velocitypowered.api.event.proxy.ProxyShutdownEvent;
import com.velocitypowered.api.plugin.annotation.DataDirectory;
import com.velocitypowered.api.proxy.ProxyServer;
import it.fulminazzo.blocksmith.application.ApplicationErrorDisplayer;
import it.fulminazzo.blocksmith.application.ApplicationException;
import it.fulminazzo.blocksmith.application.ApplicationInitializer;
import it.fulminazzo.blocksmith.application.LifecycleApplication;
import lombok.AccessLevel;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;

import java.nio.file.Path;

/**
 * Entry-point of a Velocity plugin that binds with an application initializer
 * to handle the lifecycle of an application.
 * <br>
 * It is advised to be used in combination with {@link VelocityApplication}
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
 *     @Plugin(id = "myplugin", name = "MyPlugin", version = "1.0.0")
 *     public class MyPlugin extends VelocityBlocksmithApplication {
 *
 *         @Inject
 *         public MyPlugin(
 *             ProxyServer server,
 *             Logger logger,
 *             @DataDirectory Path dataDirectory
 *         ) {
 *             super(new MyApplication(), server, logger, dataDirectory);
 *             DelegateApplication application = (DelegateApplication) getApplication();
 *             application.setDelegate(new VelocityApplication("MyPlugin", "1.0.0", this));
 *         }
 *
 *     }
 *     }</pre>
 * </ul>
 *
 * @see LifecycleApplication
 * @see VelocityApplication
 * @see ApplicationInitializer
 */
@SuppressWarnings("checkstyle:MissingJavadocMethod") // for events
public abstract class VelocityBlocksmithApplication {
    @Getter(AccessLevel.PROTECTED)
    private final @NotNull LifecycleApplication application;
    private final @NotNull ApplicationInitializer initializer;

    @Getter
    private final @NotNull ProxyServer server;
    @Getter
    private final @NotNull Logger logger;
    @Getter
    private final @NotNull Path dataDirectory;

    private volatile boolean loadFailed;

    /**
     * Instantiates a new Velocity blocksmith application.
     *
     * @param application the application to delegate to
     */
    public VelocityBlocksmithApplication(
            final @NotNull LifecycleApplication application,
            final @NotNull ProxyServer server,
            final @NotNull Logger logger,
            final @NotNull @DataDirectory Path dataDirectory
    ) {
        this.application = application;
        this.initializer = new ApplicationInitializer(application);

        this.server = server;
        this.logger = logger;
        this.dataDirectory = dataDirectory;
    }

    @Subscribe
    public void on(final @NotNull ProxyInitializeEvent event) {
        load();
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

    @Subscribe
    public void on(final @NotNull ProxyShutdownEvent event) {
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

    /**
     * Loads the application.
     */
    void load() {
        try {
            if (!initializer.isInitialized()) initializer.initialize();
        } catch (Exception e) {
            // normally, catching Exception is bad.
            // however, in this case, we want to catch all exceptions
            // because we want to log them nicely and then fail the application
            loadFailed = true;
            logger.error(
                    "Could not initialize {}: {}",
                    application.getClass().getName(),
                    ApplicationErrorDisplayer.describe(e)
            );
            logger.debug("Initialization failure details:", e);
        }
    }

}
