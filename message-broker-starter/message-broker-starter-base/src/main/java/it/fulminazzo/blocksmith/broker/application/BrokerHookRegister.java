package it.fulminazzo.blocksmith.broker.application;

import it.fulminazzo.blocksmith.application.ExtensionAnnotationHook;
import it.fulminazzo.blocksmith.application.register.CloseableNullableComponentHookRegister;
import it.fulminazzo.blocksmith.broker.config.MessageBrokerConfig;
import it.fulminazzo.blocksmith.broker.config.MessageBrokerFactories;
import org.jetbrains.annotations.NotNull;

import java.lang.annotation.Annotation;

/**
 * Register for {@link Broker}.
 *
 * @see Broker
 */
public final class BrokerHookRegister implements CloseableNullableComponentHookRegister {

    @Override
    public @NotNull ExtensionAnnotationHook onStartup() {
        return (context, component) -> {
            MessageBrokerConfig<?> configuration = component.getDependency(MessageBrokerConfig.class);
            component.set(MessageBrokerFactories.build(configuration));
        };
    }

    @Override
    public @NotNull Class<? extends Annotation> getAnnotationType() {
        return Broker.class;
    }

}
