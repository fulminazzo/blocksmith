package it.fulminazzo.blocksmith.application.example;

import org.jetbrains.annotations.NotNull;

import java.lang.annotation.*;

/**
 * Annotation used to mark {@link Database} fields.
 */
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface DatabaseAnnotation {

    /**
     * The component on which the database configuration depends on.
     * This should contain a {@link it.fulminazzo.blocksmith.application.example.Config.DatabaseConfig} object.
     *
     * @return the component name
     */
    @NotNull String dependsOn();

}
