package it.fulminazzo.blocksmith.application.banner;

import it.fulminazzo.blocksmith.application.Application;
import org.jetbrains.annotations.NotNull;

import java.lang.annotation.*;

/**
 * Annotation to define the lines of a banner and the phases in which they should be displayed.
 * <br>
 * It is possible to use placeholders wrapped in {@code %}. The default placeholders are:
 * <ul>
 *     <li>{@code %name%}: the name of the application ({@link Application#getName()});</li>
 *     <li>{@code %version%}: the version of the application ({@link Application#getVersion()});</li>
 *     <li>{@code %directory%}: the path to the directory of the application ({@link Application#getDataFolder()});</li>
 *     <li>{@code %startup_time%}: the time it took to start the application in seconds
 *     (only available at {@link BannerPhase#STARTUP});</li>
 *     <li>{@code %shutdown_time%}: the time it took to shut down the application in seconds
 *     (only available at {@link BannerPhase#SHUTDOWN});</li>
 * </ul>
 *
 * @see BannerPhase
 * @see BannerPlaceholder
 */
@Documented
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Repeatable(BannerLines.BannerLinesContainer.class)
public @interface BannerLines {

    /**
     * Gets the lines of the banner.
     *
     * @return the lines
     */
    @NotNull String[] lines();

    /**
     * Gets the phases in which the banner lines should be displayed.
     *
     * @return the phases
     */
    @NotNull BannerPhase[] phases();

    /**
     * A container for multiple {@link BannerLines} annotations.
     */
    @Documented
    @Target(ElementType.TYPE)
    @Retention(RetentionPolicy.RUNTIME)
    @interface BannerLinesContainer {

        /**
         * The value of the container.
         *
         * @return the value
         */
        BannerLines[] value();

    }

}
