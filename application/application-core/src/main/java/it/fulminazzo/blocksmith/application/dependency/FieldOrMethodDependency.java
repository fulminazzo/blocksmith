package it.fulminazzo.blocksmith.application.dependency;

import it.fulminazzo.blocksmith.application.Application;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.jetbrains.annotations.NotNull;

import java.lang.reflect.Type;

/**
 * Identifies a dependency of an application component in the form of a field or method
 * inside the application class itself.
 *
 * @see Application
 * @see ComponentDependency
 */
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public final class FieldOrMethodDependency extends ComponentDependency {
    @NotNull Application application;

    /**
     * Instantiates a new Field or method dependency.
     *
     * @param path        the path
     * @param application the application
     */
    public FieldOrMethodDependency(
            final @NotNull String path,
            final @NotNull Application application
    ) {
        super(path);
        this.application = application;
    }

    @Override
    protected @NotNull Type getDependencyType() {
        return application.getClass();
    }

    @Override
    protected @NotNull Object getBaseDependency() {
        return application;
    }

}
