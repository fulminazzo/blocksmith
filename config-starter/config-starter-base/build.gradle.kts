dependencies {
    compileOnly(projects.application.applicationCore)

    api(libs.jackson.json)

    api(projects.validationStarter)

    testImplementation(projects.application.applicationCore)
}
