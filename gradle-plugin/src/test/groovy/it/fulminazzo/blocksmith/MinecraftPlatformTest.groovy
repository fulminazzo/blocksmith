package it.fulminazzo.blocksmith

import spock.lang.Specification

class MinecraftPlatformTest extends Specification {

    def 'test that #platform matches of #group and #artifact returns #expected'() {
        expect:
        platform.matches(group, artifact) == expected

        where:
        platform                     | group                 | artifact         || expected
        // Bukkit
        MinecraftPlatform.BUKKIT     | 'org.spigotmc'        | 'spigot-api'     || true
        MinecraftPlatform.BUKKIT     | 'io.papermc.paper'    | 'paper-api'      || true
        MinecraftPlatform.BUKKIT     | 'org.bukkit'          | 'bukkit'         || true
        MinecraftPlatform.BUKKIT     | 'org.spigotmc'        | 'spigot'         || true
        MinecraftPlatform.BUKKIT     | 'net.md-5'            | 'bungeecord-api' || false
        MinecraftPlatform.BUKKIT     | 'com.velocitypowered' | 'velocity-api'   || false
        MinecraftPlatform.BUKKIT     | 'dev.folia'           | 'folia-api'      || false
        MinecraftPlatform.BUKKIT     | 'org.unknown'         | 'unknown'        || false
        // Bungeecord
        MinecraftPlatform.BUNGEECORD | 'org.spigotmc'        | 'spigot-api'     || false
        MinecraftPlatform.BUNGEECORD | 'io.papermc.paper'    | 'paper-api'      || false
        MinecraftPlatform.BUNGEECORD | 'org.bukkit'          | 'bukkit'         || false
        MinecraftPlatform.BUNGEECORD | 'org.spigotmc'        | 'spigot'         || false
        MinecraftPlatform.BUNGEECORD | 'net.md-5'            | 'bungeecord-api' || true
        MinecraftPlatform.BUNGEECORD | 'com.velocitypowered' | 'velocity-api'   || false
        MinecraftPlatform.BUNGEECORD | 'dev.folia'           | 'folia-api'      || false
        MinecraftPlatform.BUNGEECORD | 'org.unknown'         | 'unknown'        || false
        // Velocity
        MinecraftPlatform.VELOCITY   | 'org.spigotmc'        | 'spigot-api'     || false
        MinecraftPlatform.VELOCITY   | 'io.papermc.paper'    | 'paper-api'      || false
        MinecraftPlatform.VELOCITY   | 'org.bukkit'          | 'bukkit'         || false
        MinecraftPlatform.VELOCITY   | 'org.spigotmc'        | 'spigot'         || false
        MinecraftPlatform.VELOCITY   | 'net.md-5'            | 'bungeecord-api' || false
        MinecraftPlatform.VELOCITY   | 'com.velocitypowered' | 'velocity-api'   || true
        MinecraftPlatform.VELOCITY   | 'dev.folia'           | 'folia-api'      || false
        MinecraftPlatform.VELOCITY   | 'org.unknown'         | 'unknown'        || false
        // Folia
        MinecraftPlatform.FOLIA      | 'org.spigotmc'        | 'spigot-api'     || false
        MinecraftPlatform.FOLIA      | 'io.papermc.paper'    | 'paper-api'      || false
        MinecraftPlatform.FOLIA      | 'org.bukkit'          | 'bukkit'         || false
        MinecraftPlatform.FOLIA      | 'org.spigotmc'        | 'spigot'         || false
        MinecraftPlatform.FOLIA      | 'net.md-5'            | 'bungeecord-api' || false
        MinecraftPlatform.FOLIA      | 'com.velocitypowered' | 'velocity-api'   || false
        MinecraftPlatform.FOLIA      | 'dev.folia'           | 'folia-api'      || true
        MinecraftPlatform.FOLIA      | 'org.unknown'         | 'unknown'        || false
    }

    def 'test that fromCoordinates of #group and #artifact returns #expected'() {
        when:
        def actual = MinecraftPlatform.fromCoordinates(group, artifact)

        then:
        actual == expected

        where:
        group                 | artifact         || expected
        // Bukkit
        'org.spigotmc'        | 'spigot-api'     || MinecraftPlatform.BUKKIT
        'io.papermc.paper'    | 'paper-api'      || MinecraftPlatform.BUKKIT
        'org.bukkit'          | 'bukkit'         || MinecraftPlatform.BUKKIT
        'org.spigotmc'        | 'spigot'         || MinecraftPlatform.BUKKIT
        // BungeeCord
        'net.md-5'            | 'bungeecord-api' || MinecraftPlatform.BUNGEECORD
        // Velocity
        'com.velocitypowered' | 'velocity-api'   || MinecraftPlatform.VELOCITY
        // Folia
        'dev.folia'           | 'folia-api'      || MinecraftPlatform.FOLIA
        // Invalid
        'org.unknown'         | 'unknown'        || null
    }

}
