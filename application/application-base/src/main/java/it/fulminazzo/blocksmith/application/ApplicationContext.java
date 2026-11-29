package it.fulminazzo.blocksmith.application;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.Value;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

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
            Object converted = tryConvertNumeric(value, type);
            if (converted != null) return type.cast(converted);
            throw new ApplicationException("Invalid type for variable '%s': expected %s but got %s",
                    path,
                    type.getName(),
                    value.getClass().getName()
            );
        }
    }

    /**
     * Attempts to convert a numeric value to the target numeric type without losing information.
     *
     * @param raw  the raw numeric value
     * @param type the target numeric type
     * @return the converted value, or {@code null} if conversion is not possible or would lose information
     */
    private @Nullable Object tryConvertNumeric(final @Nullable Object raw, final @NotNull Class<?> type) {
        if (!(raw instanceof Number)) return null;
        Number number = (Number) raw;

        if (type == Double.class) return number.doubleValue();
        else if (type == Float.class) {
            double d = number.doubleValue();
            if (Double.isInfinite(d) || Double.isNaN(d)) return null;
            float f = (float) d;
            return Double.isInfinite(f) ? null : f;
        } else if (type == Long.class) {
            double d = number.doubleValue();
            if (d == Math.floor(d) && d >= Long.MIN_VALUE && d <= Long.MAX_VALUE) return (long) d;
            else return null;
        } else if (type == Integer.class) {
            double d = number.doubleValue();
            if (d == Math.floor(d) && d >= Integer.MIN_VALUE && d <= Integer.MAX_VALUE) return (int) d;
            else return null;
        } else if (type == Short.class) {
            double d = number.doubleValue();
            if (d == Math.floor(d) && d >= Short.MIN_VALUE && d <= Short.MAX_VALUE) return (short) d;
            else return null;
        } else if (type == Byte.class) {
            double d = number.doubleValue();
            if (d == Math.floor(d) && d >= Byte.MIN_VALUE && d <= Byte.MAX_VALUE) return (byte) d;
            else return null;
        }
        return null;
    }

}
