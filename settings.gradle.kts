@file:Suppress("UnstableApiUsage")

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        mavenCentral()
        maven {
            name = "spigotmc-repo"
            url = uri("https://hub.spigotmc.org/nexus/content/repositories/snapshots/")
        }
        maven {
            name = "papermc"
            url = uri("https://repo.papermc.io/repository/maven-public/")
        }
    }

}

pluginManagement {
    includeBuild("build-logic")
    repositories {
        mavenCentral()
        gradlePluginPortal()
    }
    plugins {
        kotlin("plugin.lombok") version "2.4.10"
    }
}

enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

rootProject.name = "blocksmith"

// gradle-plugin
include("gradle-plugin")
project(":gradle-plugin").name = "blocksmith-gradle-plugin"

// base
include(
    "base",

    "base:testing"
)

// validation-starter
include("validation-starter")

// application
include(
    "application",

    "application:application-base",
    "application:application-core",

    "application:application-bukkit",
    "application:application-bungeecord",
    "application:application-velocity",

    "application:application-processor"
)

// config-starter
include(
    "config-starter",

    "config-starter:config-starter-base",

    "config-starter:config-starter-json",
    "config-starter:config-starter-properties",
    "config-starter:config-starter-toml",
    "config-starter:config-starter-xml",
    "config-starter:config-starter-yaml",

    "config-starter:config-starter-testing",
    "config-starter:config-starter-generator"
)
