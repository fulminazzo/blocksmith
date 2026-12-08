package it.fulminazzo.blocksmith.application.plugin

import groovy.util.logging.Slf4j
import it.fulminazzo.blocksmith.application.ApplicationMetadata
import it.fulminazzo.blocksmith.application.IntegrationTestUtils
import it.fulminazzo.blocksmith.application.JavaClass
import it.fulminazzo.blocksmith.application.platform.PlatformPluginGenerator
import it.fulminazzo.blocksmith.application.platform.PlatformPluginMetadata
import it.fulminazzo.blocksmith.config.ConfigurationAdapter
import it.fulminazzo.blocksmith.config.ConfigurationFormat
import it.fulminazzo.blocksmith.plugingenerator.FulminazzoApplication
import spock.lang.Specification

@Slf4j
class PluginGeneratorIntegrationTest extends Specification {

    def 'test that generator correctly creates descriptor and main class files'() {
        given:
        def mainClass = JavaClass.fromString(FulminazzoApplication.name)
        def applicationMetadata = ApplicationMetadata.builder()
                .name('FulminazzoPlugin')
                .version('1.0')
                .description('A Fulminazzo plugin')
                .authors(['Fulminazzo'].toSet())
                .website('https://fulminazzo.it')
                .mainClass(mainClass)
                .dependencies([] as Set)
                .optionalDependencies([] as Set)
                .build()
        def expectedClassName = 'it.fulminazzo.blocksmith.plugingenerator.PlatformFulminazzoApplication'

        and:
        def generatedSources = new File('build/resources/integrationTest/generated/plugin-generator')
        if (generatedSources.exists()) generatedSources.deleteDir()
        generatedSources.mkdirs()

        and:
        def descriptorFile = new File(generatedSources, 'platform-plugin.json')
        def classFile = new File(generatedSources, "${expectedClassName.replace('.', File.separator)}.java")

        expect:
        IntegrationTestUtils.callPluginGeneratorCompileTask(generatedSources, mainClass) { e, f ->
            return new PlatformPluginGenerator(applicationMetadata, e, f)
        }

        and:
        descriptorFile.exists()
        def adapter = ConfigurationAdapter.newAdapter(log, ConfigurationFormat.JSON)
        def pluginMetadata = adapter.load(descriptorFile, PlatformPluginMetadata)
        pluginMetadata != null
        pluginMetadata.name() == applicationMetadata.name
        pluginMetadata.main() == expectedClassName

        and:
        classFile.exists()
    }

}
