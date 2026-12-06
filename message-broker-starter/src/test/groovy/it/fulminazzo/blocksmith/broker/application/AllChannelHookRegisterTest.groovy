package it.fulminazzo.blocksmith.broker.application

import it.fulminazzo.blocksmith.application.ApplicationComponent
import it.fulminazzo.blocksmith.application.ApplicationContext
import it.fulminazzo.blocksmith.broker.AllMessageChannelSettings
import it.fulminazzo.blocksmith.broker.MessageBroker
import it.fulminazzo.blocksmith.broker.MessageChannelSettings
import it.fulminazzo.blocksmith.broker.kafka.KafkaMessageBroker
import it.fulminazzo.blocksmith.broker.kafka.KafkaMessageChannel
import it.fulminazzo.blocksmith.broker.kafka.KafkaMessageChannelSettings
import it.fulminazzo.blocksmith.broker.memory.MemoryMessageBroker
import it.fulminazzo.blocksmith.broker.memory.MemoryMessageChannel
import it.fulminazzo.blocksmith.broker.memory.MemoryMessageChannelSettings
import it.fulminazzo.blocksmith.broker.plugin.PluginMessageBroker
import it.fulminazzo.blocksmith.broker.plugin.PluginMessageChannel
import it.fulminazzo.blocksmith.broker.plugin.PluginMessageChannelSettings
import it.fulminazzo.blocksmith.broker.rabbitmq.RabbitMQMessageBroker
import it.fulminazzo.blocksmith.broker.rabbitmq.RabbitMQMessageChannel
import it.fulminazzo.blocksmith.broker.rabbitmq.RabbitMQMessageChannelSettings
import it.fulminazzo.blocksmith.broker.redis.RedisMessageBroker
import it.fulminazzo.blocksmith.broker.redis.RedisMessageChannel
import it.fulminazzo.blocksmith.broker.redis.RedisMessageChannelSettings
import it.fulminazzo.blocksmith.broker.tcp.TcpMessageBroker
import it.fulminazzo.blocksmith.broker.tcp.TcpMessageChannel
import it.fulminazzo.blocksmith.broker.tcp.TcpMessageChannelSettings
import spock.lang.Specification

class AllChannelHookRegisterTest extends Specification {
    private final ChannelHookRegister register = new ChannelHookRegister()

    def 'test that onStartup sets correct #expectedMessageChannelType for #messageBrokerType'() {
        given:
        def settingsChannels = [
                (PluginMessageChannelSettings)   : [PluginMessageBroker, PluginMessageChannel],
                (MemoryMessageChannelSettings)   : [MemoryMessageBroker, MemoryMessageChannel],
                (TcpMessageChannelSettings)      : [TcpMessageBroker, TcpMessageChannel],
                (RabbitMQMessageChannelSettings) : [RabbitMQMessageBroker, RabbitMQMessageChannel],
                (RedisMessageChannelSettings)    : [RedisMessageBroker, RedisMessageChannel],
                (KafkaMessageChannelSettings)    : [KafkaMessageBroker, KafkaMessageChannel],
        ]

        and:
        def messageBroker = Mock(messageBrokerType) {
            it.newChannel(_) >> { a ->
                return Mock(settingsChannels[a[0].class][1])
            }
        }

        and:
        def settings = Mock(AllMessageChannelSettings) {
            it.getMessageChannelSettings(messageBroker) >> { a ->
                return Mock(settingsChannels.find {
                    it.value[0].isAssignableFrom(messageBrokerType)
                }?.key)
            }
        }

        and:
        def context = Mock(ApplicationContext)
        def component = Mock(ApplicationComponent) {
            it.getDependency(MessageBroker) >> messageBroker
            it.getDependency(MessageChannelSettings) >> settings
        }

        when:
        register.onStartup().execute(context, component)

        then:
        1 * component.set({ expectedMessageChannelType.isAssignableFrom(it.class) })

        where:
        messageBrokerType     || expectedMessageChannelType
        PluginMessageBroker   || PluginMessageChannel
        MemoryMessageBroker   || MemoryMessageChannel
        TcpMessageBroker      || TcpMessageChannel
        RabbitMQMessageBroker || RabbitMQMessageChannel
        RedisMessageBroker    || RedisMessageChannel
        KafkaMessageBroker    || KafkaMessageChannel
    }

}
