dependencies {
    api(rootProject.projects.application.applicationCore)
    api(rootProject.projects.configStarter.configStarterJson)
    api(rootProject.projects.configStarter.configStarterYaml)

    integrationTestImplementation(libs.bukkit)
    integrationTestImplementation(rootProject.projects.application.applicationBukkit)

    integrationTestImplementation(libs.bungeecord)
    integrationTestImplementation(rootProject.projects.application.applicationBungeecord)
}
