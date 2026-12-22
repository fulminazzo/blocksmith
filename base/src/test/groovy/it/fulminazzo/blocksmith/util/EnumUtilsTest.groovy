package it.fulminazzo.blocksmith.util

import spock.lang.Specification

class EnumUtilsTest extends Specification {
    private static final String INVALID_COLOR = 'yellow'

    def 'test that getValueOrNull returns #expected for #expected.name().toLowerCase()'() {
        expect:
        EnumUtils.getValueOrNull(Color, expected.name().toLowerCase(Locale.ROOT)) == expected

        where:
        expected << Color.values()
    }

    def 'test that getValueOrNull returns null for invalid color'() {
        expect:
        EnumUtils.getValueOrNull(Color, INVALID_COLOR) == null
    }

    def 'test that getValue returns #expected for #expected.name().toLowerCase()'() {
        expect:
        EnumUtils.getValue(Color, expected.name().toLowerCase(Locale.ROOT)) == expected

        where:
        expected << Color.values()
    }

    def 'test that getValue throws for invalid color'() {
        when:
        EnumUtils.getValue(Color, INVALID_COLOR)

        then:
        def e = thrown(EnumUtils.InvalidValueException)
        e.message ==~ /.*'$INVALID_COLOR'.*$Color.simpleName.*${Color.values()*.name().join(', ')}.*/
    }

    def 'test that getValue truncates long valid values in exception message'() {
        when:
        EnumUtils.getValue(LargeEnum, INVALID_COLOR)

        then:
        def e = thrown(EnumUtils.InvalidValueException)
        e.message ==~ /.*'$INVALID_COLOR'.*$LargeEnum.simpleName.*${LargeEnum.values()*.name().subList(0, 3).join(', ')}\.\.\..*/
    }

    enum Color {
        RED, GREEN, BLUE

    }

    enum LargeEnum {
        VERY_LONG_ENUM_CONSTANT_01,
        VERY_LONG_ENUM_CONSTANT_02,
        VERY_LONG_ENUM_CONSTANT_03,
        VERY_LONG_ENUM_CONSTANT_04,
        VERY_LONG_ENUM_CONSTANT_05

    }

}
