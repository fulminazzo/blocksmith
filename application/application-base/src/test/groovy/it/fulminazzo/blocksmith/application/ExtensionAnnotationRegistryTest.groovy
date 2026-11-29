package it.fulminazzo.blocksmith.application

import spock.lang.Specification

class ExtensionAnnotationRegistryTest extends Specification {

    def 'test that register stores the startup and shutdown hooks'() {
        given:
        def onStartup = Mock(ExtensionAnnotationHook)
        def onShutdown = Mock(ExtensionAnnotationHook)

        when:
        ExtensionAnnotationRegistry.register(Deprecated, onStartup, onShutdown)
        def hooks = ExtensionAnnotationRegistry.getHooks(Deprecated)

        then:
        hooks.onStartup == onStartup
        hooks.onShutdown == onShutdown
    }

    def 'test that getHooks returns registered lifecycle hooks'() {
        given:
        def lifecycleHooks = new LifecycleHooks(
                Mock(ExtensionAnnotationHook),
                Mock(ExtensionAnnotationHook)
        )
        ExtensionAnnotationRegistry.register(SuppressWarnings, lifecycleHooks)

        expect:
        ExtensionAnnotationRegistry.getHooks(SuppressWarnings) == lifecycleHooks

        and:
        ExtensionAnnotationRegistry.isRegistered(SuppressWarnings)
    }

    def 'test that getHooks throws when no hooks are registered'() {
        when:
        ExtensionAnnotationRegistry.getHooks(FunctionalInterface)

        then:
        def e = thrown(ApplicationException)
        e.message ==~ /.*\Q${FunctionalInterface.typeName}\E.*/
    }

}
