package it.fulminazzo.blocksmith.application

import it.fulminazzo.blocksmith.application.annotation.Empty
import it.fulminazzo.blocksmith.application.annotation.InvalidDependency
import it.fulminazzo.blocksmith.application.annotation.ManyDependencies
import it.fulminazzo.blocksmith.application.annotation.OneDependency
import spock.lang.Specification

import java.lang.annotation.Annotation

class ApplicationInitializerTest extends Specification {

    def 'test that extractDependencies of #annotation returns #expected'() {
        given:
        def component = Mock(ApplicationComponent) {
            it.annotation >> annotation
        }

        expect:
        ApplicationInitializer.extractDependencies(component) == expected

        where:
        annotation                                                                                       || expected
        Stub(Empty)                                                                                      || []
        Stub(OneDependency) {
            it."${ApplicationInitializer.DEPENDENCIES_FIELD_NAME}"() >> 'Hello'
        }                                                                                                || ['Hello']
        Stub(ManyDependencies) {
            it."${ApplicationInitializer.DEPENDENCIES_FIELD_NAME}"() >> (['Hello', 'world'] as String[])
        }                                                                                                || ['Hello', 'world']
    }

    def 'test that extractDependencies throws for invalid type'() {
        given:
        def component = Mock(ApplicationComponent) {
            it.name >> 'TestComponent'
            it.annotation >> Stub(InvalidDependency) >> { it."${ApplicationInitializer.DEPENDENCIES_FIELD_NAME}"() >> 10 }
        }

        when:
        ApplicationInitializer.extractDependencies(component)

        then:
        def e = thrown(ApplicationException)
        e.message ==~ /.*${ApplicationInitializer.DEPENDENCIES_FIELD_NAME}.*${component.name}.*${Integer.typeName}.*/
    }

    def 'test that createFieldContext sets dependency variables'() {
        given:
        final path = 'config.section.server.ip'

        and:
        def application = new MockApplication()
        application.config = new MockConfig()
        def target = createNode(application, 'database')
        target.addDependency(path, new FieldDependency(
                createNode(application, 'config'),
                'section.server.ip'
        ))
        def baseContext = new ApplicationContext(application, [existing : 'base value'])

        when:
        def context = ApplicationInitializer.createFieldContext(target, baseContext)

        then:
        baseContext.environment == [existing : 'base value']
        context.environment == baseContext.environment + [(path) : '127.0.0.1']
    }

    def 'test that addFieldDependency correctly adds valid dependency'() {
        given:
        def application = new MockApplication()
        application.config = new MockConfig()
        def target = createNode(application, 'database')
        def dependency = createNode(application, 'config')

        when:
        ApplicationInitializer.addFieldDependency(target, dependency, path)

        then:
        def fieldDependency = target.getDependencies().get(path)
        fieldDependency != null
        fieldDependency.path == expectedPath

        and:
        target.getDependencies().size() == 1

        where:
        path                       || expectedPath
        'config'                   || ''
        'config.section'           || 'section'
        'config.section.server'    || 'section.server'
        'config.section.server.ip' || 'section.server.ip'
    }

    def 'test that addFieldDependency of a circular dependency throws ApplicationException'() {
        given:
        def application = new MockApplication()
        def node = createNode(application, 'database')

        when:
        ApplicationInitializer.addFieldDependency(node, node, 'database.value')

        then:
        def e = thrown(ApplicationException)
        e.message ==~ /.*'database'.*/
    }

    def 'test that addFieldDependency of an invalid path throws ApplicationException'() {
        given:
        def application = new MockApplication()
        application.config = new MockConfig()
        def target = createNode(application, 'database')
        def dependency = createNode(application, 'config')

        when:
        ApplicationInitializer.addFieldDependency(target, dependency, 'config.section.server.missing')

        then:
        def e = thrown(ApplicationException)
        e.message ==~ /.*'missing'.*/
    }

    private FieldNode createNode(final MockApplication application, final String fieldName) {
        new FieldNode(
                application,
                Mock(Annotation),
                Reflect.on(MockApplication).getField(fieldName),
                Mock(LifecycleHooks)
        )
    }

}