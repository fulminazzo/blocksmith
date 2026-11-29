package it.fulminazzo.blocksmith.application.annotation;

/**
 * Annotation with one invalid dependency field for testing purposes.
 */
public @interface InvalidDependency {

    /**
     * Gets the dependency.
     *
     * @return the dependency
     */
    int dependsOn();

}
