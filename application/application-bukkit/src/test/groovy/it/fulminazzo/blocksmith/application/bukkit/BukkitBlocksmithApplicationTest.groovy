package it.fulminazzo.blocksmith.application.bukkit

import it.fulminazzo.blocksmith.application.ApplicationException
import it.fulminazzo.blocksmith.application.ApplicationInitializer
import it.fulminazzo.blocksmith.application.LifecycleApplication
import it.fulminazzo.blocksmith.reflect.Reflect
import org.bukkit.Server
import org.bukkit.plugin.PluginManager
import org.slf4j.Logger
import spock.lang.Specification

class BukkitBlocksmithApplicationTest extends Specification {
    private Logger logger
    private LifecycleApplication application
    private ApplicationInitializer initializer
    private PluginManager pluginManager
    private BukkitBlocksmithApplication plugin

    void setup() {
        logger = Mock(Logger)
        application = Mock(LifecycleApplication)
        initializer = Mock(ApplicationInitializer)
        pluginManager = Mock(PluginManager)
        plugin = Spy(BukkitBlocksmithApplication, constructorArgs : [application]) {
            it.server >> Mock(Server) { it.pluginManager >> pluginManager }
        }

        application.logger >> logger
        Reflect.on(plugin).set('application', application)
        Reflect.on(plugin).set('initializer', initializer)
    }

    def 'test load, enable and disable cycle'() {
        when:
        plugin.onLoad()

        then:
        noExceptionThrown()

        and:
        1 * initializer.initialize()
        0 * logger._

        when:
        plugin.onEnable()

        then:
        noExceptionThrown()

        and:
        1 * initializer.start()
        0 * logger._

        when:
        plugin.onDisable()

        then:
        noExceptionThrown()

        and:
        1 * initializer.stop()
        0 * logger._
    }

    def 'test that onLoad does not throw, but onEnable does not continue enabling and disables plugin'() {
        given:
        def exception = new ApplicationException('test')

        and:
        initializer.initialize() >> { throw exception }

        when:
        plugin.onLoad()

        then:
        noExceptionThrown()

        and:
        1 * logger.error(_ as String, _, exception.message)
        1 * logger.debug(_ as String) { it.is(exception) }

        when:
        plugin.onEnable()

        then:
        1 * logger.error(_ as String, _)

        and:
        0 * initializer.start()

        and:
        1 * pluginManager.disablePlugin(plugin)
    }

    def 'test that onEnable does not throw on ApplicationException and disables plugin'() {
        given:
        def exception = new ApplicationException('test')

        and:
        initializer.start() >> { throw exception }

        when:
        plugin.onEnable()

        then:
        noExceptionThrown()

        and:
        1 * logger.error(_ as String, _, exception.message)
        1 * logger.error(_ as String, _)
        1 * logger.debug(_ as String) { it.is(exception) }

        and:
        1 * pluginManager.disablePlugin(plugin)
    }

    def 'test that onDisable does not throw on ApplicationException'() {
        given:
        def exception = new ApplicationException('test')
        exception.addSuppressed(new ApplicationException('Exception1'))
        exception.addSuppressed(new ApplicationException('Exception2'))
        exception.addSuppressed(new ApplicationException('Exception3'))

        and:
        initializer.stop() >> { throw exception }

        when:
        plugin.onDisable()

        then:
        noExceptionThrown()

        and:
        1 * logger.error(_ as String, 3, _)
        1 * logger.error(_ as String, 'Exception1')
        1 * logger.error(_ as String, 'Exception2')
        1 * logger.error(_ as String, 'Exception3')
        1 * logger.debug(_ as String) { it.is(exception) }
    }

    def 'test that onDisable does not throw on shutdown failure'() {
        given:
        def exception = new ApplicationException('test')

        and:
        initializer.stop() >> { throw exception }

        when:
        plugin.onDisable()

        then:
        noExceptionThrown()

        and:
        1 * logger.error(_ as String, _, exception.message)
        1 * logger.debug(_ as String) { it.is(exception) }
    }

    def 'test that onDisable does not throw on Exception'() {
        given:
        def exception = new Exception('test')

        and:
        initializer.stop() >> { throw exception }

        when:
        plugin.onDisable()

        then:
        noExceptionThrown()

        and:
        1 * logger.error(_ as String, _, 'Exception: test')
        1 * logger.debug(_ as String) { it.is(exception) }
    }

}
