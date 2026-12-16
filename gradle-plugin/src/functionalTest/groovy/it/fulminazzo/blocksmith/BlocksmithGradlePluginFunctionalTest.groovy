package it.fulminazzo.blocksmith

import org.gradle.testkit.runner.GradleRunner
import spock.lang.Specification

class BlocksmithGradlePluginFunctionalTest extends Specification {
    private static final String SPIGOT = 'org.spigotmc:spigot-api:1.21.4-R0.1-SNAPSHOT'
    private static final String BUNGEECORD = 'net.md-5:bungeecord-api:1.21-R0.4'
    private static final String VELOCITY = 'com.velocitypowered:velocity-api:3.4.0-SNAPSHOT'
    private static final String FOLIA = 'dev.folia:folia-api:1.21.4-R0.1-SNAPSHOT'

    private static final String APPLICATION_BUKKIT = "${BlocksmithGradlePlugin.APPLICATION_MODULE_NAME}-bukkit"
    private static final String APPLICATION_BUNGEECORD = "${BlocksmithGradlePlugin.APPLICATION_MODULE_NAME}-bungeecord"
    private static final String APPLICATION_VELOCITY = "${BlocksmithGradlePlugin.APPLICATION_MODULE_NAME}-velocity"

    private final File projectDir = new File('build/resources/functionalTest/project')
    private final File buildFile = new File(projectDir, 'build.gradle')
    private final File settingsFile = new File(projectDir, 'settings.gradle')

    void setup() {
        projectDir.deleteDir()

        projectDir.mkdirs()
        settingsFile.createNewFile()
    }

    def 'test that project imports #modules for dependencies #dependencies'() {
        given:
        buildFile << """plugins {
    id('java')
    id('${ProjectInfo.GROUP}.${ProjectInfo.PROJECT_NAME}-gradle-plugin')
}

repositories {
    mavenCentral()
    maven { url = 'https://repo.papermc.io/repository/maven-public/' }
    maven { url = 'https://hub.spigotmc.org/nexus/content/repositories/snapshots/' }
    mavenLocal()
}

dependencies {
    annotationProcessor '${ProjectInfo.GROUP}:application-processor:0.0.1-SNAPSHOT'

    ${dependencies.collect { "compileOnly '$it'" }.join('\n')}
}
"""

        when:
        def result = GradleRunner.create()
                .withProjectDir(projectDir)
                .withPluginClasspath()
                .withArguments('dependencies', '--configuration', 'runtimeClasspath')
                .build()

        then:
        def output = result.output.split('\n')
        for (def module in modules) {
            assert output.any { it ==~ /.*$module.*/ }
        }

        where:
        dependencies                          || modules
        [SPIGOT]                              || [APPLICATION_BUKKIT]
        [FOLIA]                               || [APPLICATION_BUKKIT]
        [BUNGEECORD]                          || [APPLICATION_BUNGEECORD]
        [VELOCITY]                            || [APPLICATION_VELOCITY]
        [SPIGOT, BUNGEECORD, VELOCITY]        || [APPLICATION_BUKKIT, APPLICATION_BUNGEECORD, APPLICATION_VELOCITY]
        [FOLIA, BUNGEECORD, VELOCITY]         || [APPLICATION_BUKKIT, APPLICATION_BUNGEECORD, APPLICATION_VELOCITY]
        [SPIGOT, FOLIA, BUNGEECORD, VELOCITY] || [APPLICATION_BUKKIT, APPLICATION_BUNGEECORD, APPLICATION_VELOCITY]
    }

    def 'test that project successfully generates bean on task execution'() {
        given:
        final configBeanFile = new File(projectDir, 'src/main/java/it/fulminazzo/blocksmith/ConfigBean.java')
        final configFile = new File(projectDir, 'src/main/resources/config.yml')

        and:
        buildFile << """plugins {
    id('java')
    id('${ProjectInfo.GROUP}.${ProjectInfo.PROJECT_NAME}-gradle-plugin')
}

blocksmith {
    configuration {
        beans {
            create('ConfigBean')
        }
    }
}"""

        and:
        configBeanFile.parentFile.mkdirs()
        configFile.parentFile.mkdirs()
        configFile << 'message: \'Hello, world!\''

        and:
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
