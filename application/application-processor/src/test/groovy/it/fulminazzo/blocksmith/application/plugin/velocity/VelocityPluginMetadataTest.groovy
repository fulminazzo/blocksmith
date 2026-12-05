package it.fulminazzo.blocksmith.application.plugin.velocity

import it.fulminazzo.blocksmith.application.plugin.ApplicationMetadata
import it.fulminazzo.blocksmith.application.plugin.JavaClass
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
        with(metadata) {
            id == 'testplugin'
            name == 'TestPlugin'
            main == 'it.example.GeneratedPlugin'
            version == '1.2.3'
            description == 'A test plugin'
            authors == ['First Author', 'Second Author'].toSet()
            url == 'https://example.com'
            dependencies.collectEntries { [(it.name) : it.optional] } == [
                    RequiredDependency : false,
                    OptionalDependency : true
            ]
        }
    }

}
