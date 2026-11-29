package it.fulminazzo.blocksmith.application.annotation;

import org.jetbrains.annotations.NotNull;

/**
 * Annotation with one dependency field for testing purposes.
 */
public @interface OneDependency {

    /**
     * Gets the dependency.
     *
     * @return the dependency
     */
    @NotNull String dependsOn();

}
