package it.fulminazzo.blocksmith.application.velocity

import it.fulminazzo.blocksmith.application.ApplicationMetadata
import it.fulminazzo.blocksmith.application.JavaClass
import spock.lang.Specification

class VelocityPluginMetadataTest extends Specification {

    def 'test that create maps application metadata to Velocity plugin metadata'() {
        given:
        def applicationMetadata = ApplicationMetadata.builder()
                .name('TestPlugin')
                .version('1.2.3')
                .description('A test plugin')
                .authors(['First Author', 'Second Author'].toSet())
                .website('https://example.com')
                .mainClass(JavaClass.fromString('it.example.TestPlugin'))
                .dependencies(['RequiredDependency'].toSet())
                .optionalDependencies(['OptionalDependency'].toSet())
                .build()

        when:
        def metadata = VelocityPluginMetadata.create(
                applicationMetadata,
                'it.example.GeneratedPlugin',
        )

        then:
        metadata.id == 'testplugin'
        metadata.name == 'TestPlugin'
        metadata.main == 'it.example.GeneratedPlugin'
        metadata.version == '1.2.3'
        metadata.description == 'A test plugin'
        metadata.authors == ['First Author', 'Second Author'].toSet()
        metadata.url == 'https://example.com'
        metadata.dependencies.collectEntries { [(it.name) : it.optional] } == [
                RequiredDependency : false,
                OptionalDependency : true
        ]
    }

}