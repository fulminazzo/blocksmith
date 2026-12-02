package it.fulminazzo.blocksmith.application

import spock.lang.Specification

class ApplicationTest extends Specification {

    def 'test that getFullName combines the application name and version'() {
        given:
        def application = Mock(Application) {
            it.name >> 'Blocksmith'
            it.version >> '1.0.0'
            it.fullName >> { callRealMethod() }
        }

        expect:
        application.fullName == 'Blocksmith v1.0.0'
    }

}
