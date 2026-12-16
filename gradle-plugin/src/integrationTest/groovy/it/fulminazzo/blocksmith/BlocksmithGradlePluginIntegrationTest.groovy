package it.fulminazzo.blocksmith

import it.fulminazzo.blocksmith.config.ConfigurationBeanSpec
import org.gradle.api.GradleException
import org.gradle.api.tasks.SourceSet
import org.gradle.api.tasks.SourceSetContainer

class BlocksmithGradlePluginIntegrationTest extends TaskIntegrationTestHelper {
    private static final String PACKAGE_NAME = 'it.fulminazzo.blocksmith'

    // Maven Dependencies
    private static final String SPIGOT_BASE = 'org.spigotmc:spigot-api'
    private static final String SPIGOT = SPIGOT_BASE + ':1.21.4-R0.1-SNAPSHOT'
    private static final String BUNGEECORD = 'net.md-5:bungeecord-api:1.21-R0.4'
    private static final String VELOCITY = 'com.velocitypowered:velocity-api:3.4.0-SNAPSHOT'
    private static final String FOLIA = 'dev.folia:folia-api:1.21.4-R0.1-SNAPSHOT'

    private static final String APPLICATION_BUKKIT = "${BlocksmithGradlePlugin.APPLICATION_MODULE_NAME}-bukkit".toString()
    private static final String APPLICATION_BUNGEECORD = "${BlocksmithGradlePlugin.APPLICATION_MODULE_NAME}-bungeecord".toString()
    private static final String APPLICATION_VELOCITY = "${BlocksmithGradlePlugin.APPLICATION_MODULE_NAME}-velocity".toString()

    private static final List<List<String>> ANNOTATION_PROCESSORS = [
            ['another-group', 'another-processor'],
            ['another-group', BlocksmithGradlePlugin.APPLICATION_PROCESSOR_MODULE_NAME],
            [(BlocksmithGradlePlugin.BLOCKSMITH_GROUP), 'another-processor'],
            [(BlocksmithGradlePlugin.BLOCKSMITH_GROUP), BlocksmithGradlePlugin.APPLICATION_PROCESSOR_MODULE_NAME]
    ]

    void setup() {
        new File(project.projectDir, "src/main/java/${PACKAGE_NAME.replace('.', '/')}").mkdirs()

        project.plugins.apply('java')

        project.repositories.with {
            mavenCentral()
            maven { url = 'https://repo.papermc.io/repository/maven-public/' }
            maven { url = 'https://hub.spigotmc.org/nexus/content/repositories/snapshots/' }
            mavenLocal()
        }
    }

    def 'test that checkAndApplyApplicationPlatformModules applies #expected with #dependencies'() {
        given:
        def sourceSet = project.extensions.getByType(SourceSetContainer).getByName(SourceSet.MAIN_SOURCE_SET_NAME)

        and:
        ANNOTATION_PROCESSORS.forEach {
            project.dependencies.add(sourceSet.annotationProcessorConfigurationName, "${it[0]}:${it[1]}:1.0")
        }

        and:
        dependencies.each { project.dependencies.add(sourceSet.compileOnlyConfigurationName, it) }

        when:
        BlocksmithGradlePlugin.checkAndApplyApplicationPlatformModules(project, sourceSet)
        project.configurations.getByName(sourceSet.compileClasspathConfigurationName).incoming.resolutionResult.root

        then:
        def names = project.configurations.getByName(sourceSet.implementationConfigurationName).allDependencies*.name
        names.containsAll(expected)

        where:
        dependencies                          || expected
        []                                    || []
        [SPIGOT]                              || [APPLICATION_BUKKIT]
        [FOLIA]                               || [APPLICATION_BUKKIT]
        [BUNGEECORD]                          || [APPLICATION_BUNGEECORD]
        [VELOCITY]                            || [APPLICATION_VELOCITY]
        [SPIGOT, BUNGEECORD, VELOCITY]        || [APPLICATION_BUKKIT, APPLICATION_BUNGEECORD, APPLICATION_VELOCITY]
        [SPIGOT, FOLIA, BUNGEECORD, VELOCITY] || [APPLICATION_BUKKIT, APPLICATION_BUNGEECORD, APPLICATION_VELOCITY]
    }

    def 'test that checkAndApplyApplicationPlatformModules does not apply anything without a processor'() {
        given:
        def sourceSet = project.extensions.getByType(SourceSetContainer).getByName(SourceSet.MAIN_SOURCE_SET_NAME)

        and:
        ANNOTATION_PROCESSORS
                .findAll { it[1] != BlocksmithGradlePlugin.APPLICATION_PROCESSOR_MODULE_NAME }
                .forEach {
                    project.dependencies.add(sourceSet.annotationProcessorConfigurationName, "${it[0]}:${it[1]}:1.0")
                }

        and:
        dependencies.each { project.dependencies.add(sourceSet.compileOnlyConfigurationName, it) }

        when:
        BlocksmithGradlePlugin.checkAndApplyApplicationPlatformModules(project, sourceSet)
        project.configurations.getByName(sourceSet.compileClasspathConfigurationName).incoming.resolutionResult.root

        then:
        def names = project.configurations.getByName(sourceSet.implementationConfigurationName).allDependencies*.name
        !names.containsAll([APPLICATION_BUKKIT, APPLICATION_BUNGEECORD, APPLICATION_VELOCITY])

        where:
        dependencies << [
                [],
                [SPIGOT],
                [FOLIA],
                [BUNGEECORD],
                [VELOCITY],
                [SPIGOT, BUNGEECORD, VELOCITY],
                [SPIGOT, FOLIA, BUNGEECORD, VELOCITY]
        ]
    }

