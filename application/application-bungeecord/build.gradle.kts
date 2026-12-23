dependencies {
    api(projects.application.applicationCore)

    api(libs.slf4j.jdk14)
}

tasks.named<Checkstyle>("checkstyleTest") {
    // Disables checkstyle for plugin shadow class
    exclude("**/net/md_5/**")
}
