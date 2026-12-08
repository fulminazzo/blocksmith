package it.fulminazzo.blocksmith.application.banner;

/**
 * Identifies the time when to show the application banner.
 */
public enum BannerPhase {
    /**
     * Upon startup, before doing the startup logic.
     */
    INITIALIZATION,
    /**
     * After a successful startup.
     */
    STARTUP,
    /**
     * Upon shutdown, before doing the shutdown logic.
     */
    SHUTDOWN

}
