package it.fulminazzo.blocksmith.application

import it.fulminazzo.blocksmith.application.annotation.Empty
import it.fulminazzo.blocksmith.application.annotation.InvalidDependency
import it.fulminazzo.blocksmith.application.annotation.ManyDependencies
import it.fulminazzo.blocksmith.application.annotation.OneDependency
import it.fulminazzo.blocksmith.application.banner.BannerLines
import it.fulminazzo.blocksmith.application.banner.BannerPhase
import it.fulminazzo.blocksmith.application.banner.BannerPlaceholder
import it.fulminazzo.blocksmith.application.banner.BannerPrinter
import it.fulminazzo.blocksmith.application.dependency.ComponentNodeDependency
import it.fulminazzo.blocksmith.reflect.Reflect
import org.slf4j.Logger
import spock.lang.Specification

import java.lang.annotation.Annotation

class ApplicationInitializerTest extends Specification {
    private final LifecycleApplication application = Mock(LifecycleApplication) {
        it.logger >> Mock(Logger)
    }
    private final BannerPrinter bannerPrinter = Mock(BannerPrinter)
    private ApplicationInitializer initializer = new ApplicationInitializer(application)

    void setup() {
        Reflect.on(initializer).set('bannerPrinter', bannerPrinter)
    }

    def 'test that stop suppresses application and component shutdown exceptions'() {
        given:
        def applicationException = new ApplicationException('application shutdown failed')
        def componentException = new ApplicationException('component shutdown failed')
        def application = Mock(LifecycleApplication) {
            onShutdown() >> { throw applicationException }
        }

        and:
        def componentApplication = new MockApplication()
        def componentNode = new ComponentNode(
                componentApplication,
                Mock(Annotation),
                Reflect.on(MockApplication).getField('database'),
                new LifecycleHooks({ _, _ -> }, { _, _ -> throw componentException })
        )

        and:
        initializer = new ApplicationInitializer(application)
        initializer.state = ApplicationState.STARTED
        initializer.initializedComponentNodes.add(componentNode)

        when:
        initializer.stop()

        then:
        def e = thrown(ApplicationException)
        e.suppressed.toList() == [applicationException, componentException]
    }

    def 'test that stop does not call application shutdown before application is started'() {
        given:
        def application = Mock(LifecycleApplication)
        initializer = new ApplicationInitializer(application)
        initializer.state = ApplicationState.LOADING_COMPONENTS

        when:
        initializer.stop()

        then:
        0 * application.onShutdown()
        initializer.state == ApplicationState.INITIALIZED
    }

    def 'test that #method.name with state #state throws ApplicationException'() {
        given:
        initializer.state = state

        when:
        initializer."${method.name}"()

        then:
        thrown(ApplicationException)

        where:
        [method, state] << [
                initialize : [ApplicationState.CREATED],
                start      : [ApplicationState.INITIALIZED],
                stop       : [ApplicationState.STARTED, ApplicationState.STARTING, ApplicationState.LOADING_COMPONENTS]
        ].collectMany { n, s ->
            ApplicationState.values()
                    .findAll { !s.contains(it) }
                    .collect { [ApplicationInitializer.getMethod(n), it] }
        }
    }

    def 'test that extractPlaceholders correctly adds banner placeholders'() {
        given:
        Reflect.on(initializer).set('application', new Base())

        when:
        initializer.extractPlaceholders()

        then:
        1 * bannerPrinter.setPlaceholder(BannerPhase.STARTUP, 'fieldName') { it.get() == 'John' }
        1 * bannerPrinter.setPlaceholder(BannerPhase.STARTUP, 'methodName') { it.get() == 'John' }
        1 * bannerPrinter.setPlaceholder(BannerPhase.INITIALIZATION, 'parentName') { it.get() == 'Steve' }
        1 * bannerPrinter.setPlaceholder(BannerPhase.SHUTDOWN, 'interfaceName') { it.get() == 'Alex' }
        1 * bannerPrinter.setPlaceholder(BannerPhase.SHUTDOWN, 'interfaceName') { it.get() == 'Alex' }
    }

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

