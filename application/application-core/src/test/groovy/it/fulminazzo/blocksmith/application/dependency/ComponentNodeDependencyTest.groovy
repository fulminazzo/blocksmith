package it.fulminazzo.blocksmith.application.dependency

import it.fulminazzo.blocksmith.application.ComponentNode
import it.fulminazzo.blocksmith.application.ConfiguredApplication
import it.fulminazzo.blocksmith.application.LifecycleHooks
import it.fulminazzo.blocksmith.application.MockApplication
import it.fulminazzo.blocksmith.application.MockConfig
import spock.lang.Specification

import java.lang.annotation.Annotation

class ComponentNodeDependencyTest extends Specification {

    def 'test that getType returns the type at the end of the dependency path'() {
        given:
        def dependency = new ComponentNodeDependency('section.server', createNode(new MockApplication()))

        expect:
        dependency.type == MockConfig.ServerConfig
    }

    def 'test that get returns the value at the end of the dependency path'() {
        given:
        def application = new MockApplication()
        application.config = new MockConfig()
        def dependency = new ComponentNodeDependency('section.server', createNode(application))

        expect:
        dependency.get() == application.config.section.server
    }

    def 'test that getFullPath includes the component name'() {
        given:
        def dependency = new ComponentNodeDependency(path, createNode(new MockApplication()))

        expect:
        dependency.fullPath == fullPath

        where:
        path             | fullPath
        ''               | 'config'
        'section'        | 'config.section'
        'section.server' | 'config.section.server'
    }

    ComponentNode createNode(final MockApplication application) {
        return new ComponentNode(
                application,
                Mock(Annotation),
                ConfiguredApplication.getDeclaredField('config'),
                Mock(LifecycleHooks)
        )
    }

}
