package it.fulminazzo.blocksmith

import org.gradle.testfixtures.ProjectBuilder
import spock.lang.Specification

class BlocksmithGradlePluginTest extends Specification {

    def 'test that plugin registers extension'() {
        given:
        def project = ProjectBuilder.builder().build()

        and:
        project.plugins.apply('java')

        when:
        project.plugins.apply('it.fulminazzo.blocksmith-gradle-plugin')

        then:
        project.extensions.findByName('blocksmith') != null
    }

}
