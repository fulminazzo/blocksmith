package it.fulminazzo.blocksmith.application

import it.fulminazzo.blocksmith.application.dependency.ComponentDependency
import it.fulminazzo.blocksmith.application.dependency.ComponentNodeDependency
import spock.lang.Specification

import java.lang.annotation.Annotation

class ComponentNodeTest extends Specification {

    def 'test that addDependency correctly adds dependency'() {
        given:
        def node = createNode()
        def dependency = Mock(ComponentDependency)

        when:
        node.addDependency('dependency', dependency)

        then:
        node.dependencies['dependency'] == dependency
    }

    def 'test that getDependency returns the value matching the requested field type'() {
        given:
        def application = new MockApplication()
        application.config = new MockConfig()
        def dependencyNode = new ComponentNode(
                application,
                Mock(Annotation),
                ConfiguredApplication.getDeclaredField('config'),
                Mock(LifecycleHooks)
        )
        def node = createNode()
        node.addDependency('config.section.server', new ComponentNodeDependency('section.server', dependencyNode))

        expect:
        node.getDependency(MockConfig.ServerConfig) == application.config.section.server
    }

    def 'test that getNodeDependencies returns only component node dependencies'() {
        given:
        def node = createNode()
        def dependencyNode = createNode()
        def nodeDependency = new ComponentNodeDependency('dependency', dependencyNode)
        node.addDependency('node', nodeDependency)
        node.addDependency('other', Mock(ComponentDependency))

        expect:
        node.nodeDependencies == ([nodeDependency] as Set)
    }

    def 'test that getDependency throws ApplicationException when no matching dependency exists'() {
        given:
        def node = createNode()

        when:
        node.getDependency(MockConfig)

        then:
        def e = thrown(ApplicationException)
        e.message ==~ /.*'${MockConfig.name}'.*/
    }

    ComponentNode createNode() {
        return new ComponentNode(
                Mock(Application),
                Mock(Annotation),
                ConfiguredApplication.getDeclaredField('config'),
                Mock(LifecycleHooks)
        )
    }

}
