package it.fulminazzo.blocksmith.application.example;

import it.fulminazzo.blocksmith.application.ExtensionAnnotationHook;
import it.fulminazzo.blocksmith.application.ExtensionAnnotationRegister;
import org.jetbrains.annotations.NotNull;

import java.lang.annotation.Annotation;

/**
 * Registers the {@link ConfigAnnotation} annotation.
 */
public final class ConfigAnnotationRegister implements ExtensionAnnotationRegister {

    @Override
    public @NotNull ExtensionAnnotationHook onStartup() {
        return (_, c) -> c.set(new Config());
    }

    @Override
    public @NotNull ExtensionAnnotationHook onShutdown() {
        return (_, c) -> c.set(null);
    }

    @Override
    public @NotNull Class<? extends Annotation> getAnnotationType() {
        return ConfigAnnotation.class;
    }

}
