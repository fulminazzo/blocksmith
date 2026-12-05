package it.fulminazzo.blocksmith.application.bukkit

import it.fulminazzo.blocksmith.application.ApplicationMetadata
import it.fulminazzo.blocksmith.application.JavaClass
import spock.lang.Specification

class BukkitPluginMetadataTest extends Specification {

    def 'test that create maps application metadata to Bukkit plugin metadata'() {
        given:
        def applicationMetadata = ApplicationMetadata.builder()
                .name('TestPlugin')
                .version('1.2.3')
                .description('A test plugin')
                .authors(['First Author', 'Second Author'].toSet())
                .mainClass(JavaClass.fromString('it.example.TestPlugin'))
                .website('https://example.com')
                .dependencies(['RequiredDependency'].toSet())
                .optionalDependencies(['OptionalDependency'].toSet())
                .build()

        when:
        def metadata = BukkitPluginMetadata.create(
                applicationMetadata,
                'it.example.GeneratedPlugin',
                true
        )

        then:
        metadata.name == 'TestPlugin'
        metadata.version == '1.2.3'
        metadata.main == 'it.example.GeneratedPlugin'
        metadata.description == 'A test plugin'
        metadata.authors == ['First Author', 'Second Author'].toSet()
        metadata.website == 'https://example.com'
        metadata.depend == ['RequiredDependency'].toSet()
        metadata.softdepend == ['OptionalDependency'].toSet()
        metadata.apiVersion == '1.13'
        metadata.foliaSupported
    }

}
