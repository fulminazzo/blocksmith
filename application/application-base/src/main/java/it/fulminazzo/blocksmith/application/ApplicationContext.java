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

}
