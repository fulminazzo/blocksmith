package it.fulminazzo.blocksmith.config

import it.fulminazzo.blocksmith.TaskIntegrationTestHelper

class GenerateConfigurationBeanIntegrationTest extends TaskIntegrationTestHelper {

    def 'test that generate correctly generates class'() {
        given:
        final baseFolder = new File('build/resources/integrationTest/config')
        final packageName = 'it.fulminazzo.blocksmith.config'

        and:
        final expectedLines = new File(baseFolder, 'ExpectedGeneratedClass.java').readLines()

        and:
        def generatedClass = new File(
                'src/main/java',
                packageName.replace('.', '/') + '/GeneratedConfigurationBean.java'
        )
        def generatedClassFile = getFile(generatedClass)

        and:
        def configFile = moveFile(
                new File(baseFolder, 'config.yml'),
                'src/main/resources/config/config.yml'
        )

        and:
        def task = createTask(GenerateConfigurationBean) {
            it.className = 'GeneratedConfigurationBean'
            it.packageName = 'it.fulminazzo.blocksmith.config'
            it.javaSourceDirectory = project.file('src/main/java')
            it.configurationFile = configFile
            it.generatedClass = generatedClass
        }

        when:
        task.generate()

        then:
        generatedClassFile.exists()

        and:
        generatedClassFile.readLines() == expectedLines
    }

}
