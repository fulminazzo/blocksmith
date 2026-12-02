package it.fulminazzo.blocksmith.broker.application

import it.fulminazzo.blocksmith.application.ApplicationComponent
import it.fulminazzo.blocksmith.application.ApplicationContext
import it.fulminazzo.blocksmith.broker.*
import it.fulminazzo.blocksmith.data.mapper.MapperFormat
import spock.lang.Specification

class ChannelHookRegisterTest extends Specification {
    private final ChannelHookRegister register = new ChannelHookRegister()

    def 'test that onStartup sets correct type of repository'() {
        given:
        def context = Mock(ApplicationContext)
        def component = Mock(ApplicationComponent) {
            it.getDependency(MessageBroker) >> new MockMessageBroker(MapperFormat.SERIALIZABLE.newMapper())
            it.getDependency(MessageChannelSettings) >> new MockMessageChannelSettings()
        }

        when:
        register.onStartup().execute(context, component)

        then:
        1 * component.set(_ as MockMessageChannel)
    }

}