    def 'test that populateComponentDependencies correctly adds dependencies paths and names'() {
        given:
        final application = new MockApplication()
        application.config = new MockConfig()

        and:
        final initializer = new ApplicationInitializer(application)

        and:
        def target = new ComponentNode(
                application,
                Stub(OneDependency) {
                    it."${ApplicationInitializer.DEPENDENCIES_FIELD_NAME}"() >> fullPath
                },
                Reflect.on(MockApplication).getField('database'),
                Mock(LifecycleHooks)
        )

        and:
        def dependency = createNode(application, 'config')

        and:
        def componentsMap = [
                database : target,
                (name)   : dependency
        ]

        when:
        initializer.populateComponentDependencies(target, componentsMap)

        then:
        def dependencies = target.dependencies
        dependencies.size() == 1

        and:
        def nodeDependency = dependencies[fullPath]
        nodeDependency != null
        nodeDependency.path == path
        nodeDependency.fullPath == fullPath

        where:
        fullPath                   | name     || path
        'config'                   | 'config' || ''
        'config.section'           | 'config' || 'section'
        'config.section.server'    | 'config' || 'section.server'
        'config.section.server.ip' | 'config' || 'section.server.ip'
    }

    def 'test that populateComponentDependencies does not throw when dependency is a valid field or method'() {
        given:
        final application = new MockApplication()
        application.config = new MockConfig()

        and:
        final initializer = new ApplicationInitializer(application)

        and:
        def target = new ComponentNode(
                application,
                Stub(OneDependency) {
                    it."${ApplicationInitializer.DEPENDENCIES_FIELD_NAME}"() >> path
                },
                Reflect.on(application).getField('database'),
                Mock(LifecycleHooks)
        )

        when:
        initializer.populateComponentDependencies(target, [database : target])

        then:
        def dependencies = target.dependencies
        dependencies.size() == 1

        and:
        dependencies[path] != null

        where:
        path << ['config', 'getConfig()']
    }

    def 'test that populateComponentDependencies throws when dependency is not present in components map and is not a valid field or method'() {
        given:
        final application = new MockApplication()
        application.config = new MockConfig()

        and:
        final initializer = new ApplicationInitializer(application)

        and:
        def target = new ComponentNode(
                application,
                Stub(OneDependency) {
                    it."${ApplicationInitializer.DEPENDENCIES_FIELD_NAME}"() >> 'invalid'
                },
                Reflect.on(application).getField('database'),
                Mock(LifecycleHooks)
        )

        when:
        initializer.populateComponentDependencies(target, [database : target])

        then:
        def e = thrown(ApplicationException)
        e.message ==~ /.*field.*'invalid'.*${MockApplication.name}.*'invalid'.*/
    }

    def 'test that setState prints banner lines if association is valid'() {
        given:
        initializer.bannerPrinter.setLines(BannerPhase.STARTUP, ['Hello, World!'])

        when:
        initializer.state = ApplicationState.STARTED

        then:
        1 * bannerPrinter.printLines(application.logger, BannerPhase.STARTUP)

        where:
        state                               | phase
        ApplicationState.LOADING_COMPONENTS | BannerPhase.INITIALIZATION
        ApplicationState.STARTED            | BannerPhase.STARTUP
        ApplicationState.STOPPING           | BannerPhase.SHUTDOWN
    }

    def 'test that setState does not print anything if association is invalid'() {
        given:
        initializer.bannerPrinter.setLines(BannerPhase.STARTUP, ['Hello, World!'])

        when:
        initializer.state = state

        then:
        0 * bannerPrinter.printLines(_, _)

        where:
        state << ApplicationState.values().findAll {
            it !in [ApplicationState.LOADING_COMPONENTS, ApplicationState.STARTED, ApplicationState.STOPPING]
        }
    }

