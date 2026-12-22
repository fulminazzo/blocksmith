package it.fulminazzo.blocksmith.util;

import it.fulminazzo.blocksmith.reflect.Reflect;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;

/**
 * Provides lookup functions for enum values.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class EnumUtils {

    /**
     * Attempts to get the value of the enum with the given name.
     *
     * @param enumClass the enum class
     * @param valueName the name of the enum value
     * @param <E>       the type of the enum
     * @return the enum value (if found)
     */
    public static <E extends Enum<E>> @NotNull Optional<E> findValue(
            final @NotNull Class<E> enumClass,
            final @NotNull String valueName
    ) {
        return Reflect.on(enumClass).valueOf(valueName);
    }

    /**
     * Attempts to get the value of the enum with the given name.
     *
     * @param enumClass the enum class
     * @param valueName the name of the enum value
     * @param <E>       the type of the enum
     * @return the enum value, or {@code null} if not found
     */
    public static <E extends Enum<E>> @Nullable E getValueOrNull(
            final @NotNull Class<E> enumClass,
            final @NotNull String valueName
    ) {
        return findValue(enumClass, valueName).orElse(null);
    }

    /**
     * Attempts to get the value of the enum with the given name.
     *
     * @param enumClass the enum class
     * @param valueName the name of the enum value
     * @param <E>       the type of the enum
     * @return the enum value
     * @throws InvalidValueException if the enum value could not be found
     */
    public static <E extends Enum<E>> @NotNull E getValue(
            final @NotNull Class<E> enumClass,
            final @NotNull String valueName
    ) throws InvalidValueException {
        return findValue(enumClass, valueName).orElseThrow(() -> new InvalidValueException(enumClass, valueName));
    }

    /**
     * An exception thrown when an invalid value is provided for an enum.
     */
    public static final class InvalidValueException extends RuntimeException {
        private static final long serialVersionUID = -6715716854995166406L;

        private static final int MAX_VALUES_LENGTH = 100;
        private static final @NotNull String SEPARATOR = ", ";
        private static final @NotNull String TRUNCATED_SUFFIX = "...";

        /**
         * Instantiates a new Invalid value exception.
         *
         * @param enumClass the enum class
         * @param valueName the name of the enum value
         */
        private InvalidValueException(
                final @NotNull Class<? extends Enum<?>> enumClass,
                final @NotNull String valueName
        ) {
            super(formatMessage(enumClass, valueName));
        }

        private static String formatMessage(
                final @NotNull Class<? extends Enum<?>> enumClass,
                final @NotNull String valueName
        ) {
            return String.format(
                    "Invalid value '%s' for %s. Valid values: %s",
                    valueName,
                    enumClass.getSimpleName(),
                    formatValues(enumClass)
            );
        }

        private static <E extends Enum<E>> @NotNull String formatValues(
                final @NotNull Class<? extends Enum<?>> enumClass
        ) {
            StringBuilder builder = new StringBuilder();
            List<E> values = Reflect.on(enumClass).values();
            for (int i = 0; i < values.size(); i++) {
                E value = values.get(i);
                String name = value.name();
                if (i == 0) builder.append(name);
                else if (builder.length() + SEPARATOR.length() + name.length() > MAX_VALUES_LENGTH) {
                    builder.append(TRUNCATED_SUFFIX);
                    break;
                } else builder.append(SEPARATOR).append(name);
            }
            return builder.toString();
        }

    }

}
