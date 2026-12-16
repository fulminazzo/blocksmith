package it.fulminazzo.blocksmith.application

import org.slf4j.Marker
import org.slf4j.event.Level
import spock.lang.Specification

import javax.annotation.processing.Messager
import javax.tools.Diagnostic

class MessagerLoggerTest extends Specification {
    private final MessagerLogger logger = new MessagerLogger('Test Logger')
    private Messager previous

    def setup() {
        previous = MessagerLogger.messager
    }

    def cleanup() {
        MessagerLogger.messager = previous
    }

    def 'test handleNormalizedLoggingCall with #level prints with #expected kind'() {
        given:
        final message = 'Hello, World!'
        final exception = new IndexOutOfBoundsException()

        and:
        def messager = Mock(Messager)
        MessagerLogger.messager = messager

        when:
        logger.handleNormalizedLoggingCall(level, Mock(Marker), message, [] as Object[], exception)

        then:
        1 * messager.printMessage(expected, message)

        where:
        level       || expected
        Level.INFO  || Diagnostic.Kind.NOTE
        Level.WARN  || Diagnostic.Kind.WARNING
        Level.ERROR || Diagnostic.Kind.ERROR
    }

    def 'test that #level enabled returns #expected'() {
        expect:
        logger."${level.name().toLowerCase()}Enabled" == expected

        and:
        logger."is${level.name().toLowerCase().capitalize()}Enabled"(Mock(Marker)) == expected

        where:
        level       || expected
        Level.INFO  || true
        Level.WARN  || true
        Level.ERROR || true
        Level.DEBUG || false
        Level.TRACE || false
    }

}
