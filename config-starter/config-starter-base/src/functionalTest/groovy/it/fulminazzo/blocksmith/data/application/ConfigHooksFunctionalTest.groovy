package it.fulminazzo.blocksmith.data.application

import it.fulminazzo.blocksmith.application.ApplicationInitializer
import spock.lang.Specification

class ConfigHooksFunctionalTest extends Specification {

    def 'test application lifecycle correctly sets components'() {
        given:
        final application = new TestApplication()

        and:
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
