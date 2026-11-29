package it.fulminazzo.blocksmith.application

import java.lang.annotation.Annotation

import spock.lang.Specification

class FieldNodeTest extends Specification {

    def 'test that addDependency correctly adds dependency'() {
        given:
        def node = createNode()
        def dependencyNode = createNode()
        def dependency = new FieldDependency(dependencyNode, '')

        when:
        node.addDependency('dependency', dependency)

        then:
        node.getDependencies().get('dependency') == dependency
    }

    def 'test that addDependency throws ApplicationException for a circular dependency'() {
        given:
        def node = createNode()
        def dependency = new FieldDependency(node, '')

        when:
        node.addDependency('dependency', dependency)

        then:
        def e = thrown(ApplicationException)
        e.message ==~ /.*'config'.*/
    }

    private FieldNode createNode() {
        new FieldNode(
                Mock(Application),
                Mock(Annotation),
                MockApplication.getDeclaredField('config'),
                Mock(LifecycleHooks)
        )
    }

}