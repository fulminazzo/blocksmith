package it.fulminazzo.blocksmith.application;

import org.jetbrains.annotations.NotNull;

/**
 * An exception thrown in various areas of the {@link Application} in case of errors.
 */
public final class ApplicationException extends Exception {
    private static final long serialVersionUID = -3794668135383313677L;

    /**
     * Instantiates a new Application exception.
     *
     * @param message   the message
     * @param arguments the arguments to format in the message
     */
    public ApplicationException(final @NotNull String message, final Object @NotNull ... arguments) {
        super(String.format(message, arguments));
    }

}
