package it.fulminazzo.blocksmith.data.application;

import it.fulminazzo.blocksmith.application.ExtensionAnnotationHook;
import it.fulminazzo.blocksmith.application.register.CloseableNullableComponentHookRegister;
import it.fulminazzo.blocksmith.data.config.DataSourceConfig;
import it.fulminazzo.blocksmith.data.config.DataSourceFactories;
import org.jetbrains.annotations.NotNull;

import java.lang.annotation.Annotation;

/**
 * Register for {@link DataSource}.
 *
 * @see DataSource
 */
public final class DataSourceHookRegister implements CloseableNullableComponentHookRegister {

    @Override
    public @NotNull ExtensionAnnotationHook onStartup() {
        return (context, component) -> {
            DataSourceConfig configuration = component.getDependency(DataSourceConfig.class);
            component.set(DataSourceFactories.build(configuration));
        };
    }

    @Override
    public @NotNull Class<? extends Annotation> getAnnotationType() {
        return DataSource.class;
    }

}
