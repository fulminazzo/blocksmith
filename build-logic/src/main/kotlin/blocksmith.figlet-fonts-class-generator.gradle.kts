import it.fulminazzo.blocksmith.gradle.GenerateFontNames

val generatedSourceDir = layout.buildDirectory.dir("generated/sources/figlet/java")

val sourceSets = extensions.getByType<SourceSetContainer>()
val figletFonts: Configuration = configurations.create("figletFonts")

dependencies {
    figletFonts(rootProject.libs.bundles.figlet)
}

tasks.register<GenerateFontNames>("generateFontNames") {
    description = "Generates a class containing all the available font names from the Figlet library."

    fontJars.from(figletFonts)
    outputDir.set(generatedSourceDir)

    demoText.set("Hello")

    className.set("Fonts")
}

sourceSets.named("main") {
    java.srcDir(generatedSourceDir)
}
