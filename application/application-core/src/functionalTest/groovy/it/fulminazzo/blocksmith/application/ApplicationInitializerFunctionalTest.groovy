package it.fulminazzo.blocksmith.application

import it.fulminazzo.blocksmith.application.example.ExampleApplication
import spock.lang.Specification

class ApplicationInitializerFunctionalTest extends Specification {
    private final BlocksmithApplication application = new ExampleApplication()
    private final ApplicationInitializer initializer = new ApplicationInitializer(application)

    def 'test that initialize correctly initializes the application components'() {
        when:
        initializer.initialize()

        then:
        initializer.state == ApplicationState.INITIALIZED

        and:
        def components = initializer.componentNodes
        components.size() == 2
        components[0].name == 'config'
        components[1].name == 'database'
    }

}
