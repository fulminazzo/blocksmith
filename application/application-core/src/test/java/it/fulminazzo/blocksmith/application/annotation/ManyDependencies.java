package it.fulminazzo.blocksmith.application.annotation;

import org.jetbrains.annotations.NotNull;

/**
 * Annotation with many dependencies field for testing purposes.
 */
public @interface ManyDependencies {

    /**
     * Gets the dependencies.
     *
     * @return the dependencies
     */
    @NotNull String @NotNull [] dependsOn();

}
