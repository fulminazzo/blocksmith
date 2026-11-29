package it.fulminazzo.blocksmith.application

import spock.lang.Specification

import java.lang.annotation.Annotation

class ComponentNodeTest extends Specification {

    def 'test that addDependency correctly adds dependency'() {
        given:
        def node = createNode()
        def dependencyNode = createNode()
        def dependency = new ComponentDependency(dependencyNode, '')

        when:
        node.addDependency('dependency', dependency)

        then:
        node.dependencies['dependency'] == dependency
    }

    def 'test that addDependency throws ApplicationException for a circular dependency'() {
        given:
        def node = createNode()
        def dependency = new ComponentDependency(node, '')

        when:
        node.addDependency('dependency', dependency)

        then:
        def e = thrown(ApplicationException)
        e.message ==~ /.*'config'.*/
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
