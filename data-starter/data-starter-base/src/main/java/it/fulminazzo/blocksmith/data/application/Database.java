package it.fulminazzo.blocksmith.data.application;

import it.fulminazzo.blocksmith.data.RepositoryDataSource;
import it.fulminazzo.blocksmith.data.RepositorySettings;

import java.lang.annotation.*;

/**
 * Marks an application field to be initialized as a repository using
 * the {@link RepositoryDataSource} and the {@link RepositorySettings}
 * found at the component paths specified by {@link #dependsOn()}.
 * <br>
 * Usage example:
 * <pre>{@code
 * public class MyApplication implements Application {
 *     private RepositoryDataSource repositoryDataSource;
 *     private RepositorySettings repositorySettings;
 *
 *     @Database(dependsOn = {"repositoryDataSource", "repositorySettings"}, entityType = User.class)
 *     private Repository repository;
 *
 *     // other components and method overrides
 *
 *     @Override
 *     void onStartup() {
 *         // do something with repository
 *     }
 *
 * }
 * }</pre>
 *
 * @see RepositoryDataSource
 * @see RepositorySettings
 * @see it.fulminazzo.blocksmith.application.Application
 */
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface Database {

    /**
     * Returns the paths to the components that provide the data source and the settings for this repository.
     * Path segments are separated by dots and may refer to fields or methods, including members of nested components.
     *
     * @return the paths to the components
     */
    String[] dependsOn();

    /**
     * Gets the type of the entities that this repository manages.
     *
     * @return the entity type
     */
    Class<?> entityType();

}
