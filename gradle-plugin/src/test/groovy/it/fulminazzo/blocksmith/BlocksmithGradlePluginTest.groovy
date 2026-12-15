package it.fulminazzo.blocksmith

import org.gradle.testfixtures.ProjectBuilder
import spock.lang.Specification

class BlocksmithGradlePluginTest extends Specification {

    def 'test that plugin registers task only if java plugin is applied'() {
        given:
        def project = ProjectBuilder.builder().build()

        and:
        if (applied) project.plugins.apply('java')

        when:
        project.plugins.apply('it.fulminazzo.blocksmith-gradle-plugin')
        project.extensions.getByType(BlocksmithExtension)
                .configurationSpec
                .configurationBeans
                .create('ConfigBean')

        then:
        def tasks = project.tasks.matching { it.name.contains('generateConfigBeanConfigurationBean') }
        applied ? !tasks.empty : tasks.empty

        where:
        applied << [true, false]
    }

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
