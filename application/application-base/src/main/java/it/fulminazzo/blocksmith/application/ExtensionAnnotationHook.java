package it.fulminazzo.blocksmith.application;

import org.jetbrains.annotations.NotNull;

/**
 * Represents a general function executed when requested by the application
 * on a specific component.
 *
 * @see ApplicationComponent
 * @see ApplicationContext
 */
@FunctionalInterface
public interface ExtensionAnnotationHook {

    /**
     * Executes the function.
     *
     * @param context   the context
     * @param component the component
     * @throws ApplicationException in case of any errors
     */
    void execute(
            final @NotNull ApplicationContext context,
            final @NotNull ApplicationComponent component
    ) throws ApplicationException;

}
