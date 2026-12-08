package it.fulminazzo.blocksmith.application.velocity

import com.velocitypowered.api.event.proxy.ProxyInitializeEvent
import com.velocitypowered.api.event.proxy.ProxyShutdownEvent
import com.velocitypowered.api.proxy.ProxyServer
import it.fulminazzo.blocksmith.application.ApplicationException
import it.fulminazzo.blocksmith.application.ApplicationInitializer
import it.fulminazzo.blocksmith.application.DelegateApplication
import it.fulminazzo.blocksmith.reflect.Reflect
import org.slf4j.Logger
import spock.lang.Specification

import java.nio.file.Path

class VelocityBlocksmithApplicationTest extends Specification {
    private Logger logger
    private DelegateApplication application
    private ApplicationInitializer initializer
    private VelocityBlocksmithApplication plugin

    void setup() {
        logger = Mock(Logger)
        application = Mock(DelegateApplication)
        initializer = Mock(ApplicationInitializer)
        plugin = new VelocityBlocksmithApplication(
                application,
                Mock(ProxyServer),
                logger,
                Path.of('build/resources/test')
        ) {

        }

        application.logger >> logger
        Reflect.on(plugin).set('application', application)
        Reflect.on(plugin).set('initializer', initializer)
    }

    def 'test initialize and shutdown event cycle'() {
        when:
        plugin.on(Mock(ProxyInitializeEvent))

        then:
        noExceptionThrown()

        and:
        1 * initializer.start()
        0 * logger._

        when:
        plugin.on(Mock(ProxyShutdownEvent))

        then:
        noExceptionThrown()

        and:
        1 * initializer.stop()
        0 * logger._
    }

    def 'test that plugin initialization does not throw, but proxy initialization does not continue enabling'() {
        given:
        def exception = new ApplicationException('test')
        initializer.initialize() >> { throw exception }

        when:
        plugin.load()

        then:
        noExceptionThrown()

        and:
        1 * logger.error(_ as String, _, _)
        1 * logger.debug(_ as String, exception)

        when:
        plugin.on(Mock(ProxyInitializeEvent))

        then:
        noExceptionThrown()

        and:
        1 * logger.error(_ as String, _)
        0 * initializer.start()
    }

    def 'test that plugin initialization does not occur if already initialized'() {
        given:
        initializer.initialized >> true

        when:
        plugin.load()

        then:
        0 * initializer.initialize()
    }

    def 'test that proxy initialization does not throw on ApplicationException'() {
        given:
        def exception = new ApplicationException('test')

        and:
        initializer.start() >> { throw exception }

        when:
        plugin.on(Mock(ProxyInitializeEvent))

        then:
        noExceptionThrown()

        and:
        1 * logger.error(_ as String, _, exception.message)
        1 * logger.error(_ as String, _)
        1 * logger.debug(_ as String) { it.is(exception) }
    }

    def 'test that proxy shutdown does not throw on ApplicationException'() {
        given:
        def exception = new ApplicationException('test')
        exception.addSuppressed(new ApplicationException('Exception1'))
        exception.addSuppressed(new ApplicationException('Exception2'))
        exception.addSuppressed(new ApplicationException('Exception3'))

        and:
        initializer.stop() >> { throw exception }

        when:
        plugin.on(Mock(ProxyShutdownEvent))

        then:
        noExceptionThrown()

        and:
        1 * logger.error(_ as String, 3, _)
        1 * logger.error(' - {}', 'Exception1')
        1 * logger.error(' - {}', 'Exception2')
        1 * logger.error(' - {}', 'Exception3')
        1 * logger.debug(_ as String) { it.is(exception) }
    }

    def 'test that proxy shutdown does not throw on shutdown failure'() {
        given:
        def exception = new ApplicationException('test')

        and:
        initializer.stop() >> { throw exception }

        when:
        plugin.on(Mock(ProxyShutdownEvent))

        then:
        noExceptionThrown()

        and:
        1 * logger.error(_ as String, _, exception.message)
        1 * logger.debug(_ as String) { it.is(exception) }
    }

    def 'test that proxy shutdown does not throw on Exception'() {
        given:
        def exception = new Exception('test')

        and:
        initializer.stop() >> { throw exception }

        when:
        plugin.on(Mock(ProxyShutdownEvent))

        then:
        noExceptionThrown()

        and:
        1 * logger.error(_ as String, _, 'Exception: test')
        1 * logger.debug(_ as String) { it.is(exception) }
    }

}
