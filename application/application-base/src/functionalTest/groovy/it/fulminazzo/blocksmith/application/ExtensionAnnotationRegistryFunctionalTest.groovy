package it.fulminazzo.blocksmith.application

import spock.lang.Specification

class ExtensionAnnotationRegistryFunctionalTest extends Specification {

    def 'test that custom annotations are registered and correctly executed'() {
        given:
        final application = Mock(Application) {
            it.version >> '1.0.0'
        }
        final environment = ['debug' : false]
        final context = new ApplicationContext(application, environment)
        final component = Mock(ApplicationComponent) {
            it.annotation >> Mock(Version) { it.dependsOn() >> 'debug' }
        }

        when:
        def hooks = ExtensionAnnotationRegistry.getHooks(Version)

        then:
        hooks != null

        when:
        hooks.onStartup.execute(context, component)

        then:
        1 * component.set('1.0.0')

        when:
        environment.debug = true
        hooks.onStartup.execute(context, component)

        then:
        1 * component.set('1.0.0-debug')

        when:
        hooks.onShutdown.execute(context, component)

        then:
        1 * component.set(null)
    }

}
