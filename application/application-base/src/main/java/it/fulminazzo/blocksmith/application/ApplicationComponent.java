package it.fulminazzo.blocksmith.application;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.lang.annotation.Annotation;

/**
 * Represents a piece of an application necessary for its complete functioning.
 * <br>
 * Components are essentially fields in the main application class (or its inherited classes)
 * that may be used in other areas of the application: during startup, before shutdown, etc...
 * <br>
 * In order to make a field a component, it is necessary to annotate it with
 * a registered annotation. Check out {@link ExtensionAnnotationHook} and
 * {@link ExtensionAnnotationRegistry} for more.
 *
 * @see Application
 */
public interface ApplicationComponent {

    /**
     * Assuming the annotation of this component had a 'dependsOn' attribute,
     * this method will return the dependency that matches the given class.
     *
     * @param dependencyClass the class of the dependency to retrieve
     * @param <T>             the type of the dependency
     * @return the dependency
     * @throws ApplicationException if no such dependency could be found
     */
    <T> T getDependency(final @NotNull Class<T> dependencyClass) throws ApplicationException;

    /**
     * Gets the annotation used to mark this component.
     *
     * @return the annotation
     */
    <A extends Annotation> @NotNull A getAnnotation();

    /**
     * Gets the name of the component (the field name).
     *
     * @return the name
     */
    @NotNull String getName();

    /**
     * Gets the current value of the dependency.
     * Based on how it is defined, it may be {@code null}.
     *
     * @param <T> the type of the value
     * @return the value of the dependency
     */
    <T> T get();

    /**
     * Sets the value of the component.
     *
     * @param value the value to set
     */
    void set(final @Nullable Object value);

}
