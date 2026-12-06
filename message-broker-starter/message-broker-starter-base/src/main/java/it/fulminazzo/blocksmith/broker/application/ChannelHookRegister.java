package it.fulminazzo.blocksmith.broker.application;

import it.fulminazzo.blocksmith.application.ExtensionAnnotationHook;
import it.fulminazzo.blocksmith.application.register.CloseableNullableComponentHookRegister;
import it.fulminazzo.blocksmith.broker.MessageBroker;
import it.fulminazzo.blocksmith.broker.MessageChannelSettings;
import it.fulminazzo.blocksmith.reflect.Reflect;
import org.jetbrains.annotations.NotNull;

import java.lang.annotation.Annotation;

/**
 * Register for {@link Channel}.
 *
 * @see Channel
 */
public final class ChannelHookRegister implements CloseableNullableComponentHookRegister {

    // FIXME: in mainstream branch
    private static final @NotNull String ALL_MESSAGE_CHANNEL_SETTINGS_CLASS_PATH =
            MessageChannelSettings.class.getPackageName() + "." + "All" + MessageChannelSettings.class.getSimpleName();

    @SuppressWarnings({"rawtypes", "unchecked"})
    @Override
    public @NotNull ExtensionAnnotationHook onStartup() {
        return (context, component) -> {
            MessageBroker messageBroker = component.getDependency(MessageBroker.class);
            MessageChannelSettings settings = component.getDependency(MessageChannelSettings.class);

            // FIXME: in mainstream branch
            if (settings.getClass().getName().equals(ALL_MESSAGE_CHANNEL_SETTINGS_CLASS_PATH))
                settings = Reflect.on(settings).invoke("getMessageChannelSettings", messageBroker).get();
            
            component.set(messageBroker.newChannel(settings));
        };
    }

    @Override
    public @NotNull Class<? extends Annotation> getAnnotationType() {
        return Channel.class;
    }

}
