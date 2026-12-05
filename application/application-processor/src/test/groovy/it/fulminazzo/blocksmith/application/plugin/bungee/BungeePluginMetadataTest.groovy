package it.fulminazzo.blocksmith.application.plugin.bungee

import it.fulminazzo.blocksmith.application.plugin.ApplicationMetadata
import it.fulminazzo.blocksmith.application.plugin.JavaClass
import spock.lang.Specification

class BungeePluginMetadataTest extends Specification {

    def 'test that create maps application metadata to Bungee plugin metadata'() {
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
        def metadata = BungeePluginMetadata.create(
                applicationMetadata,
                'it.example.GeneratedPlugin'
        )

        then:
        with(metadata) {
            name == 'TestPlugin'
            version == '1.2.3'
            main == 'it.example.GeneratedPlugin'
            description == 'A test plugin'
            author == applicationMetadata.authors.iterator().next()
            depends == ['RequiredDependency'].toSet()
            softdepends == ['OptionalDependency'].toSet()
        }
    }

}
