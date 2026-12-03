package it.fulminazzo.blocksmith.application;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.Value;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.Map;

/**
 * Identifies the current context of operation for an application request.
 *
 * @see Application
 * @see ExtensionAnnotationHook
 */
@Value
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
public class ApplicationContext {
    @NotNull Application application;
    @NotNull Map<String, Object> environment;

    /**
     * Copies the current context.
     *
     * @return a copy of the current context
     */
    public @NotNull ApplicationContext copy() {
        return new ApplicationContext(application, new HashMap<>(environment));
    }

    /**
     * Adds a variable to the current context.
     *
     * @param name  the name of the variable
     * @param value the value of the variable
     */
    public void addVariable(final @NotNull String name, final @NotNull Object value) {
        environment.put(name, value);
    }

    /**
     * Removes a variable from the current context.
     *
     * @param name the name of the variable
     */
    public void removeVariable(final @NotNull String name) {
        environment.remove(name);
    }

    /**
     * Gets a variable from the current context.
     *
     * @param path the path of the variable
     * @param type the expected type of the variable
     * @param <T>  the type of the variable
     * @return the variable, or {@code null} if it was not found
     * @throws ApplicationException if the variable is not of the expected type
     */
    public <T> T get(final @NotNull String path, final @NotNull Class<T> type) throws ApplicationException {
        Object value = environment.get(path);
        if (value == null) return null;
        try {
            return type.cast(value);
        } catch (ClassCastException e) {
            Object converted = ApplicationUtils.tryConvertNumeric(value, type);
            if (converted != null) return type.cast(converted);
            throw new ApplicationException("Invalid type for variable '%s': expected %s but got %s",
                    path,
                    type.getName(),
                    value.getClass().getName()
            );
        }
    }

}
