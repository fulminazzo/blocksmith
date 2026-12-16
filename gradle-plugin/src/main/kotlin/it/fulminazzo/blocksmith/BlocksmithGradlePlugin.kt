package it.fulminazzo.blocksmith

import it.fulminazzo.blocksmith.config.ConfigurationBeanSpec
import it.fulminazzo.blocksmith.config.GenerateConfigurationBean
import org.gradle.api.GradleException
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.artifacts.Configuration
import org.gradle.api.artifacts.Dependency
import org.gradle.api.artifacts.ModuleDependency
import org.gradle.api.attributes.Attribute
import org.gradle.api.attributes.AttributeContainer
import org.gradle.api.attributes.Category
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
        // Groovy and Scala already call on compileJava.
        // compileKotlin is called before.
        private val COMPILE_LANGUAGES = listOf("java", "kotlin")

        /**
         * Extracts all the [MinecraftPlatform]s requested by the given configuration.
         *
         * @param project the project
         * @param classPath the configuration
         * @return the requested platforms
         */
        @JvmStatic
        fun extractTargetMinecraftPlatforms(project: Project, classPath: Configuration): Set<MinecraftPlatform> {
            val (boms, libraries) = classPath.allDependencies.partition { it.isPlatform() }
            val constraints = classPath.allDependencyConstraints
            val attributes = classPath.attributes

            return libraries.flatMap { dependency ->
                val probe = project.configurations.detachedConfiguration(dependency, *boms.toTypedArray())
                probe.dependencyConstraints.addAll(constraints)
                attributes.keySet().forEach { copyAttribute(attributes, probe.attributes, it) }

                probe.incoming.resolutionResult.allComponents
                    .mapNotNull { it.moduleVersion }
                    .mapNotNull { MinecraftPlatform.fromCoordinates(it.group, it.name) }
            }.toSet()
        }

        private fun <T : Any> copyAttribute(from: AttributeContainer, to: AttributeContainer, attribute: Attribute<T>) =
            from.getAttribute(attribute)?.let { to.attribute(attribute, it) }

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
            val sourceSets = project.extensions.getByType(SourceSetContainer::class.java)
            val sourceSet = spec.sourceSetName.flatMap { sourceSets.named(it) }

            val javaDirectory = sourceSet.map { ss ->
                val buildDir = project.layout.buildDirectory.get().asFile
                ss.java.srcDirs.firstOrNull { !it.startsWith(buildDir) }
                    ?: throw GradleException("No Java source directory in source set '${ss.name}'")
            }

            val configurationFile = spec.configurationFile.zip(sourceSet) { configName, ss ->
                val files = ss.resources.matching { it.include(configName) }.files
                when (files.size) {
                    0 -> throw GradleException("No configuration file '$configName' found in source set '${ss.name}'")
                    1 -> files.first()
                    else -> throw GradleException("Multiple configuration files '$configName' found in source set '${ss.name}'")
                }
            }

            val packageName = spec.packageName.orElse(javaDirectory.map {
                it.findMainPackagePath().toString()
                    .replace(File.separatorChar, '.')
                    .ifBlank {
                        throw GradleException(
                            "Could not find a proper package where to store the generated class. " +
                                    "Either specify it manually or create more classes before running this task."
                        )
                    }
            })

            val task = project.tasks.register(
                "generate${className.replaceFirstChar { it.uppercase(Locale.ROOT) }}ConfigurationBean",
                GenerateConfigurationBean::class.java
            ) { task ->
                task.group = ProjectInfo.PROJECT_NAME
                task.description = "Generates the '$className' configuration bean class."

                task.className.set(className)
                task.packageName.set(packageName)
                task.javaSourceDirectory.set(project.layout.dir(javaDirectory))
                task.configurationFile.set(project.layout.file(configurationFile))

                task.generatedClass.set(
                    project.layout.file(
                        javaDirectory.zip(packageName) { dir, pkg ->
                            dir.resolve(pkg.replace('.', '/'))
                                .resolve("${className}.java")
                        }
                    ))
            }

            val compileNames = sourceSet.map { ss -> COMPILE_LANGUAGES.map(ss::getCompileTaskName).toSet() }
            project.tasks.configureEach { t ->
                if (t.name in compileNames.get()) t.dependsOn(task)
            }

            return task
        }

    }

}

/**
 * Checks whether the dependency is a platform.
 *
 * @return `true` if the dependency is a platform, `false` otherwise
 */
fun Dependency.isPlatform(): Boolean {
    val category = (this as? ModuleDependency)?.attributes?.getAttribute(Category.CATEGORY_ATTRIBUTE)?.name
    return category == Category.REGULAR_PLATFORM || category == Category.ENFORCED_PLATFORM
}
