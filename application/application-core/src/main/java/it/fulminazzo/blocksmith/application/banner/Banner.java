package it.fulminazzo.blocksmith.application.banner;

import org.jetbrains.annotations.NotNull;

import java.lang.annotation.*;

/**
 * A special annotation to <b>generate</b> an ASCII art banner for a Blocksmith application.
 * <br>
 * Over <b>400 fonts</b> are available and can be checked in the {@link Fonts} class.
 * <br>
 * Usage:
 * <pre>{@code
 * @Banner(
 *     text = "Blocksmith"
 *     font = Fonts."ANSI_SHADOW",
 *     postLines = "%name% v%version% started in %startup_time% seconds!"
 * )
 * public class MyApplication {
 *
 * }
 * }</pre>
 *
 * @see Fonts
 * @see BannerLines
 */
@Documented
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Repeatable(Banner.Banners.class)
public @interface Banner {

    /**
     * The text to display in the ASCII art.
     *
     * @return the text
     */
    @NotNull String text();

    /**
     * The font to use for the ASCII art (without the extension).
     *
     * @return the font name
     */
    @NotNull String font();

    /**
     * The phase in which the banner should be displayed.
     *
     * @return the phase
     */
    @NotNull BannerPhase phase() default BannerPhase.INITIALIZATION;

    /**
     * Lines to display before the banner.
     *
     * @return the lines
     */
    @NotNull String[] preLines() default {};

    /**
     * Lines to display after the banner.
     *
     * @return the lines
     */
    @NotNull String[] postLines() default {};

    /**
     * A container for multiple {@link Banner} annotations.
     */
    @Documented
    @Target(ElementType.TYPE)
    @Retention(RetentionPolicy.RUNTIME)
    @interface Banners {

        /**
         * The value of the container.
         *
         * @return the value
         */
        Banner[] value();

    }

}
