package it.fulminazzo.blocksmith

import it.fulminazzo.blocksmith.config.ConfigurationBeanSpec
import it.fulminazzo.blocksmith.config.GenerateConfigurationBean
import org.gradle.api.GradleException
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.tasks.SourceSetContainer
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
        project.pluginManager.withPlugin("java") {
            extension.configurationSpec.configurationBeans.all { registerGenerateConfigurationBeanTask(project, it) }
        }
    }

    companion object {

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
            val className = spec.name
            val sourceSet = project.extensions.getByType(SourceSetContainer::class.java)
                .getByName(spec.sourceSetName.get())
            return project.tasks.register(
                "generate${className.replaceFirstChar { it.uppercase(Locale.ROOT) }}ConfigurationBean",
                GenerateConfigurationBean::class.java
            ) { task ->
                task.group = ProjectInfo.PROJECT_NAME
                task.description = "Generates the '$className' configuration bean class."

                task.className.set(className)

                val javaDirectory = sourceSet.java.srcDirs.first()
                task.javaSourceDirectory.set(javaDirectory)

                val packageName = spec.packageName.orElse(
                    javaDirectory.findMainPackagePath().toString().replace(File.separatorChar, '.')
                ).get()
                task.packageName.set(packageName)

                val configurationFile = spec.configurationFile.get()
                task.configurationFile.set(
                    sourceSet.resources
                        .matching { it.include(configurationFile) }
                        .takeIf { !it.isEmpty }
                        ?.singleFile
                        ?: throw GradleException("Could not find configuration file '$configurationFile' in resources")
                )

                task.generatedClass.set(
                    javaDirectory
                        .resolve(packageName.replace('.', File.separatorChar))
                        .resolve("${className}.java")
                )
            }
        }

    }

}
