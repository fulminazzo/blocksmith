package it.fulminazzo.blocksmith

import org.gradle.api.Action
import org.gradle.api.Project
import org.gradle.api.Task
import org.gradle.testfixtures.ProjectBuilder
import spock.lang.Specification

/**
 * An helper for task related integration tests.
 */
abstract class TaskIntegrationTestHelper extends Specification {
    protected final Project project = ProjectBuilder.builder().build()

    protected <T extends Task> T createTask(final Class<T> taskClass, final Action<T> action) {
        return project.tasks.register(taskClass.simpleName.toLowerCase(Locale.ROOT), taskClass, action).get() as T
    }

    protected File getFile(final File file) {
        return new File(project.projectDir, file.path)
    }

    protected File moveFile(final File file, final String path) {
        def newFile = new File(project.projectDir, path)
        newFile.parentFile.mkdirs()
        newFile << file.readLines().join('\n')
        return newFile
    }

}
