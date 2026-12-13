package it.fulminazzo.blocksmith.config

import org.gradle.api.logging.Logger
import org.gradle.api.logging.Logging
import spock.lang.Specification

class ConfigurationBeanBuilderFunctionalTest extends Specification {
    private static final Logger LOGGER = Logging.getLogger(ConfigurationBeanBuilder)

    def 'test generate of existing class with user-provided configuration bean'() {
        given:
        def configurationFile = new File('build/resources/functionalTest/config-external-classes.yml')
        def sourceDirectory = new File('build/resources/functionalTest')
        def packageName = 'it.fulminazzo.blocksmith'
        def className = 'BlocksmithEnhancedConfigExternalConfigClasses'
        def expected = new File('src/functionalTest/resources/it/fulminazzo/blocksmith/BlocksmithEnhancedConfigExternalConfigClassesExpected.java')

        when:
        def file = ConfigurationBeanBuilder.generate(LOGGER, configurationFile, sourceDirectory, packageName, className)

        then:
        file.exists()
        println file

        and:
        file.readLines() == expected.readLines()
    }

    def 'test generate of existing class with version'() {
        given:
        def configurationFile = new File('build/resources/functionalTest/config-version.yml')
        def sourceDirectory = new File('build/resources/functionalTest')
        def packageName = 'it.fulminazzo.blocksmith'
        def className = 'BlocksmithEnhancedConfigVersion'
        def expected = new File('src/functionalTest/resources/it/fulminazzo/blocksmith/BlocksmithEnhancedConfigVersion.java')

        when:
        def file = ConfigurationBeanBuilder.generate(LOGGER, configurationFile, sourceDirectory, packageName, className)

        then:
        file.exists()

        and:
        file.readLines() == expected.readLines()
    }

    def 'test generate of not-existing class with version'() {
        given:
        def configurationFile = new File('build/resources/functionalTest/config-version.yml')
        def sourceDirectory = new File('build/resources/src')
        def packageName = 'it.fulminazzo.blocksmith'
        def className = 'BlocksmithConfigVersion'
        def expected = new File('build/resources/functionalTest/BlocksmithConfigVersion.java')

        and:
        if (sourceDirectory.exists()) sourceDirectory.deleteDir()

        when:
        def file = ConfigurationBeanBuilder.generate(LOGGER, configurationFile, sourceDirectory, packageName, className)

        then:
        file.exists()

        and:
        file.readLines() == expected.readLines()
    }

    def 'test generate of existing class'() {
        given:
        def configurationFile = new File('build/resources/functionalTest/config.yml')
        def sourceDirectory = new File('build/resources/functionalTest')
        def packageName = 'it.fulminazzo.blocksmith'
        def className = 'BlocksmithEnhancedConfig'
        def expected = new File('src/functionalTest/resources/it/fulminazzo/blocksmith/BlocksmithEnhancedConfig.java')

        when:
        def file = ConfigurationBeanBuilder.generate(LOGGER, configurationFile, sourceDirectory, packageName, className)

        then:
        file.exists()

        and:
        file.readLines() == expected.readLines()
    }

    def 'test generate of not-existing class'() {
        given:
        def configurationFile = new File('build/resources/functionalTest/config.yml')
        def sourceDirectory = new File('build/resources/src')
        def packageName = 'it.fulminazzo.blocksmith'
        def className = 'BlocksmithConfig'
        def expected = new File('build/resources/functionalTest/BlocksmithConfig.java')

        and:
        if (sourceDirectory.exists()) sourceDirectory.deleteDir()

        when:
        def file = ConfigurationBeanBuilder.generate(LOGGER, configurationFile, sourceDirectory, packageName, className)

        then:
        file.exists()

        and:
        file.readLines() == expected.readLines()
    }

}
