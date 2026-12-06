package it.fulminazzo.blocksmith.broker.application

import it.fulminazzo.blocksmith.application.ApplicationInitializer
import it.fulminazzo.blocksmith.broker.MessageBroker
import it.fulminazzo.blocksmith.broker.MessageChannel
import it.fulminazzo.blocksmith.broker.MessageChannelSettings
import it.fulminazzo.blocksmith.broker.config.MessageBrokerConfig
import it.fulminazzo.blocksmith.broker.config.MessageBrokerFactories
import spock.lang.Specification

class MessageBrokerHooksFunctionalTest extends Specification {
    private MessageBrokerConfig config
    private MessageChannelSettings settings

    private MessageBroker broker
    private MessageChannel channel

    void setup() {
        config = new MockMessageBrokerConfig()
        settings = Mock(MessageChannelSettings)

        channel = Mock(MessageChannel)
        broker = Mock(MessageBroker) {
            it.newChannel(settings) >> channel
        }

        MessageBrokerFactories.registerFactory(MockMessageBrokerConfig, c -> broker)
    }

    def 'test application lifecycle correctly sets components'() {
        given:
        final application = new TestApplication()
        application.brokerConfig = config
        application.settings = settings

        and:
        final initializer = new ApplicationInitializer(application)

        when:
        initializer.initialize()

        then:
        noExceptionThrown()

        when:
        initializer.start()

        then:
        def ds = application.broker
        ds != null
        ds.is(broker)

        and:
        def r = application.messageChannel
        r != null
        r.is(channel)

        when:
        initializer.stop()

        then:
        1 * channel.close()
        application.messageChannel == null

        and:
        1 * broker.close()
        application.broker == null
    }

    static class MockMessageBrokerConfig extends MessageBrokerConfig<MockMessageBrokerConfig> {

    }

}