    def 'test that extractBannerLines returns all banner lines'() {
        when:
        def actual = ApplicationInitializer.extractBannerLines(Base).collect { it.lines()[0] }

        then:
        actual.contains('Parent interface')
        actual.contains('Parent')

        and:
        actual.contains('Base interface parent')
        actual.contains('Base interface')
        actual.contains('Base 1')
        actual.contains('Base 2')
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
        target.addDependency(path, new ComponentNodeDependency(
                'section.server.ip',
                createNode(application, 'config')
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
        def database = createNode('database')
        def config = createNode('config')
        def debug = createNode('debug')
        database.addDependency('config', new ComponentNodeDependency('', config))
        config.addDependency('debug', new ComponentNodeDependency('', debug))

        when:
        def sortedNodes = ApplicationInitializer.sortNodes(new LinkedHashSet([database, config, debug]))

        then:
        sortedNodes.toList() == [debug, config, database]
    }

    def 'test that sortNodes throws ApplicationException for circular dependencies'() {
        given:
        def database = createNode('database')
        def config = createNode('config')
        database.addDependency('config', new ComponentNodeDependency('', config))
        config.addDependency('database', new ComponentNodeDependency('', database))

        when:
        ApplicationInitializer.sortNodes(new LinkedHashSet([database, config]))

        then:
        def e = thrown(ApplicationException)
        e.message ==~ /.*Circular dependency.*'database'.*/
    }

    def 'test that formatMillis of #time returns #expected'() {
        expect:
        ApplicationInitializer.formatMillis(time) == expected

        where:
        time  || expected
        -1    || 'N/A'
        0     || '0s'
        1     || '0.001s'
        10    || '0.01s'
        11    || '0.011s'
        100   || '0.100s'
        101   || '0.101s'
        1000  || '1s'
        1001  || '1.001s'
        1010  || '1.01s'
        1011  || '1.011s'
        1100  || '1.100s'
        1101  || '1.101s'
        60000 || '60s'
        60001 || '60.001s'
        60010 || '60.01s'
        60011 || '60.011s'
        60100 || '60.100s'
        60101 || '60.101s'
    }

    def 'test that addComponentDependency of a circular dependency throws ApplicationException'() {
        given:
        def node = createNode('database')
        def path = 'database.value'

        when:
        ApplicationInitializer.addComponentDependency(node, node, path, path)

        then:
        def e = thrown(ApplicationException)
        e.message ==~ /.*'database'.*/
    }

    def 'test that addComponentDependency of an invalid path throws ApplicationException'() {
        given:
        def target = createNode('database')
        def dependency = createNode('config')
        def path = 'section.server.missing'

        when:
        ApplicationInitializer.addComponentDependency(target, dependency, path, path)

        then:
        def e = thrown(ApplicationException)
        e.message ==~ /.*'missing'.*/
    }

    ComponentNode createNode(final String componentName) {
        def application = new MockApplication()
        application.config = new MockConfig()
        return createNode(application, componentName)
    }

    ComponentNode createNode(final MockApplication application, final String componentName) {
        return new ComponentNode(
                application,
                Mock(Annotation),
                Reflect.on(MockApplication).getField(componentName),
                Mock(LifecycleHooks)
        )
    }

    @BannerLines(lines = 'Parent interface', phases = BannerPhase.STARTUP)
    static interface ParentInterface {

    }

    @BannerLines(lines = 'Parent', phases = BannerPhase.STARTUP)
    static abstract class Parent implements ParentInterface {

        @BannerPlaceholder(value = 'parentName', phases = BannerPhase.INITIALIZATION)
        String PARENT_NAME = 'Steve'

    }

    @BannerLines(lines = 'Base interface parent', phases = BannerPhase.STARTUP)
    static interface BaseInterfaceParent {

        @BannerPlaceholder(value = 'interfaceName', phases = BannerPhase.SHUTDOWN)
        static String interfaceName() {
            return 'Alex'
        }

    }

    @BannerLines(lines = 'Base interface', phases = BannerPhase.STARTUP)
    static interface BaseInterface extends BaseInterfaceParent {

        @BannerPlaceholder(value = 'interfaceName', phases = BannerPhase.SHUTDOWN)
        String INTERFACE_NAME = 'Alex'


    }

    @BannerLines(lines = 'Base 1', phases = BannerPhase.STARTUP)
    @BannerLines(lines = 'Base 2', phases = BannerPhase.STARTUP)
    final class Base extends Parent implements BaseInterface, LifecycleApplication {

        @Delegate
        LifecycleApplication delegate = application

        @BannerPlaceholder(value = 'fieldName', phases = BannerPhase.STARTUP)
        String fieldName = 'John'

        @BannerPlaceholder(value = 'methodName', phases = BannerPhase.STARTUP)
        String methodName() {
            return 'John'
        }

    }

}
