package it.fulminazzo.blocksmith

import it.fulminazzo.blocksmith.config.ConfigurationSpec
import org.gradle.api.Action
import org.gradle.api.tasks.Nested
import javax.inject.Inject

/**
 * The extension used for configuring the Blocksmith plugin.
 *
 * @constructor Creates a new BlocksmithExtension
 */
abstract class BlocksmithExtension {

    @get:Nested
    abstract val configurationSpec: ConfigurationSpec

    /**
     * Configures the configuration related plugin settings.
     *
     * @param action the configuration action
     */
    fun configuration(action: Action<ConfigurationSpec>) = action.execute(configurationSpec)

}