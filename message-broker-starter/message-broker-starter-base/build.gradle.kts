dependencies {
    compileOnly(projects.application.applicationCore)

    api(projects.validationStarter)

    api(project.projects.dataStarter.dataStarterMapper.dataStarterMapperJson)

    testImplementation(projects.application.applicationCore)
    functionalTestImplementation(projects.application.applicationCore)
}
