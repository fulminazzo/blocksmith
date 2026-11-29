package it.fulminazzo.blocksmith.application

import it.fulminazzo.blocksmith.application.annotation.Empty
import it.fulminazzo.blocksmith.application.annotation.InvalidDependency
import it.fulminazzo.blocksmith.application.annotation.ManyDependencies
import it.fulminazzo.blocksmith.application.annotation.OneDependency
import it.fulminazzo.blocksmith.reflect.Reflect
import spock.lang.Specification

import java.lang.annotation.Annotation

class ApplicationInitializerTest extends Specification {
    private ApplicationInitializer initializer = new ApplicationInitializer(Mock(BlocksmithApplication))

    def 'test that extractComponents extracts components in correct order'() {
        given:
        def initializer = new ApplicationInitializer(new MockApplication())

        and:
        final componentsMap = [:]

        when:
        def components = initializer.extractComponents(componentsMap)

        then:
        components.size() == 5
        components[0].name == 'debug'
        components[1].name == 'instance'
        components[2].name == 'config'
        components[3].name == 'versionConfig'
        components[4].name == 'database'

        and:
        componentsMap.size() == 5
        componentsMap.keySet() == ['debug', 'instance', 'config', 'versionConfig', 'database'].toSet()
    }

    def 'test that extractComponents of multiply annotated components throws ApplicationException'() {
        given:
        def initializer = new ApplicationInitializer(new DualAnnotatedFieldApplication())

        when:
        initializer.extractComponents([:])

        then:
        def e = thrown(ApplicationException)
        e.message ==~ /.*'database'.*/
    }

    def 'test that extractComponents of repeated component names throws ApplicationException'() {
        given:
        def initializer = new ApplicationInitializer(new RepeatedFieldApplication())

        when:
        initializer.extractComponents([:])

        then:
        def e = thrown(ApplicationException)
        e.message ==~ /.*'debug'.*${MockApplicationHelper.typeName}.*/
    }

    def 'test that extractComponents extracts configured application components in correct order'() {
        given:
        def componentsMap = [:]

        when:
        def components = initializer.extractComponents(ConfiguredApplication, componentsMap)

        then:
        components.size() == 2
        components[0].name == 'config'
        components[1].name == 'versionConfig'

        and:
        componentsMap.size() == 2
        componentsMap.keySet() == ['config', 'versionConfig'].toSet()
    }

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

    def 'test that createComponentContext sets dependency variables'() {
        given:
        final path = 'config.section.server.ip'

        and:
        def application = new MockApplication()
        application.config = new MockConfig()
        def target = createNode(application, 'database')
        target.addDependency(path, new ComponentDependency(
                createNode(application, 'config'),
                'section.server.ip'
        ))
        def baseContext = new ApplicationContext(application, [existing : 'base value'])

        when:
        def context = ApplicationInitializer.createComponentContext(target, baseContext)

        then:
        baseContext.environment == [existing : 'base value']
        context.environment == baseContext.environment + [(path) : '127.0.0.1']
    }

    def 'test that sortNodes sorts nodes by their dependencies'() {
        given:
        def application = new MockApplication()
        def database = createNode(application, 'database')
        def config = createNode(application, 'config')
        def debug = createNode(application, 'debug')
        database.addDependency('config', new ComponentDependency(config, ''))
        config.addDependency('debug', new ComponentDependency(debug, ''))

        when:
        def sortedNodes = ApplicationInitializer.sortNodes(new LinkedHashSet([database, config, debug]))

        then:
        sortedNodes.toList() == [debug, config, database]
    }

    def 'test that sortNodes throws ApplicationException for circular dependencies'() {
        given:
        def application = new MockApplication()
        def database = createNode(application, 'database')
        def config = createNode(application, 'config')
        database.addDependency('config', new ComponentDependency(config, ''))
        config.addDependency('database', new ComponentDependency(database, ''))

        when:
        ApplicationInitializer.sortNodes(new LinkedHashSet([database, config]))

        then:
        def e = thrown(ApplicationException)
        e.message ==~ /.*Circular dependency.*'database'.*/
    }

    def 'test that addComponentDependency of a circular dependency throws ApplicationException'() {
        given:
        def application = new MockApplication()
        def node = createNode(application, 'database')

        when:
        ApplicationInitializer.addComponentDependency(node, node, 'database.value')

        then:
        def e = thrown(ApplicationException)
        e.message ==~ /.*'database'.*/
    }

    def 'test that addComponentDependency of an invalid path throws ApplicationException'() {
        given:
        def application = new MockApplication()
        application.config = new MockConfig()
        def target = createNode(application, 'database')
        def dependency = createNode(application, 'config')

        when:
        ApplicationInitializer.addComponentDependency(target, dependency, 'section.server.missing')

        then:
        def e = thrown(ApplicationException)
        e.message ==~ /.*'missing'.*/
    }

    private ComponentNode createNode(final MockApplication application, final String componentName) {
        new ComponentNode(
                application,
                Mock(Annotation),
                Reflect.on(MockApplication).getField(componentName),
                Mock(LifecycleHooks)
        )
    }

}