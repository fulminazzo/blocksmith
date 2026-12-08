package it.fulminazzo.blocksmith.application.plugin

import it.fulminazzo.blocksmith.application.ApplicationMetadata
import it.fulminazzo.blocksmith.application.plugin.bukkit.BukkitPluginGenerator
import it.fulminazzo.blocksmith.application.plugin.bungee.BungeePluginGenerator
import it.fulminazzo.blocksmith.application.plugin.velocity.VelocityPluginGenerator
import spock.lang.Specification

import javax.annotation.processing.Filer
import javax.lang.model.element.Element

class PluginPlatformTest extends Specification {

    def 'test that #platform creates #generatorType generator'() {
        expect:
        platform.newGenerator(Mock(ApplicationMetadata), Mock(Element), Mock(Filer)).class == generatorType

        where:
        [platform, generatorType] << [
                PluginPlatform.values(),
                [BukkitPluginGenerator, BungeePluginGenerator, VelocityPluginGenerator, BukkitPluginGenerator]
        ].transpose()
    }

}
