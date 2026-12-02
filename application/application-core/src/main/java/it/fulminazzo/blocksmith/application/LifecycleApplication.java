package it.fulminazzo.blocksmith.application;

/**
 * A special application that provides lifecycle hooks
 * for startup and shutdown of the application.
 *
 * @see Application
 */
public interface LifecycleApplication extends Application {

    /**
     * Function executed upon startup of the application.
     *
     * @throws ApplicationException if an error occurs during startup
     */
    void onStartup() throws ApplicationException;

    /**
     * Function executed upon shutdown of the application.
     *
     * @throws ApplicationException if an error occurs during shutdown
     */
    void onShutdown() throws ApplicationException;

}
