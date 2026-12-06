package it.fulminazzo.blocksmith.data.application;

import it.fulminazzo.blocksmith.data.RepositoryDataSource;
import it.fulminazzo.blocksmith.data.RepositorySettings;

import java.lang.annotation.*;

/**
 * Marks an application field to be initialized as a repository using
 * the {@link RepositoryDataSource} and the {@link RepositorySettings}
 * found at the dependency paths specified by {@link #dependsOn()}.
 * <br>
 * Usage example:
 * <pre>{@code
 * public class MyApplication implements LifecycleApplication {
 *     private RepositoryDataSource repositoryDataSource;
 *     private RepositorySettings repositorySettings;
 *
 *     @Database(dependsOn = {"repositoryDataSource", "repositorySettings"}, entityType = User.class)
 *     private Repository repository;
 *
 *     // other components and method overrides
 *
 *     @Override
 *     public void onStartup() {
 *         // do something with repository
 *     }
 *
 * }
 * }</pre>
 *
 * @see RepositoryDataSource
 * @see RepositorySettings
 * @see it.fulminazzo.blocksmith.application.LifecycleApplication
 */
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface Database {

    /**
     * Returns the paths to the dependencies that provide the data source and the settings for this repository.
     * It is possible to specify:
     * <ul>
     *     <li>a field, with its name: {@code fieldName};</li>
     *     <li>a method, with its name followed by open and closed parenthesis: {@code methodName()};</li>
     *     <li>a field or method of a nested component, referenced with the dot notation:
     *     {@code component.fieldName}.</li>
     * </ul>
     *
     * @return the paths to the dependencies
     */
    String[] dependsOn();

    /**
     * Gets the type of the entities that this repository manages.
     *
     * @return the entity type
     */
    Class<?> entityType();

}
