package it.fulminazzo.blocksmith.config.application;

import it.fulminazzo.blocksmith.application.Application;
import it.fulminazzo.blocksmith.application.ApplicationException;
import it.fulminazzo.blocksmith.application.ExtensionAnnotationHook;
import it.fulminazzo.blocksmith.application.register.NullableComponentHookRegister;
import it.fulminazzo.blocksmith.config.ConfigurationAdapter;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.lang.annotation.Annotation;

/**
 * Register for {@link Configuration}.
 *
 * @see Configuration
 */
public final class ConfigurationHookRegister implements NullableComponentHookRegister {

    @Override
    public @NotNull ExtensionAnnotationHook onStartup() {
        return (context, component) -> {
            Configuration annotation = component.getAnnotation();
            Application application = context.getApplication();
            ConfigurationAdapter adapter = ConfigurationAdapter.newAdapter(
                    application.getLogger(),
                    annotation.format()
            );
            try {
                component.set(adapter.load(
                        application.getDataFolder(),
                        annotation.name(),
                        component.getType()
                ));
            } catch (IOException e) {
                throw new ApplicationException(e);
            }
        };
    }

    @Override
    public @NotNull Class<? extends Annotation> getAnnotationType() {
        return Configuration.class;
    }

}
