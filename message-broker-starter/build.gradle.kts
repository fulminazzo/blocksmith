plugins { id("blocksmith.composite-module") }

dependencies {
    testImplementation(projects.application.applicationCore)

    integrationTestImplementation(libs.guava)
    integrationTestImplementation(libs.test.containers.rabbitmq)
    integrationTestImplementation(libs.test.containers.kafka)
}
