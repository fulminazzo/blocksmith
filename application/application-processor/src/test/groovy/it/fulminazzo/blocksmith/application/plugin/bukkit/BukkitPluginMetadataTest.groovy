package it.fulminazzo.blocksmith.application.plugin.bukkit

import it.fulminazzo.blocksmith.application.plugin.ApplicationMetadata
import it.fulminazzo.blocksmith.application.plugin.JavaClass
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
        with(metadata) {
            name == 'TestPlugin'
            version == '1.2.3'
            main == 'it.example.GeneratedPlugin'
            description == 'A test plugin'
            authors == ['First Author', 'Second Author'].toSet()
            website == 'https://example.com'
            depend == ['RequiredDependency'].toSet()
            softdepend == ['OptionalDependency'].toSet()
            apiVersion == '1.13'
            foliaSupported
        }
    }

}
