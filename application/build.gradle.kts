plugins {
    id("blocksmith.composite-module")
    id("blocksmith.minecraft-module")
}

subprojects {
    dependencies {
        compileOnly(libs.slf4j)
    }
}
