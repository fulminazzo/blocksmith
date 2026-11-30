package it.fulminazzo.blocksmith.application;

import it.fulminazzo.blocksmith.reflect.Reflect;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.lang.annotation.Annotation;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

/**
 * Represents a component of the application as a node.
 */
@RequiredArgsConstructor
@Builder
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
final class ComponentNode implements ApplicationComponent {
    @NotNull Application application;
    @NotNull Annotation annotation;
    @NotNull Field field;
    @Getter
    @NotNull Map<String, ComponentDependency> dependencies = new HashMap<>();
    @Getter
    @NotNull LifecycleHooks lifecycleHooks;

    /**
     * Adds a dependency to this node.
     *
     * @param path       the full path corresponding to the dependency name and its internal path
     * @param dependency the dependency to add
     * @throws ApplicationException if a circular dependency is detected
     */
    public void addDependency(
            final @NotNull String path,
            final @NotNull ComponentDependency dependency
    ) throws ApplicationException {
        if (dependency.getComponentNode().equals(this))
            throw new ApplicationException("Circular dependency detected for field '%s'", getName());
        dependencies.put(path, dependency);
    }

    /**
     * Gets the component type.
     *
     * @return the type
     */
    public @NotNull Class<?> getType() {
        return field.getType();
    }

    @Override
    public <T> T getDependency(final @NotNull Class<T> dependencyClass) throws ApplicationException {
        for (final ComponentDependency dependency : dependencies.values())
            if (Reflect.on(dependency.getType()).extendsType(dependencyClass))
                return dependency.get();
        throw new ApplicationException("Could not find dependency of type '%s'", dependencyClass.getName());
    }

    @SuppressWarnings("unchecked")
    @Override
    public @NotNull <A extends Annotation> A getAnnotation() {
        return (A) annotation;
    }

    @Override
    public @NotNull String getName() {
        return field.getName();
    }

    @Override
    public <T> T get() {
        return Reflect.on(application).get(field).get();
    }

    @Override
    public void set(final @Nullable Object value) {
        Reflect.on(application).set(field, value);
    }

}
