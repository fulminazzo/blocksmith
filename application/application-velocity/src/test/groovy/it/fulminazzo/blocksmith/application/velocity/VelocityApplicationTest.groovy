package it.fulminazzo.blocksmith.application.velocity

import com.velocitypowered.api.proxy.ProxyServer
import org.slf4j.Logger
import spock.lang.Specification

class VelocityApplicationTest extends Specification {

    def 'get #methodName returns the expected value'() {
        given:
        def dataFolder = new File('build/resources/test/Plugin')
        def plugin = Mock(VelocityBlocksmithApplication) {
            it.dataDirectory >> dataFolder.toPath()
        }

        and:
        def application = new VelocityApplication('Plugin', '1.0', plugin)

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

    def 'getLogger returns the plugin logger'() {
        given:
        def logger = Mock(Logger)
        def plugin = Mock(VelocityBlocksmithApplication) {
            it.logger >> logger
        }

        and:
        def application = new VelocityApplication('Plugin', '1.0', plugin)

        expect:
        application.logger.is(logger)
    }

    def 'getHost returns the plugin server'() {
        given:
        def plugin = Mock(VelocityBlocksmithApplication) {
            it.server >> Mock(ProxyServer)
        }

        and:
        def application = new VelocityApplication('Plugin', '1.0', plugin)

        expect:
        application.host.is(plugin.server)
    }

}
