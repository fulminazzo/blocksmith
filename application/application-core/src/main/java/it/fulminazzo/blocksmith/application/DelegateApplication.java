package it.fulminazzo.blocksmith.application;

import lombok.AccessLevel;
import lombok.Setter;
import lombok.experimental.Delegate;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * An application implementation that delegates to another application.
 *
 * @see Application
 */
public abstract class DelegateApplication implements Application {
    @Setter(AccessLevel.PACKAGE)
    @Nullable Application delegate;

    @Delegate
    private @NotNull Application getDelegate() {
        if (delegate == null)
            throw new IllegalStateException("Delegate has not been initialized yet");
        return delegate;
    }

}
