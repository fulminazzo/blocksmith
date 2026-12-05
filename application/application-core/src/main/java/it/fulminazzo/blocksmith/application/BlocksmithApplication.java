package it.fulminazzo.blocksmith.application;

import org.jetbrains.annotations.NotNull;

import java.lang.annotation.*;

/**
 * Marks a class as the application entry point.
 * <br>
 * Only <b>one</b> class in the entire project can be annotated with this annotation.
 */
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface BlocksmithApplication {

    /**
     * The name of the application.
     * <br>
     * If empty, the name of the project will be used instead.
     *
     * @return the name
     */
    @NotNull String name() default "";

    /**
     * The version of the application.
     * <br>
     * If empty, the version of the project will be used instead.
     *
     * @return the version
     */
    @NotNull String version() default "";

    /**
     * The description of the application.
     *
     * @return the description
     */
    @NotNull String description() default "";

    /**
     * The name of the developers that contributed on building the application.
     * <br>
     * If empty, the {@code groupId} of the project will be used instead.
     *
     * @return the authors
     */
    @NotNull String[] authors() default {};

    /**
     * The web site of the application.
     *
     * @return the website
     */
    @NotNull String website() default "";

    /**
     * The name of the <b>required</b> dependencies to run the application.
     * <br>
     * Without these dependencies, the application will not be able to run.
     *
     * @return the dependencies
     */
    @NotNull String[] dependencies() default {};

    /**
     * The name of the <b>optional</b> dependencies to run the application.
     * <br>
     * The application may be able to run even without these dependencies.
     *
     * @return the optional dependencies
     */
    @NotNull String[] optionalDependencies() default {};

}
