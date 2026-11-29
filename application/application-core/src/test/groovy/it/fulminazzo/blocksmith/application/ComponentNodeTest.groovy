package it.fulminazzo.blocksmith.application

import java.lang.annotation.Annotation

import spock.lang.Specification

class ComponentNodeTest extends Specification {

    def 'test that addDependency correctly adds dependency'() {
        given:
        def node = createNode()
        def dependencyNode = createNode()
        def dependency = new ComponentDependency(dependencyNode, '')

        when:
        node.addDependency('dependency', dependency)

        then:
        node.getDependencies().get('dependency') == dependency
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

    private ComponentNode createNode() {
        new ComponentNode(
                Mock(Application),
                Mock(Annotation),
                MockApplication.getDeclaredField('config'),
                Mock(LifecycleHooks)
        )
    }

}