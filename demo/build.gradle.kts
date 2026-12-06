plugins {
    alias(libs.plugins.shadow)
}

dependencies {
    api(rootProject.projects.application.applicationCore)
    api(rootProject.projects.application.applicationBukkit)
    api(rootProject.projects.application.applicationBungeecord)
    api(rootProject.projects.application.applicationVelocity)

    api(rootProject.projects.configStarter)
    api(rootProject.projects.dataStarter)
    api(rootProject.projects.messageBrokerStarter)

    annotationProcessor(rootProject.projects.application.applicationProcessor)

    compileOnly(libs.bukkit)
    compileOnly(libs.bungeecord)
    compileOnly(libs.velocity)

    api(libs.mariadb)
}

tasks.withType<JavaCompile>().configureEach {
    options.compilerArgs.addAll(listOf(
        "-Ablocksmith.project.group=it.fulminazzo",
        "-Ablocksmith.project.name=Blocksmith",
        "-Ablocksmith.project.version=1.0.0",
        "-Ablocksmith.platforms=folia,bungeecord,velocity"
    ))
}

tasks.shadowJar {
    duplicatesStrategy = DuplicatesStrategy.INCLUDE
    mergeServiceFiles()
}
