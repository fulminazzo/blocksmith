package it.fulminazzo.blocksmith.application;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.math.BigDecimal;
import java.math.BigInteger;

/**
 * A collection of utilities for the classes of this package.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ApplicationUtils {

    /**
     * Attempts to convert a numeric value to the target numeric type without losing information.
     *
     * @param raw  the raw numeric value
     * @param type the target numeric type
     * @return the converted value, or {@code null} if conversion is not possible or would lose information
     */
    static @Nullable Object tryConvertNumeric(final @Nullable Object raw, final @NotNull Class<?> type) {
        if (!(raw instanceof Number)) return null;
        Number number = (Number) raw;

        if (type == Double.class) return number.doubleValue();
        if (type == Float.class) {
            float f = number.floatValue();
            return Float.isFinite(f) ? f : null;
        }

        try {
            BigDecimal decimal = toBigDecimal(number);
            if (type == Long.class) return decimal.longValueExact();
            else if (type == Integer.class) return decimal.intValueExact();
            else if (type == Short.class) return decimal.shortValueExact();
            else if (type == Byte.class) return decimal.byteValueExact();
        } catch (ArithmeticException | NumberFormatException e) {
            return null;
        }
        return null;
    }

    private static BigDecimal toBigDecimal(final @NotNull Number number) {
        if (number instanceof BigDecimal) return (BigDecimal) number;
        else if (number instanceof BigInteger) return new BigDecimal((BigInteger) number);
        else if (number instanceof Long || number instanceof Integer
                || number instanceof Short || number instanceof Byte)
            return BigDecimal.valueOf(number.longValue());
        return new BigDecimal(number.doubleValue());
    }

}
