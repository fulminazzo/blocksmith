package it.fulminazzo.blocksmith.application

import it.fulminazzo.test.TestApplication
import spock.lang.Specification

import javax.tools.StandardLocation
import javax.tools.ToolProvider

class BlocksmithApplicationProcessorFunctionalTest extends Specification {

    def 'test that processor correctly generates classes'() {
        given:
        def applicationClass = TestApplication

        and:
        def generatedSources = new File('build/resources/functionalTest/generated')
        if (generatedSources.isDirectory()) generatedSources.deleteDir()
        generatedSources.mkdirs()
        def packageSources = new File(generatedSources, applicationClass.packageName.replace('.', File.separator))

        and:
        def compiler = ToolProvider.systemJavaCompiler
        def fileManager = compiler.getStandardFileManager(null, null, null)

        and:
        fileManager.setLocation(StandardLocation.SOURCE_OUTPUT, [generatedSources])
        fileManager.setLocation(StandardLocation.CLASS_OUTPUT, [generatedSources])

        and:
        def task = compiler.getTask(
                null,
                fileManager,
                null,
                [
                        '-proc:only',
                        "-A${BlocksmithApplicationProcessor.PROJECT_GROUP}=it.fulminazzo",
                        "-A${BlocksmithApplicationProcessor.PROJECT_NAME}=TestApplication",
                        "-A${BlocksmithApplicationProcessor.PROJECT_VERSION}=1.0",
                        "-A${BlocksmithApplicationProcessor.PLATFORMS_PATH}=folia,bungeecord,velocity"
                ]*.toString(),
                null,
                fileManager.getJavaFileObjectsFromFiles([
                        new File(
                                new File('src/functionalTest/java'),
                                applicationClass.name.replace('.', File.separator) + '.java'
                        ).absoluteFile
                ])
        )
        task.processors = [new BlocksmithApplicationProcessor()]

        when:
        def result = task.call()

        then:
        result

        and: 'Main sources exist'
        def mainClass = new File(packageSources, applicationClass.simpleName + 'Impl.java')
        mainClass.exists()

        and: 'Bukkit sources exist'
        def bukkitClass = new File(packageSources, "Bukkit${applicationClass.simpleName}.java")
        bukkitClass.exists()
        new File(generatedSources, 'plugin.yml').exists()

        and: 'BungeeCord sources exist'
        def bungeeClass = new File(packageSources, "Bungee${applicationClass.simpleName}.java")
        bungeeClass.exists()
        new File(generatedSources, 'bungee.yml').exists()

        and: 'Velocity sources exist'
        def velocityClass = new File(packageSources, "Velocity${applicationClass.simpleName}.java")
        velocityClass.exists()
        new File(generatedSources, 'velocity-plugin.json').exists()

        cleanup:
        fileManager?.close()
    }

}
