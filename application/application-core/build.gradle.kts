import it.fulminazzo.blocksmith.gradle.GenerateFontNames

plugins {
    id("blocksmith.figlet-fonts-class-generator")
}

val generateFontNames = tasks.named<GenerateFontNames>("generateFontNames") {
    packageName.set("${rootProject.group}.${rootProject.name}.application.banner")
}

tasks.compileJava {
    dependsOn(generateFontNames)
}
