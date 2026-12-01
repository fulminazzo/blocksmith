package it.fulminazzo.blocksmith.application.register;

import it.fulminazzo.blocksmith.application.ExtensionAnnotationHook;
import it.fulminazzo.blocksmith.application.ExtensionAnnotationRegistry;
import org.jetbrains.annotations.NotNull;

import java.lang.annotation.Annotation;

/**
 * Allows registering a custom annotation and its hooks in {@link ExtensionAnnotationRegistry} for a component.
 * <br>
 * Requires a {@code META-INF/services/it.fulminazzo.blocksmith.application.register.ComponentHookRegister} file
 * in order to be correctly loaded.
 */
public interface ComponentHookRegister {

    /**
     * Gets the hook to be executed on the component upon startup.
     *
     * @return the hook
     */
    @NotNull ExtensionAnnotationHook onStartup();

    /**
     * Gets the hook to be executed on the component upon shutdown.
     *
     * @return the hook
     */
    @NotNull ExtensionAnnotationHook onShutdown();

    /**
     * Gets the custom annotation type.
     *
     * @return the annotation type
     */
    @NotNull Class<? extends Annotation> getAnnotationType();

}
