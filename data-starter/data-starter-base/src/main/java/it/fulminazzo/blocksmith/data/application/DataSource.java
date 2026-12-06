package it.fulminazzo.blocksmith.data.application;

import it.fulminazzo.blocksmith.data.config.DataSourceConfig;

import java.lang.annotation.*;

/**
 * Marks an application field to be initialized as a repository data source using the
 * {@link DataSourceConfig} found at the dependency path specified by {@link #dependsOn()}.
 * <br>
 * Usage example:
 * <pre>{@code
 * public class MyApplication implements LifecycleApplication {
 *     private DataSourceConfig dataSourceConfig = ...;
 *
 *     @DataSource(dependsOn = "dataSourceConfig")
 *     private RepositoryDataSource repositoryDataSource;
 *
 *     // other components and method overrides
 *
 *     @Override
 *     public void onStartup() {
 *         // do something with repositoryDataSource
 *     }
 *
 * }
 * }</pre>
 *
 * @see DataSourceConfig
 * @see it.fulminazzo.blocksmith.data.RepositoryDataSource
 * @see it.fulminazzo.blocksmith.application.LifecycleApplication
 */
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface DataSource {

    /**
     * Returns the path to the dependency that provides the configuration for this data source.
     * It is possible to specify:
     * <ul>
     *     <li>a field, with its name: {@code fieldName};</li>
     *     <li>a method, with its name followed by open and closed parenthesis: {@code methodName()};</li>
     *     <li>a field or method of a nested component, referenced with the dot notation:
     *     {@code component.fieldName}.</li>
     * </ul>
     *
     * @return the path to the dependency
     */
    String dependsOn();

}
