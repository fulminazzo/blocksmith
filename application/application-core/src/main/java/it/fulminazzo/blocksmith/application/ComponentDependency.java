package it.fulminazzo.blocksmith.application;

import it.fulminazzo.blocksmith.reflect.Reflect;
import it.fulminazzo.blocksmith.reflect.ReflectException;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.jetbrains.annotations.NotNull;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Type;

/**
 * Identifies a dependency of a component in the application.
 */
@Getter(AccessLevel.PACKAGE)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
final class ComponentDependency {
    private @NotNull ComponentNode componentNode;
    private @NotNull String path;

    /**
     * Attempts to resolve the dependency path.
     *
     * @throws ApplicationException if it fails
     */
    public void resolve() throws ApplicationException {
        getType();
    }

    /**
     * Gets the type of the dependency.
     *
     * @return the type
     */
    public @NotNull Type getType() throws ApplicationException {
        Reflect reflect = Reflect.on(componentNode.getType());
        String current = path;
        while (!current.isEmpty()) {
            int dotIndex = current.indexOf(".");
            if (dotIndex != -1) {
                reflect = getType(reflect, current.substring(0, dotIndex));
                current = current.substring(dotIndex + 1);
            } else {
                reflect = getType(reflect, current);
                current = "";
            }
        }
        return reflect.getType();
    }

    /**
     * Gets the full path of the dependency.
     *
     * @return the full path
     */
    public @NotNull String getFullPath() {
        String basePath = componentNode.getName();
        if (!path.isEmpty()) basePath += "." + path;
        return basePath;
    }

    /**
     * Gets the actual value of the dependencies.
     * <br>
     * Recursively traverses the path to get the actual value
     * required by the node holding the dependency.
     *
     * @param <T> the type of the value
     * @return the value
     * @throws ApplicationException if the value could not be retrieved (due to invalid path)
     */
    public <T> T get() throws ApplicationException {
        Reflect reflect = Reflect.on((Object) componentNode.get());
        String current = path;
        while (!current.isEmpty()) {
            int dotIndex = current.indexOf(".");
            if (dotIndex != -1) {
                reflect = getObject(reflect, current.substring(0, dotIndex));
                current = current.substring(dotIndex + 1);
            } else {
                reflect = getObject(reflect, current);
                current = "";
            }
        }
        return reflect.get();
    }

    private @NotNull Reflect getObject(
            final @NotNull Reflect current,
            final @NotNull String path
    ) throws ApplicationException {
        if (path.endsWith("()")) {
            String methodName = path.substring(0, path.length() - 2);
            Method method;
            try {
                method = current.getMethod(methodName);
            } catch (ReflectException e) {
                throw new ApplicationException(
                        "Could not find no-arguments method '%s' in class %s for dependency path '%s'",
                        methodName, current.getType().getTypeName(), getFullPath()
                );
            }
            return current.invoke(method);
        } else {
            Field field;
            try {
                field = current.getField(path);
            } catch (ReflectException e) {
                throw new ApplicationException(
                        "Could not find field '%s' in class %s for dependency path '%s'",
                        path, current.getType().getTypeName(), getFullPath()
                );
            }
            return current.get(field);
        }
    }

    private @NotNull Reflect getType(
            final @NotNull Reflect current,
            final @NotNull String path
    ) throws ApplicationException {
        if (path.endsWith("()")) {
            String methodName = path.substring(0, path.length() - 2);
            Method method;
            try {
                method = current.getMethod(methodName);
            } catch (ReflectException e) {
                throw new ApplicationException(
                        "Could not find no-arguments method '%s' in class %s for dependency path '%s'",
                        methodName, current.getType().getTypeName(), getFullPath()
                );
            }
            return Reflect.on(method.getReturnType());
        } else {
            Field field;
            try {
                field = current.getField(path);
            } catch (ReflectException e) {
                throw new ApplicationException(
                        "Could not find field '%s' in class %s for dependency path '%s'",
                        path, current.getType().getTypeName(), getFullPath()
                );
            }
            return Reflect.on(field.getType());
        }
    }

}
