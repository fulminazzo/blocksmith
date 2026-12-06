package it.fulminazzo.blocksmith.broker.application

import it.fulminazzo.blocksmith.application.ApplicationComponent
import it.fulminazzo.blocksmith.application.ApplicationContext
import it.fulminazzo.blocksmith.broker.MockMessageBroker
import it.fulminazzo.blocksmith.broker.config.MessageBrokerConfig
import it.fulminazzo.blocksmith.broker.config.MessageBrokerFactories
import it.fulminazzo.blocksmith.broker.config.MockMessageBrokerConfig
import it.fulminazzo.blocksmith.broker.config.MockMessageBrokerFactory
import spock.lang.Specification

class BrokerHookRegisterTest extends Specification {
    private final BrokerHookRegister register = new BrokerHookRegister()

    void setup() {
        MessageBrokerFactories.registerFactory(MockMessageBrokerConfig, new MockMessageBrokerFactory())
    }

    def 'test that onStartup sets correct type of data source'() {
        given:
        def context = Mock(ApplicationContext)
        def component = Mock(ApplicationComponent) {
            it.getDependency(MessageBrokerConfig) >> new MockMessageBrokerConfig()
        }

        when:
        register.onStartup().execute(context, component)

        then:
        1 * component.set(_ as MockMessageBroker)
    }

}
