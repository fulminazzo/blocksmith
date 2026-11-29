package it.fulminazzo.blocksmith.application;

import lombok.Value;
import org.jetbrains.annotations.NotNull;

/**
 * Groups together two hooks that are executed at startup and shutdown of the application.
 *
 * @see ExtensionAnnotationHook
 */
@Value
public class LifecycleHooks {
    @NotNull ExtensionAnnotationHook onStartup;
    @NotNull ExtensionAnnotationHook onShutdown;

}
