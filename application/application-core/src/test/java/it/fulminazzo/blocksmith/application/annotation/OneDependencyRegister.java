package it.fulminazzo.blocksmith.application.annotation;

import it.fulminazzo.blocksmith.application.ExtensionAnnotationHook;
import it.fulminazzo.blocksmith.application.ExtensionAnnotationRegister;
import org.jetbrains.annotations.NotNull;

import java.lang.annotation.Annotation;

/**
 * An extension annotation register for {@link OneDependency}.
 *
 * @see OneDependency
 */
public final class OneDependencyRegister implements ExtensionAnnotationRegister {

    @Override
    public @NotNull ExtensionAnnotationHook onStartup() {
        return (_, _) -> {
        };
    }

    @Override
    public @NotNull ExtensionAnnotationHook onShutdown() {
        return (_, _) -> {
        };
    }

    @Override
    public @NotNull Class<? extends Annotation> getAnnotationType() {
        return OneDependency.class;
    }

}