    def 'test that extractTargetMinecraftPlatforms with #dependencies returns #expected'() {
        given:
        def configuration = project.configurations.create('test')
        dependencies.each { dependency ->
            project.dependencies.add(configuration.name, dependency)
        }

        when:
        def result = BlocksmithGradlePlugin.extractTargetMinecraftPlatforms(project, configuration)

        then:
        result == expected.toSet()

        where:
        dependencies                          || expected
        ['it.fulminazzo:unknown']             || []
        ['org.slf4j:slf4j-api:2.0.17']        || []
        // Single
        [SPIGOT]                              || [MinecraftPlatform.BUKKIT]
        [BUNGEECORD]                          || [MinecraftPlatform.BUNGEECORD]
        [VELOCITY]                            || [MinecraftPlatform.VELOCITY]
        [FOLIA]                               || [MinecraftPlatform.FOLIA]
        // Multiple
        [SPIGOT, BUNGEECORD]                  || [MinecraftPlatform.BUKKIT, MinecraftPlatform.BUNGEECORD]
        [BUNGEECORD, VELOCITY]                || [MinecraftPlatform.BUNGEECORD, MinecraftPlatform.VELOCITY]
        [VELOCITY, FOLIA]                     || [MinecraftPlatform.VELOCITY, MinecraftPlatform.FOLIA]
        [SPIGOT, BUNGEECORD, VELOCITY]        || [MinecraftPlatform.BUKKIT, MinecraftPlatform.BUNGEECORD, MinecraftPlatform.VELOCITY]
        [SPIGOT, FOLIA, BUNGEECORD, VELOCITY] || [MinecraftPlatform.BUKKIT, MinecraftPlatform.FOLIA, MinecraftPlatform.BUNGEECORD, MinecraftPlatform.VELOCITY]
    }

    def 'test that extractTargetMinecraftPlatforms resolves versions from constraints'() {
        given:
        def configuration = project.configurations.create('test')
        project.dependencies.constraints.add(configuration.name, SPIGOT)
        project.dependencies.add(configuration.name, SPIGOT_BASE)

        expect:
        BlocksmithGradlePlugin.extractTargetMinecraftPlatforms(project, configuration) == [MinecraftPlatform.BUKKIT].toSet()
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
        sourceSets.getByName(SourceSet.MAIN_SOURCE_SET_NAME).java.srcDirs = [buildSourceDirectory, new File(project.projectDir, 'src/main/java')]
        def spec = project.objects.newInstance(ConfigurationBeanSpec, 'BuildDirectoryConfigBean')

        when:
        def task = BlocksmithGradlePlugin.registerGenerateConfigurationBeanTask(project, spec).get()

        then:
        task.javaSourceDirectory.get().asFile == new File(project.projectDir, 'src/main/java')
    }

    def 'test that registerGenerateConfigurationBeanTask throws when source set has no Java source directory'() {
        given:
        project.extensions.getByType(SourceSetContainer).getByName(SourceSet.MAIN_SOURCE_SET_NAME).java.srcDirs = []
        def spec = project.objects.newInstance(ConfigurationBeanSpec, 'NoJavaSourceConfigBean')

        when:
        def task = BlocksmithGradlePlugin.registerGenerateConfigurationBeanTask(project, spec).get()
        task.javaSourceDirectory.get()

        then:
        def exception = thrown(Exception)
        exception.cause instanceof GradleException
        exception.cause.message == 'No Java source directory in source set \'main\''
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
        exception.cause.message == 'No configuration file \'config.yml\' found in source set \'main\''
    }

    def 'test that registerGenerateConfigurationBeanTask throws when multiple configuration files are found'() {
        given:
        def additionalResourcesDirectory = new File(project.projectDir, 'src/extra/resources')
        project.extensions.getByType(SourceSetContainer).getByName(SourceSet.MAIN_SOURCE_SET_NAME).resources.srcDir(additionalResourcesDirectory)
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
        exception.cause.message == 'Multiple configuration files \'config.yml\' found in source set \'main\''
    }

    def 'test that registerGenerateConfigurationBeanTask throws when no package can be inferred'() {
        given:
        def sourceDirectory = new File(project.projectDir, 'src/empty/java')
        sourceDirectory.mkdirs()
        project.extensions.getByType(SourceSetContainer).getByName(SourceSet.MAIN_SOURCE_SET_NAME).java.srcDirs = [sourceDirectory]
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
