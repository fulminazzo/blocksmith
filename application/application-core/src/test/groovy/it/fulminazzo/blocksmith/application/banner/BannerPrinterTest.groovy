package it.fulminazzo.blocksmith.application.banner

import org.slf4j.Logger
import spock.lang.Specification

class BannerPrinterTest extends Specification {
    private final BannerPrinter printer = new BannerPrinter()
    private final Logger logger = Mock(Logger)

    void setup() {
        printer.setLines(BannerPhase.STARTUP, ['Hello, %who%!'])
    }

    def 'test that logger correctly prints formatted lines'() {
        when:
        printer
                .setPlaceholder('who', () -> replacement)
                .printLines(logger, BannerPhase.STARTUP)

        then:
        1 * logger.info(expected)

        where:
        replacement || expected
        'World'     || 'Hello, World!'
        null        || 'Hello, null!'
    }

    def 'test that logger prints without parsing placeholders if no placeholder is set'() {
        when:
        printer.printLines(logger, BannerPhase.STARTUP)

        then:
        1 * logger.info('Hello, %who%!')
    }

    def 'test that logger prints without parsing placeholders if phase is different'() {
        when:
        printer
                .setPlaceholder(BannerPhase.SHUTDOWN, 'who', () -> 'World')
                .printLines(logger, BannerPhase.STARTUP)

        then:
        1 * logger.info('Hello, %who%!')
    }

    def 'test that logger does not print if phase is different'() {
        when:
        printer.printLines(logger, BannerPhase.SHUTDOWN)

        then:
        0 * logger.info(_)
    }

}
