package it.fulminazzo.blocksmith.application.annotation;

import org.jetbrains.annotations.NotNull;

import java.lang.annotation.*;

/**
 * Annotation with many dependencies field for testing purposes.
 */
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface ManyDependencies {

    /**
     * Gets the dependencies.
     *
     * @return the dependencies
     */
    @NotNull String @NotNull [] dependsOn();

}
