package it.fulminazzo.blocksmith

import it.fulminazzo.blocksmith.config.ConfigurationBeanSpec
import org.gradle.api.GradleException
import org.gradle.api.tasks.SourceSetContainer

class BlocksmithGradlePluginIntegrationTest extends TaskIntegrationTestHelper {
    private static final String PACKAGE_NAME = 'it.fulminazzo.blocksmith'

    void setup() {
        new File(project.projectDir, "src/main/java/${PACKAGE_NAME.replace('.', '/')}").mkdirs()

        project.plugins.apply('java')
    }

    def 'test that registerGenerateConfigurationBeanTask correctly registers task with default settings'() {
        given:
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
        task.name == "generate${className.capitalize()}ConfigurationBean"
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

        when:
        def compileTask = project.tasks.findByName('compileJava')

        and:
        def dependencies = compileTask.taskDependencies.getDependencies(compileTask)
                .collect { it.name }

        then:
        dependencies.contains(task.name)

        where:
        className << ['DefaultConfigBean', 'defaultConfigBean']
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

        when:
        def compileTask = project.tasks.findByName('compileTestJava')

        and:
        def dependencies = compileTask.taskDependencies.getDependencies(compileTask)
                .collect { it.name }

        then:
        dependencies.contains(task.name)
    }

    def 'test that registerGenerateConfigurationBeanTask ignores Java source directories in the build directory'() {
        given:
        def sourceSets = project.extensions.getByType(SourceSetContainer)
        def buildSourceDirectory = project.layout.buildDirectory.dir('src').get().asFile
        sourceSets.getByName('main').java.srcDirs = [buildSourceDirectory, new File(project.projectDir, 'src/main/java')]
        def spec = project.objects.newInstance(ConfigurationBeanSpec, 'BuildDirectoryConfigBean')

        when:
        def task = BlocksmithGradlePlugin.registerGenerateConfigurationBeanTask(project, spec).get()

        then:
        task.javaSourceDirectory.get().asFile == new File(project.projectDir, 'src/main/java')
    }

    def 'test that registerGenerateConfigurationBeanTask throws when source set has no Java source directory'() {
        given:
        project.extensions.getByType(SourceSetContainer).getByName('main').java.srcDirs = []
        def spec = project.objects.newInstance(ConfigurationBeanSpec, 'NoJavaSourceConfigBean')

        when:
        def task = BlocksmithGradlePlugin.registerGenerateConfigurationBeanTask(project, spec).get()
        task.javaSourceDirectory.get()

        then:
        def exception = thrown(Exception)
        exception.cause instanceof GradleException
        exception.cause.message == "No Java source directory in source set 'main'"
    }

    def 'test that registerGenerateConfigurationBeanTask throws when configuration file is missing'() {
        given:
        def spec = project.objects.newInstance(ConfigurationBeanSpec, 'MissingConfigBean')

        when:
        def task = BlocksmithGradlePlugin.registerGenerateConfigurationBeanTask(project, spec).get()
        task.configurationFile.get()

        then:
        def exception = thrown(Exception)
        exception.cause instanceof GradleException
        exception.cause.message == "No configuration file 'config.yml' found in source set 'main'"
    }

    def 'test that registerGenerateConfigurationBeanTask throws when multiple configuration files are found'() {
        given:
        def additionalResourcesDirectory = new File(project.projectDir, 'src/extra/resources')
        project.extensions.getByType(SourceSetContainer).getByName('main').resources.srcDir(additionalResourcesDirectory)
        ['src/main/resources/config.yml', 'src/extra/resources/config.yml'].each { path ->
            def file = new File(project.projectDir, path)
            file.parentFile.mkdirs()
            file.createNewFile()
        }
        def spec = project.objects.newInstance(ConfigurationBeanSpec, 'MultipleConfigBean')

        when:
        def task = BlocksmithGradlePlugin.registerGenerateConfigurationBeanTask(project, spec).get()
        task.configurationFile.get()

        then:
        def exception = thrown(Exception)
        exception.cause instanceof GradleException
        exception.cause.message == "Multiple configuration files 'config.yml' found in source set 'main'"
    }

    def 'test that registerGenerateConfigurationBeanTask throws when no package can be inferred'() {
        given:
        def sourceDirectory = new File(project.projectDir, 'src/empty/java')
        sourceDirectory.mkdirs()
        project.extensions.getByType(SourceSetContainer).getByName('main').java.srcDirs = [sourceDirectory]
        def spec = project.objects.newInstance(ConfigurationBeanSpec, 'NoPackageConfigBean')

        when:
        def task = BlocksmithGradlePlugin.registerGenerateConfigurationBeanTask(project, spec).get()
        task.packageName.get()

        then:
        def exception = thrown(Exception)
        exception.cause instanceof GradleException
        exception.cause.message == 'Could not find a proper package where to store the generated class. ' +
                'Either specify it manually or create more classes before running this task.'
    }

}
