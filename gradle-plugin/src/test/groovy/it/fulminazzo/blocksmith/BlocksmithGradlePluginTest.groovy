package it.fulminazzo.blocksmith

import org.gradle.testfixtures.ProjectBuilder
import spock.lang.Specification

class BlocksmithGradlePluginTest extends Specification {

    def 'test that plugin registers task'() {
        given:
        def project = ProjectBuilder.builder().build()

        when:
        project.plugins.apply('it.fulminazzo.blocksmith-gradle-plugin')

        then:
        project.tasks.named('greeting') != null
    }

    def 'test that greeting task action runs'() {
        given:
        def project = ProjectBuilder.builder().build()
        project.plugins.apply('it.fulminazzo.blocksmith-gradle-plugin')
        def greeting = project.tasks.named('greeting').get()
        def output = new ByteArrayOutputStream()
        def originalOut = System.out

        when:
        try {
            System.out = new PrintStream(output)
            greeting.actions*.execute(greeting)
        } finally {
            System.out = originalOut
        }

        then:
        output.toString('UTF-8').contains('Hello from plugin \'it.fulminazzo.blocksmith-gradle-plugin\'')
    }

}
