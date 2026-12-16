package it.fulminazzo.blocksmith.application;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Marker;
import org.slf4j.event.Level;
import org.slf4j.helpers.AbstractLogger;
import org.slf4j.helpers.MessageFormatter;

import javax.annotation.processing.Messager;
import javax.tools.Diagnostic;

/**
 * Implementation of a SLF4J Logger using a {@link Messager}.
 *
 * @see Messager
 */
@Getter
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
@SuppressFBWarnings("SS_SHOULD_BE_STATIC")
final class MessagerLogger extends AbstractLogger {
    private static final long serialVersionUID = 7396504387301843838L;

    @Setter
    private static @Nullable Messager messager;

    @Nullable String fullyQualifiedCallerName = null;

    boolean infoEnabled = true;
    boolean warnEnabled = true;
    boolean errorEnabled = true;
    boolean debugEnabled = false;
    boolean traceEnabled = false;

    /**
     * Instantiates a new Messager logger.
     *
     * @param name the name
     */
    public MessagerLogger(final @NotNull String name) {
        this.name = name;
    }

    @Override
    public boolean isInfoEnabled(final @NotNull Marker marker) {
        return infoEnabled;
    }

    @Override
    public boolean isWarnEnabled(final @NotNull Marker marker) {
        return warnEnabled;
    }

    @Override
    public boolean isErrorEnabled(final @NotNull Marker marker) {
        return errorEnabled;
    }

    @Override
    public boolean isTraceEnabled(final @NotNull Marker marker) {
        return traceEnabled;
    }

    @Override
    public boolean isDebugEnabled(final @NotNull Marker marker) {
        return debugEnabled;
    }

    @Override
    protected void handleNormalizedLoggingCall(
            final @NotNull Level level,
            final @NotNull Marker marker,
            final @NotNull String messagePattern,
            final @Nullable Object @NotNull [] arguments,
            final @NotNull Throwable throwable
    ) {
        Messager messager = MessagerLogger.messager;
        if (messager == null) return;
        String text = MessageFormatter.arrayFormat(messagePattern, arguments, throwable).getMessage();
        Diagnostic.Kind kind = level == Level.INFO
                ? Diagnostic.Kind.NOTE
                : level == Level.WARN
                ? Diagnostic.Kind.WARNING
                : Diagnostic.Kind.ERROR;
        messager.printMessage(kind, text);
    }

}
