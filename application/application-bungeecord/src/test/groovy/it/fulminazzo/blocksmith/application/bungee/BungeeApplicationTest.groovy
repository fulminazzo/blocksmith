package it.fulminazzo.blocksmith.application.bungee


import net.md_5.bungee.api.ProxyServer
import net.md_5.bungee.api.plugin.Plugin
import net.md_5.bungee.api.plugin.PluginDescription
import spock.lang.Specification
import spock.mock.MockMakers

import java.util.logging.Logger as JavaLogger

class BungeeApplicationTest extends Specification {

    def 'get #methodName returns the expected value'() {
        given:
        def plugin = Mock(Plugin, mockMaker : MockMakers.mockito) {
            it.description >> Mock(PluginDescription) {
                it.name >> 'Plugin'
                it.version >> '1.0'
            }
            it.dataFolder >> new File('build/resources/test/Plugin')
            it.logger >> JavaLogger.getLogger('plugin-logger')
        }

        and:
        def application = new BungeeApplication(plugin)

        when:
        def result = application."${methodName}"()

        then:
        result == expected

        where:
        methodName      | expected
        'getName'       | 'Plugin'
        'getVersion'    | '1.0'
        'getDataFolder' | new File('build/resources/test/Plugin')
    }

    def 'getLogger has the plugin logger name'() {
        given:
        final loggerName = 'plugin-logger'

        and:
        def plugin = Mock(Plugin) {
            it.logger >> JavaLogger.getLogger(loggerName)
        }

        and:
        def application = new BungeeApplication(plugin)

        expect:
        application.logger.name == loggerName
    }

    def 'getHost returns the plugin proxy'() {
        given:
        def plugin = Mock(Plugin) {
            it.proxy >> Mock(ProxyServer)
            it.logger >> JavaLogger.getLogger('plugin-logger')
        }

        and:
        def application = new BungeeApplication(plugin)

        expect:
        application.host.is(plugin.proxy)
    }

}
