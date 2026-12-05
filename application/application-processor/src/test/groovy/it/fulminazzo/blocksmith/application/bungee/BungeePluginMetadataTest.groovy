package it.fulminazzo.blocksmith.application.bungee

import it.fulminazzo.blocksmith.application.ApplicationMetadata
import it.fulminazzo.blocksmith.application.JavaClass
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
        metadata.name == 'TestPlugin'
        metadata.version == '1.2.3'
        metadata.main == 'it.example.GeneratedPlugin'
        metadata.description == 'A test plugin'
        metadata.author == applicationMetadata.authors.iterator().next()
        metadata.depends == ['RequiredDependency'].toSet()
        metadata.softdepends == ['OptionalDependency'].toSet()
    }

}