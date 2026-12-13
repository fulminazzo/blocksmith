package it.fulminazzo.blocksmith.config

import it.fulminazzo.blocksmith.removeSuffix
import org.gradle.api.DefaultTask
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.InputFile
import org.gradle.api.tasks.OutputFile
import org.gradle.api.tasks.TaskAction
import java.io.File

/**
 * Generates a configuration bean with [BeanConfigurationBuilder].
 *
 * @constructor Creates a new GenerateConfigurationBean
 */
abstract class GenerateConfigurationBean : DefaultTask() {

    @get:Input
    abstract val packageName: Property<String>

    @get:InputFile
    abstract val configurationFile: RegularFileProperty

    @get:OutputFile
    abstract val generatedClass: RegularFileProperty

    @TaskAction
    fun generate() {
        val classFile = generatedClass.get().asFile
        val className = classFile.name.substringBeforeLast(".")
        val packageName = packageName.get()
        val sourceDirectory = classFile.parentFile.removeSuffix(packageName.replace('.', File.separatorChar))

        ConfigurationBeanBuilder.generate(
            logger,
            configurationFile.get().asFile,
            sourceDirectory,
            packageName,
            className
        )
    }

}