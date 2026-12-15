package it.fulminazzo.blocksmith.config

import org.gradle.api.DefaultTask
import org.gradle.api.GradleException
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.*

/**
 * Generates a configuration bean with [ConfigurationBeanBuilder].
 *
 * @constructor Creates a new GenerateConfigurationBean
 */
abstract class GenerateConfigurationBean : DefaultTask() {

    @get:Input
    abstract val className: Property<String>

    @get:Input
    abstract val packageName: Property<String>

    @get:InputDirectory
    abstract val javaSourceDirectory: DirectoryProperty

    @get:InputFile
    abstract val configurationFile: RegularFileProperty

    @get:OutputFile
    abstract val generatedClass: RegularFileProperty

    @TaskAction
    fun generate() {
        ConfigurationBeanBuilder.generate(
            logger,
            configurationFile.get().asFile,
            javaSourceDirectory.get().asFile,
            packageName.get().takeIf { it.isNotEmpty() }
                ?: throw GradleException(
                    "Could not find a proper package where to store the generated class. " +
                            "Either specify it manually or create more classes before running this task."
                ),
            className.get()
        )
    }

}