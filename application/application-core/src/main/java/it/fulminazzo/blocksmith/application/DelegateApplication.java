package it.fulminazzo.blocksmith.application;

import lombok.Setter;
import lombok.experimental.Delegate;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * An application implementation that delegates to another application.
 *
 * @see Application
 * @see IDelegateApplication
 */
public abstract class DelegateApplication implements IDelegateApplication {
    @Setter
    @Nullable Application delegate;

    @Delegate
    private @NotNull Application getDelegate() {
        if (delegate == null)
            throw new IllegalStateException("Delegate has not been initialized yet");
        return delegate;
    }

}
