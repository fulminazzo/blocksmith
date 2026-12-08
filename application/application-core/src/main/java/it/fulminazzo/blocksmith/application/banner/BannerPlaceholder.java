package it.fulminazzo.blocksmith.application.banner;

import org.jetbrains.annotations.NotNull;

import java.lang.annotation.*;

/**
 * Marks a field or method as a <b>replacement</b> for a placeholder in a banner line.
 * <br>
 * Placeholders are special strings marked by a {@code %} prefix and suffix
 * and is replaced at runtime by the value of the field or returned by the method.
 * <br>
 * For example:
 * <pre>{@code
 * @BannerLines(
 *     lines = "Hello, my name is %name%!",
 *     phases = BannerPhase.INITIALIZATION
 * )
 * public class MyApplication {
 *
 *     @BannerPlaceholder("name")
 *     private String name = "John";
 *
 *     // or, equivalently
 *
 *     @BannerPlaceholder("name")
 *     private String getName() {
 *         return "John";
 *     }
 *
 * }
 * }</pre>
 *
 * @see BannerPhase
 * @see BannerLines
 */
@Documented
@Target({ElementType.FIELD, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Repeatable(BannerPlaceholder.BannerPlaceholders.class)
public @interface BannerPlaceholder {

    /**
     * The name of the placeholder.
     *
     * @return the name
     */
    @NotNull String value();

    /**
     * Gets the phases in which the placeholder should be valid.
     *
     * @return the phases
     */
    @NotNull BannerPhase[] phases() default {BannerPhase.INITIALIZATION, BannerPhase.STARTUP, BannerPhase.SHUTDOWN};

    /**
     * A container for multiple {@link BannerPlaceholder} annotations.
     */
    @Documented
    @Target({ElementType.FIELD, ElementType.METHOD})
    @Retention(RetentionPolicy.RUNTIME)
    @interface BannerPlaceholders {

        /**
         * The value of the container.
         *
         * @return the value
         */
        BannerPlaceholder[] value();

    }

}
