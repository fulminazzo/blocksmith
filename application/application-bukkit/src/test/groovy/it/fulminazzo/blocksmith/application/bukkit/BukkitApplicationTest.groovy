package it.fulminazzo.blocksmith.application.bukkit


import org.bukkit.Server
import org.bukkit.plugin.Plugin
import org.bukkit.plugin.PluginDescriptionFile
import spock.lang.Specification

import java.util.logging.Logger as JavaLogger

class BukkitApplicationTest extends Specification {

    def 'get #methodName returns the expected value'() {
        given:
        def plugin = Mock(Plugin) {
            it.name >> 'Plugin'
            it.description >> Mock(PluginDescriptionFile) {
                it.version >> '1.0'
            }
            it.dataFolder >> new File('build/resources/test/Plugin')
            it.logger >> JavaLogger.getLogger('plugin-logger')
        }

        and:
        def application = new BukkitApplication(plugin)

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
        def application = new BukkitApplication(plugin)

        expect:
        application.logger.name == loggerName
    }

    def 'getHost returns the plugin server'() {
        given:
        def plugin = Mock(Plugin) {
            it.server >> Mock(Server)
            it.logger >> JavaLogger.getLogger('plugin-logger')
        }

        and:
        def application = new BukkitApplication(plugin)

        expect:
        application.host.is(plugin.server)
    }

}
