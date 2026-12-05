package it.fulminazzo.blocksmith

import spock.lang.Specification
import org.gradle.testkit.runner.GradleRunner

class BlocksmithGradlePluginFunctionalTest extends Specification {
    private final File projectDir = new File('build/resources/functionalTest/project')
    private final File buildFile = new File(projectDir, 'build.gradle')
    private final File settingsFile = new File(projectDir, 'settings.gradle')

    void setup() {
        projectDir.deleteDir()

        projectDir.mkdirs()
        buildFile << """plugins {
                id('it.fulminazzo.blocksmith-gradle-plugin')
            }"""
        settingsFile.createNewFile()
    }

    def 'test that project can run task'() {
        given:
        def runner = GradleRunner.create()
        runner.forwardOutput()
        runner.withPluginClasspath()
        runner.withArguments('greeting')
        runner.withProjectDir(projectDir)

        and:
        def result = runner.build()

        expect:
        result.output.contains('Hello from plugin \'it.fulminazzo.blocksmith-gradle-plugin\'')
    }

}
