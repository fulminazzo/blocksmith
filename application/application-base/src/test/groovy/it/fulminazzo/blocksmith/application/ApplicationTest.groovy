package it.fulminazzo.blocksmith.application

import spock.lang.Specification

class ApplicationTest extends Specification {
    private final Application application = Mock(Application) {
        it.name >> 'Blocksmith'
        it.version >> '1.0.0'
        it.fullName >> { callRealMethod() }
        it.lowerCaseName >> { callRealMethod() }
    }

    def 'test that getFullName combines the application name and version'() {
        expect:
        application.fullName == 'Blocksmith v1.0.0'
    }

    def 'test that getLowerCaseName returns the application name in lower case'() {
        expect:
        application.lowerCaseName == 'blocksmith'
    }

}
