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

    def 'test that extractFields extracts fields in correct order'() {
        given:
        def initializer = new ApplicationInitializer(new MockApplication())

        and:
        final fieldsMap = [:]

        when:
        def fields = initializer.extractFields(fieldsMap)

        then:
        fields.size() == 5
        fields[0].name == 'debug'
        fields[1].name == 'instance'
        fields[2].name == 'config'
        fields[3].name == 'versionConfig'
        fields[4].name == 'database'

        and:
        fieldsMap.size() == 5
        fieldsMap.keySet() == ['debug', 'instance', 'config', 'versionConfig', 'database'].toSet()
    }

    def 'test that extractFields of multiply annotated fields throws ApplicationException'() {
        given:
        def initializer = new ApplicationInitializer(new DualAnnotatedFieldApplication())

        when:
        initializer.extractFields([:])

        then:
        def e = thrown(ApplicationException)
        e.message ==~ /.*'database'.*/
    }

    def 'test that extractFields of repeated component names throws ApplicationException'() {
        given:
        def initializer = new ApplicationInitializer(new RepeatedFieldApplication())

        when:
        initializer.extractFields([:])

        then:
        def e = thrown(ApplicationException)
        e.message ==~ /.*'debug'.*${MockApplicationHelper.typeName}.*/
    }

    def 'test that extractFields extracts configured application fields in correct order'() {
        given:
        def fieldsMap = [:]

        when:
        def fields = initializer.extractFields(ConfiguredApplication, fieldsMap)

        then:
        fields.size() == 2
        fields[0].name == 'config'
        fields[1].name == 'versionConfig'

        and:
        fieldsMap.size() == 2
        fieldsMap.keySet() == ['config', 'versionConfig'].toSet()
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

    def 'test that sortNodes sorts nodes by their dependencies'() {
        given:
        def application = new MockApplication()
        def database = createNode(application, 'database')
        def config = createNode(application, 'config')
        def debug = createNode(application, 'debug')
        database.addDependency('config', new FieldDependency(config, ''))
        config.addDependency('debug', new FieldDependency(debug, ''))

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
        database.addDependency('config', new FieldDependency(config, ''))
        config.addDependency('database', new FieldDependency(database, ''))

        when:
        ApplicationInitializer.sortNodes(new LinkedHashSet([database, config]))

        then:
        def e = thrown(ApplicationException)
        e.message ==~ /.*Circular dependency.*'database'/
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
        ApplicationInitializer.addFieldDependency(target, dependency, 'section.server.missing')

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