package it.fulminazzo.blocksmith.broker.config

import it.fulminazzo.blocksmith.data.mapper.MapperFormat
import spock.lang.Specification

class MessageBrokerConfigImplTest extends Specification {

    def 'test that mapper sets correct type of mapper'() {
        given:
        def config = new MessageBrokerConfigImpl()

        when:
        config.mapper = mapperFormat

        then:
        config.mapper.class == mapperFormat.newMapper().class

        where:
        mapperFormat << MapperFormat.values()
    }

    static final class MessageBrokerConfigImpl extends MessageBrokerConfig<MessageBrokerConfigImpl> {

    }

}
