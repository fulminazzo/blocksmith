package it.fulminazzo.blocksmith.application

import groovy.util.logging.Slf4j
import it.fulminazzo.blocksmith.application.dependency.ComponentNodeDependency
import it.fulminazzo.blocksmith.application.example.ConfigAnnotation
import it.fulminazzo.blocksmith.application.example.ConfiguredApplication
import it.fulminazzo.blocksmith.application.example.DatabaseAnnotation
import it.fulminazzo.blocksmith.application.example.ExampleApplication
import it.fulminazzo.blocksmith.reflect.Reflect
import org.slf4j.Logger
import spock.lang.Specification

@Slf4j
class ApplicationInitializerFunctionalTest extends Specification {
    private final LifecycleApplication application = new ExampleApplication()
    private final ApplicationInitializer initializer = new ApplicationInitializer(application)

    void setup() {
        application.delegate = Mock(LifecycleApplication) {
            it.name >> 'ExampleApplication'
            it.version >> '1.0.0'
            it.dataFolder >> new File('data')
            it.logger >> Mock(Logger)
        }
    }

    def 'test full initialize start-stop cycle'() {
        when:
        initializer.initialize()

        then:
        initializer.state == ApplicationState.INITIALIZED

        when:
        initializer.start()

        then:
        initializer.state == ApplicationState.STARTED

        and:
        application.config != null
        application.database.connected
        application.enabled
        1 * application.logger.info { it ==~ /ExampleApplication successfully started v1\.0\.0 in \d+(\.\d{0,3})?s!/ }

        when:
        initializer.stop()

        then:
        initializer.state == ApplicationState.INITIALIZED

        and:
        application.config == null
        !application.database.connected
        !application.enabled
    }

    def 'test that initialize correctly initializes the application components'() {
        when:
        initializer.initialize()

        then:
        initializer.state == ApplicationState.INITIALIZED

        and:
        def components = initializer.componentNodes
        components.size() == 2
        components[0].name == 'config'
        components[1].name == 'database'
    }

    def 'test that start correctly starts the application'() {
        given:
        def field = Reflect.on(ConfiguredApplication).getField('config')
        def configComponent = new ComponentNode(
                application,
                field.getAnnotation(ConfigAnnotation),
                field,
                ExtensionAnnotationRegistry.getHooks(ConfigAnnotation)
        )

        and:
        field = Reflect.on(ExampleApplication).getField('database')
        def databaseComponent = new ComponentNode(
                application,
                field.getAnnotation(DatabaseAnnotation),
                field,
                ExtensionAnnotationRegistry.getHooks(DatabaseAnnotation)
        )
        databaseComponent.addDependency(
                'config.database',
                new ComponentNodeDependency('database', configComponent)
        )

        and:
        initializer.state = ApplicationState.INITIALIZED
        initializer.componentNodes.addAll([configComponent, databaseComponent])

        when:
        initializer.start()

        then:
        initializer.state == ApplicationState.STARTED

        and:
        application.config != null
        application.config.database() != null
        application.config.database().ip() == '127.0.0.1'

        and:
        application.database.connected

        and:
        application.enabled
    }

    def 'test that stop correctly stops the application'() {
        given:
        def field = Reflect.on(ConfiguredApplication).getField('config')
        def configComponent = new ComponentNode(
                application,
                field.getAnnotation(ConfigAnnotation),
                field,
                ExtensionAnnotationRegistry.getHooks(ConfigAnnotation)
        )

        and:
        field = Reflect.on(ExampleApplication).getField('database')
        def databaseComponent = new ComponentNode(
                application,
                field.getAnnotation(DatabaseAnnotation),
                field,
                ExtensionAnnotationRegistry.getHooks(DatabaseAnnotation)
        )
        databaseComponent.addDependency(
                'config.database',
                new ComponentNodeDependency('database', configComponent)
        )

        and:
        initializer.state = ApplicationState.STARTED
        initializer.componentNodes.addAll([configComponent, databaseComponent])

        when:
        initializer.stop()

        then:
        initializer.state == ApplicationState.INITIALIZED

        and:
        application.config == null
        !application.database.connected
        !application.enabled
    }

}
