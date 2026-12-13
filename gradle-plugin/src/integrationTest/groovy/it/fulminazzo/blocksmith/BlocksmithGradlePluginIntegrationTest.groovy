package it.fulminazzo.blocksmith

import it.fulminazzo.blocksmith.config.ConfigurationBeanSpec
import org.gradle.api.Project
import org.gradle.testfixtures.ProjectBuilder
import spock.lang.Specification

class BlocksmithGradlePluginIntegrationTest extends Specification {
    private static final String PACKAGE_NAME = 'it.fulminazzo.blocksmith'

    private final Project project = ProjectBuilder.builder().build()

    void setup() {
        new File(project.projectDir, "src/main/java/${PACKAGE_NAME.replace('.', '/')}").mkdirs()
    }

    def 'test that registerGenerateConfigurationBeanTask correctly registers task with default settings'() {
        given:
        final className = 'DefaultConfigBean'
        final sourceDirectory = 'src/main'
        final configurationFile = 'config.yml'

        and:
        def spec = project.objects.newInstance(ConfigurationBeanSpec)
        spec.className.set(className)

        when:
        def task = BlocksmithGradlePlugin.registerGenerateConfigurationBeanTask(project, spec).get()

        then:
        task.name == "generate${className}ConfigurationBean"
        task.group == ProjectInfo.PROJECT_NAME
        task.description ==~ /.*${className}.*/

        and:
        task.configurationFile.get().asFile == new File(
                project.projectDir,
                "$sourceDirectory/"
                        + "${BlocksmithGradlePlugin.RESOURCE_DIRECTORY}/"
                        + configurationFile
        )
        task.packageName.get() == PACKAGE_NAME
        task.generatedClass.get().asFile == new File(
                project.projectDir,
                "$sourceDirectory/"
                        + "${BlocksmithGradlePlugin.JAVA_DIRECTORY}/"
                        + "${PACKAGE_NAME.replace('.' as Character, File.separatorChar)}/"
                        + "${className}.java"
        )
    }

    def 'test that registerGenerateConfigurationBeanTask correctly registers task with custom settings'() {
        given:
        final className = 'CustomConfigBean'
        final sourceDirectory = 'src/test'
        final configurationFile = 'testing/config.yml'

        and:
        def spec = project.objects.newInstance(ConfigurationBeanSpec)
        spec.className.set(className)
        spec.packageName.set(PACKAGE_NAME)
        spec.configurationFile.set(configurationFile)
        spec.sourceDirectory.set(sourceDirectory)

        when:
        def task = BlocksmithGradlePlugin.registerGenerateConfigurationBeanTask(project, spec).get()

        then:
        task.name == "generate${className}ConfigurationBean"
        task.group == ProjectInfo.PROJECT_NAME
        task.description ==~ /.*${className}.*/

        and:
        task.configurationFile.get().asFile == new File(
                project.projectDir,
                "$sourceDirectory/"
                        + "${BlocksmithGradlePlugin.RESOURCE_DIRECTORY}/"
                        + configurationFile
        )
        task.packageName.get() == PACKAGE_NAME
        task.generatedClass.get().asFile == new File(
                project.projectDir,
                "$sourceDirectory/"
                        + "${BlocksmithGradlePlugin.JAVA_DIRECTORY}/"
                        + "${PACKAGE_NAME.replace('.' as Character, File.separatorChar)}/"
                        + "${className}.java"
        )
    }

}
