package it.fulminazzo.blocksmith.validation;

import org.jetbrains.annotations.NotNull;

/**
 * A function to validate objects.
 */
public interface ConstraintValidator {

    /**
     * Checks whether the given object type is supported by this validator.
     *
     * @param value the value
     * @return {@code true} if it is, {@code false} otherwise
     */
    boolean supports(final Object value);

    /**
     * Returns the name of the types expected from this validator.
     * <br>
     * This method is used for message arguments only.
     * In case of multiple types, it is suggested to return them separated by commas.
     *
     * @return the names
     */
    @NotNull String getTypeNames();

    /**
     * Checks whether the given object is within the constraint.
     *
     * @param value the value
     * @return {@code true} if the value is valid, {@code false} otherwise
     */
    boolean isValid(final Object value);

}
