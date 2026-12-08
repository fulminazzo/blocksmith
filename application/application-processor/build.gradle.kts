dependencies {
    implementation(libs.bundles.figlet)

    api(rootProject.projects.application.applicationCore)
    api(rootProject.projects.configStarter.configStarterJson)
    api(rootProject.projects.configStarter.configStarterYaml)

    api(libs.slf4j)

    integrationTestImplementation(libs.bukkit)
    integrationTestImplementation(rootProject.projects.application.applicationBukkit)
    integrationTestImplementation(libs.bungeecord)
    integrationTestImplementation(rootProject.projects.application.applicationBungeecord)
    integrationTestImplementation(libs.velocity)
    integrationTestImplementation(rootProject.projects.application.applicationVelocity)

    functionalTestImplementation(libs.bukkit)
    functionalTestImplementation(rootProject.projects.application.applicationBukkit)
    functionalTestImplementation(libs.bungeecord)
    functionalTestImplementation(rootProject.projects.application.applicationBungeecord)
    functionalTestImplementation(libs.velocity)
    functionalTestImplementation(rootProject.projects.application.applicationVelocity)
}
