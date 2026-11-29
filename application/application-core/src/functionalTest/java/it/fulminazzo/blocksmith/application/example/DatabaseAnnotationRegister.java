package it.fulminazzo.blocksmith.application.example;

import it.fulminazzo.blocksmith.application.ApplicationException;
import it.fulminazzo.blocksmith.application.ExtensionAnnotationHook;
import it.fulminazzo.blocksmith.application.ExtensionAnnotationRegister;
import org.jetbrains.annotations.NotNull;

import java.lang.annotation.Annotation;

/**
 * Registers the {@link DatabaseAnnotation} annotation.
 */
public final class DatabaseAnnotationRegister implements ExtensionAnnotationRegister {
    
    @Override
    public @NotNull ExtensionAnnotationHook onStartup() {
        return (context, component) -> {
            DatabaseAnnotation annotation = component.getAnnotation();
            Config.DatabaseConfig config = context.get(annotation.dependsOn(), Config.DatabaseConfig.class);
            Database database = component.get();
            try {
                database.setIp(config.ip());
            } catch (IllegalArgumentException e) {
                throw new ApplicationException(e.getMessage());
            }
        };
    }

    @Override
    public @NotNull ExtensionAnnotationHook onShutdown() {
        return (_, c) -> {
            Database database = c.get();
            database.setIp(null);
        };
    }

    @Override
    public @NotNull Class<? extends Annotation> getAnnotationType() {
        return DatabaseAnnotation.class;
    }
    
}
