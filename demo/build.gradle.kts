import org.jooq.meta.jaxb.Property

plugins {
    alias(libs.plugins.shadow)

    alias(libs.plugins.jooq)
}

dependencies {
    api(rootProject.projects.application.applicationCore)
    api(rootProject.projects.application.applicationBukkit)
    api(rootProject.projects.application.applicationBungeecord)
    api(rootProject.projects.application.applicationVelocity)

    api(rootProject.projects.configStarter)
    api(rootProject.projects.dataStarter)
    api(rootProject.projects.messageBrokerStarter)

    annotationProcessor(rootProject.projects.application.applicationProcessor)

    compileOnly(libs.bukkit)
    compileOnly(libs.bungeecord)
    compileOnly(libs.velocity)

    api(libs.mariadb)

    jooqGenerator(libs.jooq.meta.extensions)
}

tasks.withType<JavaCompile>().configureEach {
    options.compilerArgs.addAll(listOf(
        "-Ablocksmith.project.group=it.fulminazzo",
        "-Ablocksmith.project.name=Blocksmith",
        "-Ablocksmith.project.version=1.0.0",
        "-Ablocksmith.platforms=folia,bungeecord,velocity"
    ))
}

tasks.shadowJar {
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE

    // The transformer must see every copy of these
    filesMatching("META-INF/services/**") {
        duplicatesStrategy = DuplicatesStrategy.INCLUDE
    }

    mergeServiceFiles()
}

jooq {
    version.set(libs.versions.jooq.asProvider())

    configurations {
        create("main") {
            generateSchemaSourceOnCompilation.set(true)

            jooqConfiguration.apply {
                generator.apply {
                    name = "org.jooq.codegen.DefaultGenerator"

                    database.apply {
                        name = "org.jooq.meta.extensions.ddl.DDLDatabase"
                        properties.addAll(listOf(
                            Property().withKey("scripts")
                                .withValue(layout.projectDirectory.file("src/schema/schema.sql").asFile.absolutePath),
                            Property().withKey("sort").withValue("semantic"),
                            Property().withKey("defaultNameCase").withValue("lower")
                        ))
                    }

                    target.apply {
                        packageName = "it.fulminazzo.blocksmith.sql"
                    }
                }
            }
        }
    }
}
