package it.fulminazzo.blocksmith.data.application

import it.fulminazzo.blocksmith.application.ApplicationInitializer
import it.fulminazzo.blocksmith.application.LifecycleApplication
import spock.lang.RepeatUntilFailure
import spock.lang.Shared
import spock.lang.Specification

class ConfigHooksFunctionalTest extends Specification {
    @Shared
    private final LifecycleApplication application = new TestApplication()

    void setupSpec() {
        application.dataFolder.deleteDir()
    }

    /**
     * This test is repeated twice:
     * - once to ensure that the application extracts the configuration file;
     * - then, to ensure that the application correctly reads the already extracted configuration file.
     */
    @RepeatUntilFailure(maxAttempts = 2)
    def 'test application lifecycle correctly sets components'() {
        given:
        final initializer = new ApplicationInitializer(application)

        when:
        initializer.initialize()

        then:
        noExceptionThrown()

        when:
        initializer.start()

        then:
        def config = application.configBean
        config != null
        config.version == 3

        when:
        initializer.stop()

        then:
        application.configBean == null
    }

}
