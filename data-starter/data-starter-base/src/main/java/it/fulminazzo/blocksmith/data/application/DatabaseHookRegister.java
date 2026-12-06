package it.fulminazzo.blocksmith.data.application;

import it.fulminazzo.blocksmith.application.ExtensionAnnotationHook;
import it.fulminazzo.blocksmith.application.register.NullableComponentHookRegister;
import it.fulminazzo.blocksmith.data.RepositoryDataSource;
import it.fulminazzo.blocksmith.data.RepositorySettings;
import it.fulminazzo.blocksmith.reflect.Reflect;
import org.jetbrains.annotations.NotNull;

import java.lang.annotation.Annotation;

/**
 * Register for {@link Database}.
 *
 * @see Database
 */
public final class DatabaseHookRegister implements NullableComponentHookRegister {

    // FIXME: in mainstream branch
    private static final @NotNull String ALL_REPOSITORY_SETTINGS_CLASS_PATH =
            RepositorySettings.class.getPackageName() + "." + "All" + RepositorySettings.class.getSimpleName();

    @SuppressWarnings({"rawtypes", "unchecked"})
    @Override
    public @NotNull ExtensionAnnotationHook onStartup() {
        return (context, component) -> {
            RepositoryDataSource dataSource = component.getDependency(RepositoryDataSource.class);
            RepositorySettings settings = component.getDependency(RepositorySettings.class);

            // FIXME: in mainstream branch
            if (settings.getClass().getName().equals(ALL_REPOSITORY_SETTINGS_CLASS_PATH))
                settings = Reflect.on(settings).invoke("getRepositorySettings", dataSource).get();

            Class<?> entityType = ((Database) component.getAnnotation()).entityType();
            component.set(dataSource.newRepository(entityType, settings));
        };
    }

    @Override
    public @NotNull Class<? extends Annotation> getAnnotationType() {
        return Database.class;
    }

}
