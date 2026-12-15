package it.fulminazzo.blocksmith

import it.fulminazzo.blocksmith.config.ConfigurationBeanSpec
import it.fulminazzo.blocksmith.config.GenerateConfigurationBean
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.tasks.TaskProvider
import java.io.File
import java.util.*

/**
 * The Blocksmith official Gradle plugin.
 *
 * @constructor Creates a new BlocksmithGradlePlugin
 */
class BlocksmithGradlePlugin : Plugin<Project> {

    override fun apply(project: Project) {
        val extension = project.extensions.create("blocksmith", BlocksmithExtension::class.java)
        extension.configurationSpec.configurationBeans.all { registerGenerateConfigurationBeanTask(project, it) }
    }

    companion object {
        private const val JAVA_DIRECTORY = "java"
        private const val RESOURCE_DIRECTORY = "resources"

        /**
         * Registers a [GenerateConfigurationBean] task with data from the given [ConfigurationBeanSpec].
         *
         * @param project the project
         * @param spec the spec
         */
        @JvmStatic
        fun registerGenerateConfigurationBeanTask(
            project: Project,
            spec: ConfigurationBeanSpec
        ): TaskProvider<GenerateConfigurationBean> {
            val className = spec.className.get()
            return project.tasks.register(
                "generate${className.replaceFirstChar { it.uppercase(Locale.ROOT) }}ConfigurationBean",
                GenerateConfigurationBean::class.java
            ) { task ->
                task.group = ProjectInfo.PROJECT_NAME
                task.description = "Generates the '$className' configuration bean class."

                val sourceDirectory = project.layout.projectDirectory.dir(spec.sourceDirectory)
                val javaDirectory = sourceDirectory.map { it.dir(JAVA_DIRECTORY) }

                task.configurationFile.set(
                    sourceDirectory.flatMap { it.dir(RESOURCE_DIRECTORY).file(spec.configurationFile) }
                )
                task.className.set(className)
                val packageName = spec.packageName.orElse(
                    sourceDirectory.map {
                        it.dir(JAVA_DIRECTORY).asFile
                            .findMainPackagePath()
                            .toString().replace(File.separatorChar, '.')
                    }
                )
                task.packageName.set(packageName)
                task.javaSourceDirectory.set(javaDirectory)
                task.generatedClass.set(
                    javaDirectory.flatMap { javaDir ->
                        javaDir
                            .dir(packageName.map { it.replace('.', File.separatorChar) })
                            .map { it.file("${className}.java") }
                    }
                )
            }
        }

    }

}
