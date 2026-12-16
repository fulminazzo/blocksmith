import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

plugins {
    `java-gradle-plugin`

    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.kotlin.lombok)
}

gradlePlugin {
    plugins.create("${rootProject.name}-gradle-plugin") {
        id = "${rootProject.group}.${rootProject.name}-gradle-plugin"
        implementationClass = "${rootProject.group}.${rootProject.name}.BlocksmithGradlePlugin"
    }
    testSourceSets(sourceSets["functionalTest"], sourceSets["integrationTest"])
}

dependencies {
    implementation(projects.configStarter.configStarterGenerator)

    testImplementation(gradleTestKit())
    integrationTestImplementation(gradleTestKit())
    functionalTestImplementation(gradleTestKit())
}

tasks.named<KotlinCompile>("compileKotlin") {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_11)
    }
}

tasks.withType<com.github.spotbugs.snom.SpotBugsTask>().configureEach {
    enabled = false
}
