package it.fulminazzo.blocksmith.application.dependency

import it.fulminazzo.blocksmith.application.MockApplication
import it.fulminazzo.blocksmith.application.MockConfig
import spock.lang.Specification

class FieldOrMethodDependencyTest extends Specification {

    def 'test that getType returns the type at the end of the dependency path'() {
        given:
        def dependency = new FieldOrMethodDependency(path, new MockApplication())

        expect:
        dependency.type == MockConfig.ServerConfig

        where:
        path << ['config.section.server', 'getConfig().section.server']
    }

    def 'test that get returns the value at the end of the dependency path'() {
        given:
        def application = new MockApplication()
        application.config = new MockConfig()
        def dependency = new FieldOrMethodDependency(path, application)

        expect:
        dependency.get() == application.config.section.server

        where:
        path << ['config.section.server', 'getConfig().section.server']
    }

}
