dependencies {
    compileOnly(projects.application.applicationCore)

    api(projects.validationStarter)

    testImplementation(projects.application.applicationCore)
}
