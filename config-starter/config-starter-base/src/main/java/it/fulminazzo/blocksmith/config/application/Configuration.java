package it.fulminazzo.blocksmith.config.application;

import it.fulminazzo.blocksmith.config.ConfigurationFormat;
import org.jetbrains.annotations.NotNull;

import java.lang.annotation.*;

/**
 * Marks an application field to be initialized as a configuration bean by
 * loading raw data from a configuration source on disk.
 * If the source is not present, it will be extracted from the JAR resources.
 * <br>
 * Usage example:
 * <pre>{@code
 * public class MyApplication implements LifecycleApplication {
 *
 *     @Configuration(format = ConfigurationFormat.YAML, name = "config")
 *     private ConfigurationBean config;
 *
 *     // other components and method overrides
 *
 *     @Override
 *     public void onStartup() {
 *         // do something with config
 *     }
 *
 * }
 * }</pre>
 *
 * @see ConfigurationFormat
 * @see it.fulminazzo.blocksmith.config.ConfigurationAdapter
 * @see it.fulminazzo.blocksmith.application.LifecycleApplication
 */
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface Configuration {

    /**
     * Specifies the format of the configuration file.
     *
     * @return the format
     */
    @NotNull ConfigurationFormat format() default ConfigurationFormat.YAML;

    /**
     * Specifies the name of the configuration file.
     *
     * @return the name
     */
    @NotNull String name() default "config";

}
