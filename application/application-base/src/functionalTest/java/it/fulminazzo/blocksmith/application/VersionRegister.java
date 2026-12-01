package it.fulminazzo.blocksmith.application;

import it.fulminazzo.blocksmith.application.register.ComponentHookRegister;
import org.jetbrains.annotations.NotNull;

import java.lang.annotation.Annotation;

/**
 * Registers the {@link Version} annotation.
 */
public final class VersionRegister implements ComponentHookRegister {

    @Override
    public @NotNull ExtensionAnnotationHook onStartup() {
        return (context, component) -> {
            String dependsOn = ((Version) component.getAnnotation()).dependsOn();
            boolean isDebug = Boolean.TRUE.equals(context.getEnvironment().get(dependsOn));
            String version = context.getApplication().getVersion();
            if (isDebug) version += "-debug";
            component.set(version);
        };
    }

    @Override
    public @NotNull ExtensionAnnotationHook onShutdown() {
        return (context, component) -> component.set(null);
    }

    @Override
    public @NotNull Class<? extends Annotation> getAnnotationType() {
        return Version.class;
    }

}