package it.fulminazzo.blocksmith.data.application;

import it.fulminazzo.blocksmith.data.config.DataSourceConfig;

import java.lang.annotation.*;

/**
 * Marks an application field to be initialized as a repository data source using the
 * {@link DataSourceConfig} found at the component path specified by {@link #dependsOn()}.
 * <br>
 * Usage example:
 * <pre>{@code
 * public class MyApplication implements Application {
 *     private DataSourceConfig dataSourceConfig = ...;
 *
 *     @DataSource(dependsOn = "dataSourceConfig")
 *     private RepositoryDataSource repositoryDataSource;
 *
 *     // other components and method overrides
 *
 *     @Override
 *     void onStartup() {
 *         // do something with repositoryDataSource
 *     }
 *
 * }
 * }</pre>
 *
 * @see DataSourceConfig
 * @see it.fulminazzo.blocksmith.data.RepositoryDataSource
 * @see it.fulminazzo.blocksmith.application.Application
 */
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface DataSource {

    /**
     * Returns the path to the component that provides the configuration for this data source.
     * Path segments are separated by dots and may refer to fields or methods, including members of nested components.
     *
     * @return the path to the component
     */
    String dependsOn();

}
