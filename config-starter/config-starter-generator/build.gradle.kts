dependencies {
    compileOnly(gradleApi())

    api(libs.java.parser)

    api(projects.configStarter)

    functionalTestImplementation(gradleApi())
    testImplementation(gradleApi())
}
