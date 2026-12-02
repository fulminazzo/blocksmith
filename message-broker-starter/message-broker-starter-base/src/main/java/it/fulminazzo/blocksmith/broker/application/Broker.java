package it.fulminazzo.blocksmith.broker.application;

import it.fulminazzo.blocksmith.broker.config.MessageBrokerConfig;

import java.lang.annotation.*;

/**
 * Marks an application field to be initialized as a message broker using the
 * {@link MessageBrokerConfig} found at the dependency path specified by {@link #dependsOn()}.
 * <br>
 * Usage example:
 * <pre>{@code
 * public class MyApplication implements LifecycleApplication {
 *     private MessageBrokerConfig messageBrokerConfig = ...;
 *
 *     @Broker(dependsOn = "messageBrokerConfig")
 *     private MessageBroker messageBroker;
 *
 *     // other components and method overrides
 *
 *     @Override
 *     public void onStartup() {
 *         // do something with messageBroker
 *     }
 *
 * }
 * }</pre>
 *
 * @see MessageBrokerConfig
 * @see it.fulminazzo.blocksmith.broker.MessageBroker
 * @see it.fulminazzo.blocksmith.application.LifecycleApplication
 */
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface Broker {

    /**
     * Returns the path to the dependency that provides the configuration for this message broker.
     * It is possible to specify:
     * <ul>
     *     <li>a field, with its name: {@code fieldName};</li>
     *     <li>a method, with its name followed by open and closed parenthesis: {@code methodName()};</li>
     *     <li>a field or method of a nested component, referenced with the dot notation:
     *     {@code component.fieldName}.</li>
     * </ul>
     *
     * @return the path to the dependency
     */
    String dependsOn();

}
