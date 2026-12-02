package it.fulminazzo.blocksmith.broker.application;

import it.fulminazzo.blocksmith.broker.MessageBroker;
import it.fulminazzo.blocksmith.broker.MessageChannelSettings;

import java.lang.annotation.*;

/**
 * Marks an application field to be initialized as a channel using
 * the {@link MessageBroker} and the {@link MessageChannelSettings}
 * found at the dependency paths specified by {@link #dependsOn()}.
 * <br>
 * Usage example:
 * <pre>{@code
 * public class MyApplication implements LifecycleApplication {
 *     private MessageBroker messageBroker;
 *     private MessageChannelSettings messageChannelSettings;
 *
 *     @Channel(dependsOn = {"messageBroker", "messageChannelSettings"})
 *     private MessageChannel messageChannel;
 *
 *     // other components and method overrides
 *
 *     @Override
 *     public void onStartup() {
 *         // do something with messageChannel
 *     }
 *
 * }
 * }</pre>
 *
 * @see MessageBroker
 * @see MessageChannelSettings
 * @see it.fulminazzo.blocksmith.application.LifecycleApplication
 */
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface Channel {

    /**
     * Returns the paths to the dependencies that provide the broker and the settings for this channel.
     * It is possible to specify:
     * <ul>
     *     <li>a field, with its name: {@code fieldName};</li>
     *     <li>a method, with its name followed by open and closed parenthesis: {@code methodName()};</li>
     *     <li>a field or method of a nested component, referenced with the dot notation:
     *     {@code component.fieldName}.</li>
     * </ul>
     *
     * @return the paths to the dependencies
     */
    String[] dependsOn();

}
