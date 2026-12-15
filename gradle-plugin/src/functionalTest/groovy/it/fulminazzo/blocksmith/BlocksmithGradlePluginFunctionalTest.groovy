package it.fulminazzo.blocksmith

import spock.lang.Specification
import org.gradle.testkit.runner.GradleRunner

class BlocksmithGradlePluginFunctionalTest extends Specification {
    private final File projectDir = new File('build/resources/functionalTest/project')
    private final File buildFile = new File(projectDir, 'build.gradle')
    private final File settingsFile = new File(projectDir, 'settings.gradle')
    private final File configBeanFile = new File(projectDir, 'src/main/java/it/fulminazzo/blocksmith/ConfigBean.java')
    private final File configFile = new File(projectDir, 'src/main/resources/config.yml')

    void setup() {
        projectDir.deleteDir()

        projectDir.mkdirs()
        buildFile << """plugins {
    id('java')
    id('it.fulminazzo.blocksmith-gradle-plugin')
}

blocksmith {
    configuration {
        beans {
            create('ConfigBean')
        }
    }
}"""
        settingsFile.createNewFile()

        configBeanFile.parentFile.mkdirs()
        configFile.parentFile.mkdirs()
        configFile << 'message: \'Hello, world!\''
    }

    def 'test that project successfully generates bean on task execution'() {
        given:
        def expectedLines = new File(projectDir.parentFile, 'ExpectedGeneratedClass.java').readLines()

        def runner = GradleRunner.create()
        runner.forwardOutput()
        runner.withPluginClasspath()
        runner.withArguments('generateConfigBeanConfigurationBean')
        runner.withProjectDir(projectDir)

        and:
        runner.build()

        expect:
        configBeanFile.exists()

        and:
        configBeanFile.readLines() == expectedLines
    }

}
