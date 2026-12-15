package it.fulminazzo.blocksmith

import it.fulminazzo.blocksmith.config.ConfigurationBeanSpec

class BlocksmithGradlePluginIntegrationTest extends TaskIntegrationTestHelper {
    private static final String PACKAGE_NAME = 'it.fulminazzo.blocksmith'

    void setup() {
        new File(project.projectDir, "src/main/java/${PACKAGE_NAME.replace('.', '/')}").mkdirs()

        project.plugins.apply('java')
    }

    def 'test that registerGenerateConfigurationBeanTask correctly registers task with default settings'() {
        given:
        final className = 'DefaultConfigBean'
        final sourceDirectory = 'src/main'
        final configurationFile = 'config.yml'

        and:
        def file = new File(project.projectDir, "$sourceDirectory/resources/$configurationFile")
        file.parentFile.mkdirs()
        file.createNewFile()

        and:
        def spec = project.objects.newInstance(ConfigurationBeanSpec, className)

        when:
        def task = BlocksmithGradlePlugin.registerGenerateConfigurationBeanTask(project, spec).get()

        then:
        task.name == "generate${className}ConfigurationBean"
        task.group == ProjectInfo.PROJECT_NAME
        task.description ==~ /.*${className}.*/

        and:
        task.configurationFile.get().asFile == new File(
                project.projectDir,
                "$sourceDirectory/resources/$configurationFile"
        )
        task.packageName.get() == PACKAGE_NAME
        task.generatedClass.get().asFile == new File(
                project.projectDir,
                "$sourceDirectory/java/${PACKAGE_NAME.replace('.' as Character, File.separatorChar)}/${className}.java"
        )
    }

    def 'test that registerGenerateConfigurationBeanTask correctly registers task with custom settings'() {
        given:
        final className = 'CustomConfigBean'
        final sourceName = 'test'
        final sourceDirectory = "src/$sourceName"
        final configurationFile = 'testing/config.yml'

        and:
        def file = new File(project.projectDir, "$sourceDirectory/resources/$configurationFile")
        file.parentFile.mkdirs()
        file.createNewFile()

        and:
        def spec = project.objects.newInstance(ConfigurationBeanSpec, className)
        spec.packageName.set(PACKAGE_NAME)
        spec.configurationFile.set(configurationFile)
        spec.sourceSetName.set(sourceName)

        when:
        def task = BlocksmithGradlePlugin.registerGenerateConfigurationBeanTask(project, spec).get()

        then:
        task.name == "generate${className}ConfigurationBean"
        task.group == ProjectInfo.PROJECT_NAME
        task.description ==~ /.*${className}.*/

        and:
        task.configurationFile.get().asFile == new File(
                project.projectDir,
                "$sourceDirectory/resources/$configurationFile"
        )
        task.packageName.get() == PACKAGE_NAME
        task.generatedClass.get().asFile == new File(
                project.projectDir,
                "$sourceDirectory/java/${PACKAGE_NAME.replace('.' as Character, File.separatorChar)}/${className}.java"
        )
    }

}
