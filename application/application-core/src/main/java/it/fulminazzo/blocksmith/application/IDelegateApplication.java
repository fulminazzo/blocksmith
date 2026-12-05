package it.fulminazzo.blocksmith.application;

import org.jetbrains.annotations.NotNull;

/**
 * An application implementation that delegates to another application.
 *
 * @see Application
 * @see DelegateApplication
 */
public interface IDelegateApplication extends LifecycleApplication {

    /**
     * Sets the delegate.
     *
     * @param delegate the delegate
     */
    void setDelegate(final @NotNull Application delegate);

}
