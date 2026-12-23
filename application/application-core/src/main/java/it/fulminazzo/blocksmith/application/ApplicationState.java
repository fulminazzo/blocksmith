package it.fulminazzo.blocksmith.application;

/**
 * Identifies the current state of the application.
 */
enum ApplicationState {
    /**
     * The application has been created but not yet initialized.
     */
    CREATED,
    /**
     * The application is currently being initialized.
     */
    INITIALIZING,
    /**
     * The application has been initialized and is ready for startup.
     */
    INITIALIZED,
    /**
     * The application startup process has started and all the application components are currently being loaded.
     */
    LOADING_COMPONENTS,
    /**
     * All the application components have been loaded and the application is finalizing the startup process.
     */
    STARTING,
    /**
     * The application has been successfully started.
     */
    STARTED,
    /**
     * The application is currently being stopped.
     */
    STOPPING,
    /**
     * The application components are currently being unloaded.
     */
    UNLOADING_COMPONENTS

}
