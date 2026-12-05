package it.fulminazzo.blocksmith.application


import it.fulminazzo.blocksmith.application.plugin.JavaClass
import it.fulminazzo.blocksmith.plugingenerator.FulminazzoApplication
import spock.lang.Specification

class MainClassGeneratorIntegrationTest extends Specification {

    def 'test that generator correctly creates main class file'() {
        given:
        def mainClass = JavaClass.fromString(FulminazzoApplication.name)
        def expectedClassName = mainClass.impl().toString()

        and:
        def generatedSources = new File('build/resources/integrationTest/generated/main-class-generator')
        if (generatedSources.exists()) generatedSources.deleteDir()
        generatedSources.mkdirs()

        and:
        def classFile = new File(generatedSources, "${expectedClassName.replace('.', File.separator)}.java")

        expect:
        IntegrationTestUtils.callCompileTask(
                generatedSources,
                mainClass
        ) { e, p ->
            if (classFile.exists()) return false
            new MainClassGenerator(mainClass, e, p.filer).generateMainClass(e)
            return true
        }

        and:
        classFile.exists()
    }

}
