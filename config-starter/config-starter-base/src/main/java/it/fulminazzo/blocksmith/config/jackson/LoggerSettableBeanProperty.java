package it.fulminazzo.blocksmith.config.jackson;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.deser.SettableBeanProperty;
import com.fasterxml.jackson.databind.introspect.AnnotatedField;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import it.fulminazzo.blocksmith.validation.Validator;
import it.fulminazzo.blocksmith.validation.ViolationException;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;

import java.io.IOException;

/**
 * A special type of {@link SettableBeanProperty} that will not throw
 * exceptions during deserialization and setting operations,
 * but will instead warn about the error and use the default value of the bean.
 */
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
final class LoggerSettableBeanProperty extends SettableBeanProperty.Delegating {
    private static final long serialVersionUID = -5375227855351483803L;

    @SuppressFBWarnings("SE_TRANSIENT_FIELD_NOT_RESTORED")
    transient @NotNull Logger logger;
    @NotNull AnnotatedField field;

    /**
     * Instantiates a new Logger settable bean property.
     *
     * @param delegate the delegate bean property that will handle the logic
     * @param logger   the logger to warn about any errors
     * @param field    the field that this property represents
     */
    public LoggerSettableBeanProperty(
            final @NotNull SettableBeanProperty delegate,
            final @NotNull Logger logger,
            final @NotNull AnnotatedField field
    ) {
        super(delegate);
        this.logger = logger;
        this.field = field;
    }

    private Object handleDeserializationException(
            final @NotNull Object instance,
            final @NotNull DeserializationException exception
    ) {
        logger.warn(exception.getMessage()
                .replace("<name>", field.getName())
                .replace("<type>", field.getRawType().getCanonicalName())
        );
        for (Throwable throwable : exception.getSuppressed())
            logger.warn(throwable.getMessage());
        return getAndLogDefaultValueUsage(instance);
    }

    private Object handleGeneralException(
            final @NotNull JsonParser parser,
            final @NotNull Object instance,
            final @NotNull Exception exception
    ) {
        String path = JacksonUtils.getCurrentPath(parser);
        String message = exception.getMessage();
        if (message == null) message = "unknown error";
        message = message.split("\n")[0];
        logger.warn("Invalid value for property '{}': {} (path: {})", field.getName(), message, path);
        if (!(exception instanceof ViolationException))
            logger.debug("Invalid value for property '{}': {} (path: {})", field.getName(), message, path, exception);
        return getAndLogDefaultValueUsage(instance);
    }

    private Object getAndLogDefaultValueUsage(@NotNull Object instance) {
        field.fixAccess(true);
        Object defaultValue = field.getValue(instance);
        logger.warn("Using default value: {}", defaultValue);
        return defaultValue;
    }

    @Override
    public void deserializeAndSet(
            final @NotNull JsonParser parser,
            final @NotNull DeserializationContext context,
            final @NotNull Object instance
    ) {
        deserializeSetAndReturn(parser, context, instance);
    }

    @Override
    public Object deserializeSetAndReturn(
            final @NotNull JsonParser parser,
            final @NotNull DeserializationContext context,
            final @NotNull Object instance
    ) {
        try {
            Object value = deserialize(parser, context);
            set(instance, value);
            return value;
        } catch (DeserializationException e) {
            return handleDeserializationException(instance, e);
        } catch (Exception e) {
            return handleGeneralException(parser, instance, e);
        }
    }

    @Override
    public void set(final @NotNull Object instance, final Object value) throws IOException {
        Validator.validateField(field.getAnnotated(), value);
        super.set(instance, value);
    }

    @Override
    protected SettableBeanProperty withDelegate(final @NotNull SettableBeanProperty delegate) {
        return new LoggerSettableBeanProperty(delegate, logger, field);
    }

    /**
     * Represents an exception during deserialization.
     */
    static final class DeserializationException extends RuntimeException {
        private static final long serialVersionUID = 8529266615243593736L;

        /**
         * Instantiates a new Deserialization exception.
         *
         * @param message   the message
         * @param arguments the arguments to format in the message
         */
        public DeserializationException(
                final @NotNull String message,
                final Object @NotNull ... arguments
        ) {
            super(String.format(message, arguments));
        }

    }

}
