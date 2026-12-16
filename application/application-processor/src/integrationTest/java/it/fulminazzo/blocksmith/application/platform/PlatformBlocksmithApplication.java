package it.fulminazzo.blocksmith.application.platform;

import it.fulminazzo.blocksmith.application.LifecycleApplication;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

/**
 * Mock BlocksmithApplication implementation for testing purposes.
 */
@RequiredArgsConstructor
public abstract class PlatformBlocksmithApplication {
    @Getter(AccessLevel.PROTECTED)
    private final @NotNull LifecycleApplication application;

}
