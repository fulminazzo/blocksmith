package it.fulminazzo.blocksmith.application;

import lombok.AccessLevel;
import lombok.Setter;
import lombok.experimental.Delegate;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Main entrypoint for a Blocksmith application.
 */
public abstract class BlocksmithApplication implements Application {
    @Setter(AccessLevel.PACKAGE)
    @Nullable Application delegate;

    /**
     * Function executed upon startup of the application.
     *
     * @throws ApplicationException if an error occurs during startup
     */
    public abstract void onStartup() throws ApplicationException;

    /**
     * Function executed upon shutdown of the application.
     *
     * @throws ApplicationException if an error occurs during shutdown
     */
    public abstract void onShutdown() throws ApplicationException;

    @Delegate
    private @NotNull Application getDelegate() {
        if (delegate == null)
            throw new IllegalStateException("Delegate has not been initialized yet");
        return delegate;
    }

}
