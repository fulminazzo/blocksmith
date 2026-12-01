//file:noinspection unused
package it.fulminazzo.blocksmith.application.dependency

import it.fulminazzo.blocksmith.application.ApplicationException
import it.fulminazzo.blocksmith.application.MockConfig
import org.jetbrains.annotations.NotNull
import spock.lang.Specification

import java.lang.reflect.Type

class ComponentDependencyTest extends Specification {

    def 'test that resolve correctly traverses path'() {
        given:
        def dependency = new MockDependency(path, type, type)

        when:
        dependency.resolve()

        then:
        noExceptionThrown()

        where:
        path                               | type
        ''                                 | String
        'ip'                               | MockConfig.ServerConfig
        'getIp()'                          | MockConfig.ServerConfig
        'server.ip'                        | MockConfig.MockSection
        'server.getIp()'                   | MockConfig.MockSection
        'getServer().ip'                   | MockConfig.MockSection
        'getServer().getIp()'              | MockConfig.MockSection
        'section.server.ip'                | MockConfig
        'section.server.getIp()'           | MockConfig
        'section.getServer().ip'           | MockConfig
        'section.getServer().getIp()'      | MockConfig
        'getSection().server.ip'           | MockConfig
        'getSection().server.getIp()'      | MockConfig
        'getSection().getServer().ip'      | MockConfig
        'getSection().getServer().getIp()' | MockConfig
    }

    def 'test that getType returns the type at the end of the dependency path'() {
        given:
        def dependency = new MockDependency('section.server', MockConfig, new MockConfig())

        expect:
        dependency.type == MockConfig.ServerConfig
    }

    def 'test that resolve of method not found throws ApplicationException'() {
        given:
        def dependency = new MockDependency('server.methodThatDoesNotExist()', MockConfig.MockSection, new MockConfig.MockSection())

        when:
        dependency.resolve()

        then:
        def e = thrown(ApplicationException)
        e.message ==~ /.*methodThatDoesNotExist.*\Q${MockConfig.ServerConfig.typeName}\E.*/
    }

    def 'test that resolve of field not found throws ApplicationException'() {
        given:
        def dependency = new MockDependency('server.fieldThatDoesNotExist', MockConfig.MockSection, new MockConfig.MockSection())

        when:
        dependency.resolve()

        then:
        def e = thrown(ApplicationException)
        e.message ==~ /.*fieldThatDoesNotExist.*\Q${MockConfig.ServerConfig.typeName}\E.*/
    }

    def 'test that get correctly traverses path'() {
        given:
        def dependency = new MockDependency(path, object.class, object)

        when:
        def value = dependency.get()

        then:
        value == '127.0.0.1'

        where:
        path                               | object
        ''                                 | '127.0.0.1'
        'ip'                               | new MockConfig.ServerConfig()
        'getIp()'                          | new MockConfig.ServerConfig()
        'server.ip'                        | new MockConfig.MockSection()
        'server.getIp()'                   | new MockConfig.MockSection()
        'getServer().ip'                   | new MockConfig.MockSection()
        'getServer().getIp()'              | new MockConfig.MockSection()
        'section.server.ip'                | new MockConfig()
        'section.server.getIp()'           | new MockConfig()
        'section.getServer().ip'           | new MockConfig()
        'section.getServer().getIp()'      | new MockConfig()
        'getSection().server.ip'           | new MockConfig()
        'getSection().server.getIp()'      | new MockConfig()
        'getSection().getServer().ip'      | new MockConfig()
        'getSection().getServer().getIp()' | new MockConfig()
    }

    def 'test that get of method not found throws ApplicationException'() {
        given:
        def dependency = new MockDependency('server.methodThatDoesNotExist()', MockConfig.MockSection, new MockConfig.MockSection())

        when:
        dependency.get()

        then:
        def e = thrown(ApplicationException)
        e.message ==~ /.*methodThatDoesNotExist.*\Q${MockConfig.ServerConfig.typeName}\E.*/
    }

    def 'test that get of field not found throws ApplicationException'() {
        given:
        def dependency = new MockDependency('server.fieldThatDoesNotExist', MockConfig.MockSection, new MockConfig.MockSection())

        when:
        dependency.get()

        then:
        def e = thrown(ApplicationException)
        e.message ==~ /.*fieldThatDoesNotExist.*\Q${MockConfig.ServerConfig.typeName}\E.*/
    }

    static final class MockDependency extends ComponentDependency {
        final Type dependencyType
        final Object baseDependency

        MockDependency(final @NotNull String path, final @NotNull Type dependencyType, final @NotNull Object baseDependency) {
            super(path)
            this.dependencyType = dependencyType
            this.baseDependency = baseDependency
        }

    }

}
