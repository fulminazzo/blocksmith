package it.fulminazzo.blocksmith.config

import org.gradle.api.Named
import org.gradle.api.provider.Property
import javax.inject.Inject

/**
 * Holds settings for a configuration bean generation request.
 *
 * @constructor Creates a new ConfigurationBeanSpec
 * @property className the name of the class to generate
 */
abstract class ConfigurationBeanSpec @Inject constructor(private val className: String) : Named {

    /**
     * The package where the class will be generated
     * (defaults to the first package containing a Java class
     * or more than one package or none).
     */
    abstract val packageName: Property<String>

    /**
     * The configuration file to generate from,
     * inside the "resources" directory
     * (defaults to "config.yml").
     */
    abstract val configurationFile: Property<String>

    /**
     * The source directory where the configuration file
     * is located and the class will be generated
     * (defaults to "src/main").
     */
    abstract val sourceDirectory: Property<String>

    init {
        configurationFile.convention(DEFAULT_CONFIGURATION_FILE)
        sourceDirectory.convention(DEFAULT_SOURCE_DIRECTORY)
    }

    override fun getName(): String = className

    companion object {
        private const val DEFAULT_CONFIGURATION_FILE = "config.yml"
        private const val DEFAULT_SOURCE_DIRECTORY = "src/main"

    }

}