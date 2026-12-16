package it.fulminazzo.blocksmith.config

import org.gradle.testfixtures.ProjectBuilder
import spock.lang.Specification

class ConfigurationSpecTest extends Specification {

    def 'test that beans executes action on configuration beans'() {
        given:
        def project = ProjectBuilder.builder().build()
        def objects = project.objects

        and:
        def configurationSpec = objects.newInstance(ConfigurationSpec)

        when:
        configurationSpec.beans { it.create('test') }

        then:
        configurationSpec.configurationBeans.findByName('test') != null
    }

}
