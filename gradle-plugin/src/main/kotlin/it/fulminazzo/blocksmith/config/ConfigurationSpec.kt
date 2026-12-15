package it.fulminazzo.blocksmith.config

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings
import org.gradle.api.Action
import org.gradle.api.DomainObjectSet
import org.gradle.api.model.ObjectFactory
import javax.inject.Inject

/**
 * Holds settings for the configuration section of Blocksmith.
 *
 * @constructor Creates a new ConfigurationSpec
 */
@SuppressFBWarnings("EI_EXPOSE_REP2")
abstract class ConfigurationSpec @Inject constructor(private val objectFactory: ObjectFactory) {

    val configurationBeans: DomainObjectSet<ConfigurationBeanSpec> =
        objectFactory.domainObjectSet(ConfigurationBeanSpec::class.java)

    /**
     * Adds a new configuration bean request.
     *
     * @param className the class name to generate
     */
    fun bean(className: String) = bean(className) {}

    /**
     * Adds a new configuration bean request.
     *
     * @param className the class name to generate
     * @param action the action to execute on the newly generated spec
     */
    fun bean(className: String, action: Action<ConfigurationBeanSpec>) {
        val beanSpec = objectFactory.newInstance(ConfigurationBeanSpec::class.java)
        beanSpec.className.set(className)
        action.execute(beanSpec)
        configurationBeans.add(beanSpec)
    }

    /**
     * Adds a new configuration bean request.
     *
     * @param className the class name to generate
     * @param configurationFile the configuration file to generate from
     */
    fun bean(className: String, configurationFile: String) = bean(className, configurationFile) {}

    /**
     * Adds a new configuration bean request.
     *
     * @param className the class name to generate
     * @param configurationFile the configuration file to generate from
     * @param action the action to execute on the newly generated spec
     */
    fun bean(className: String, configurationFile: String, action: Action<ConfigurationBeanSpec>) {
        val beanSpec = objectFactory.newInstance(ConfigurationBeanSpec::class.java)
        beanSpec.className.set(className)
        beanSpec.configurationFile.set(configurationFile)
        action.execute(beanSpec)
        configurationBeans.add(beanSpec)
    }

}