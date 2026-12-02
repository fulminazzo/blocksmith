package it.fulminazzo.blocksmith.application

import spock.lang.Specification

// These tests are for Jacoco coverage purposes only
class ApplicationExceptionTest extends Specification {

    def 'test all constructors'() {
        when:
        def e = new ApplicationException(*arguments)

        then:
        e != null

        and:
        e.message == expectedMessage
        expectedCauseClass == null
                ? e.cause == null
                : e.cause.class == expectedCauseClass

        where:
        arguments                                  || expectedMessage  | expectedCauseClass
        [new IOException()]                        || IOException.name | IOException
        [new IOException(), 'Hello!']              || 'Hello!'         | IOException
        [new IOException(), 'Hello, %s!', 'world'] || 'Hello, world!'  | IOException
        ['Hello!']                                 || 'Hello!'         | null
        ['Hello, %s!', 'world']                    || 'Hello, world!'  | null
    }

}
