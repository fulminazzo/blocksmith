package it.fulminazzo.blocksmith.application.annotation;

import org.jetbrains.annotations.NotNull;

import java.lang.annotation.*;

/**
 * Annotation with one dependency field for testing purposes.
 */
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface OneDependency {

    /**
     * Gets the dependency.
     *
     * @return the dependency
     */
    @NotNull String dependsOn();

}
