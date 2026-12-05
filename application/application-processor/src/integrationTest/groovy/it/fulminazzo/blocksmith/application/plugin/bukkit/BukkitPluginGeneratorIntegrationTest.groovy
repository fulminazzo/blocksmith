package it.fulminazzo.blocksmith.application.plugin.bukkit

import groovy.util.logging.Slf4j
import it.fulminazzo.blocksmith.application.plugin.ApplicationMetadata
import it.fulminazzo.blocksmith.application.plugin.IntegrationTestUtils
import it.fulminazzo.blocksmith.application.plugin.JavaClass
import it.fulminazzo.blocksmith.config.ConfigurationAdapter
import it.fulminazzo.blocksmith.config.ConfigurationFormat
import it.fulminazzo.blocksmith.plugingenerator.FulminazzoApplication
import spock.lang.Specification

@Slf4j
class BukkitPluginGeneratorIntegrationTest extends Specification {

    def 'test that generator correctly creates descriptor and main class files'() {
        given:
        def applicationMetadata = ApplicationMetadata.builder()
                .name('FulminazzoPlugin')
                .version('1.0')
                .description('A Fulminazzo plugin')
                .authors(['Fulminazzo'].toSet())
                .website('https://fulminazzo.it')
                .mainClass(JavaClass.fromString(FulminazzoApplication.name))
                .dependencies(['Essentials'].toSet())
                .optionalDependencies(['ViaVersion'].toSet())
                .build()
        def expectedClassName = 'it.fulminazzo.blocksmith.plugingenerator.BukkitFulminazzoApplication'

        and:
        def generatedSources = new File('build/resources/integrationTest/generated/bukkit-plugin-generator')
        if (generatedSources.exists()) generatedSources.deleteDir()
        generatedSources.mkdirs()

        and:
        def descriptorFile = new File(generatedSources, 'plugin.yml')
        def classFile = new File(generatedSources, "${expectedClassName.replace('.', File.separator)}.java")

        expect:
        IntegrationTestUtils.callPluginGeneratorCompileTask(
                generatedSources,
                descriptorFile,
                JavaClass.fromString(FulminazzoApplication.name)
        ) { e, f ->
            return new BukkitPluginGenerator(applicationMetadata, e, f, true)
        }

        and:
        descriptorFile.exists()
        def adapter = ConfigurationAdapter.newAdapter(log, ConfigurationFormat.YAML)
        def pluginMetadata = adapter.load(descriptorFile, Map)
        pluginMetadata != null
        pluginMetadata['name'] == applicationMetadata.name
        pluginMetadata['version'] == applicationMetadata.version
        pluginMetadata['description'] == applicationMetadata.description
        pluginMetadata['main'] == expectedClassName
        pluginMetadata['authors'] == applicationMetadata.authors.toList()
        pluginMetadata['website'] == applicationMetadata.website
        pluginMetadata['depend'] == applicationMetadata.dependencies.toList()
        pluginMetadata['softdepend'] == applicationMetadata.optionalDependencies.toList()
        pluginMetadata['foliaSupported'] == true

        and:
        classFile.exists()
    }

}
