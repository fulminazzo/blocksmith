package it.fulminazzo.blocksmith.config

import org.gradle.api.Action
import org.gradle.api.NamedDomainObjectContainer
import org.gradle.api.model.ObjectFactory
import javax.inject.Inject

/**
 * Holds settings for the configuration section of Blocksmith.
 *
 * @constructor Creates a new ConfigurationSpec
 */
abstract class ConfigurationSpec @Inject constructor(objectFactory: ObjectFactory) {
    val configurationBeans: NamedDomainObjectContainer<ConfigurationBeanSpec> =
        objectFactory.domainObjectContainer(ConfigurationBeanSpec::class.java)

    /**
     * Applies the action to the internal beans.
     *
     * @param action
     */
    fun beans(action: Action<NamedDomainObjectContainer<ConfigurationBeanSpec>>) =
        action.execute(configurationBeans)

}