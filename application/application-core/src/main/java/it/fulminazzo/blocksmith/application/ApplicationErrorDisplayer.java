package it.fulminazzo.blocksmith.application;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;

/**
 * A collection of utilities to turn errors into messages that are readable by end users.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ApplicationErrorDisplayer {
    private static final int MAX_DEPTH = 8;
    private static final @NotNull String CAUSE_SEPARATOR = " <- caused by: ";

    /**
     * Describes the given throwable and its causes in a single line.
     *
     * @param throwable the throwable
     * @return the description
     */
    public static @NotNull String describe(final @NotNull Throwable throwable) {
        final List<String> parts = new ArrayList<>();
        final Set<Throwable> seen = Collections.newSetFromMap(new IdentityHashMap<>());
        Throwable current = throwable;
        while (current != null && parts.size() < MAX_DEPTH && seen.add(current)) {
            String part = describeSingle(current);
            if (parts.isEmpty() || !parts.get(parts.size() - 1).contains(part)) parts.add(part);
            current = current.getCause();
        }
        return String.join(CAUSE_SEPARATOR, parts);
    }

    private static @NotNull String describeSingle(final @NotNull Throwable throwable) {
        final String message = throwable.getMessage();
        final String name = throwable.getClass().getSimpleName();
        if (message == null || message.trim().isEmpty()) return name;
        else if (throwable instanceof ApplicationException) return message;
        else return name + ": " + message;
    }

}
