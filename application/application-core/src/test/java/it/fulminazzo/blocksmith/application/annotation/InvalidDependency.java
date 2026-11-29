package it.fulminazzo.blocksmith.application.annotation;

import java.lang.annotation.*;

/**
 * Annotation with one invalid dependency field for testing purposes.
 */
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface InvalidDependency {

    /**
     * Gets the dependency.
     *
     * @return the dependency
     */
    int dependsOn();

}
