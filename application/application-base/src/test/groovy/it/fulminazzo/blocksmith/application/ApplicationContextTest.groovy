package it.fulminazzo.blocksmith.application

import spock.lang.Specification

class ApplicationContextTest extends Specification {

    def 'test that copy preserves context state and isolates variables'() {
        given:
        def application = Mock(Application)
        def context = new ApplicationContext(application, [value : 'original'])

        when:
        def copy = context.copy()
        copy.addVariable('copyOnly', 'copied')
        copy.removeVariable('value')

        then:
        copy.application == application
        copy.get('value', String) == null
        copy.get('copyOnly', String) == 'copied'
        context.get('value', String) == 'original'
        context.get('copyOnly', String) == null
    }

    def 'test that addVariable stores a variable in the context'() {
        given:
        def context = new ApplicationContext(Mock(Application), [:])

        when:
        context.addVariable('value', 'stored')

        then:
        context.get('value', String) == 'stored'
    }

    def 'test that removeVariable removes only the named variable'() {
        given:
        def context = new ApplicationContext(Mock(Application), [value : 'remove', other : 'keep'])

        when:
        context.removeVariable('value')

        then:
        context.get('value', String) == null
        context.get('other', String) == 'keep'
    }

    def 'test that get returns values with the requested numeric type'() {
        given:
        def context = new ApplicationContext(Mock(Application), [value : rawValue])

        when:
        def result = context.get('value', targetType)

        then:
        result == expected
        result.class == targetType

        where:
        rawValue          | targetType | expected
        42.0              | Long       | 42L
        42.0              | Integer    | 42
        42.0              | Short      | (short) 42
        42.0              | Byte       | (byte) 42
        42d               | Integer    | 42
        42 as BigInteger  | Integer    | 42
        3.0               | Float      | 3.0f
        42                | Long       | 42L
        42                | Double     | 42.0
        42                | Float      | 42.0f
        42L               | Double     | 42.0
        42L               | Integer    | 42
        3.0f              | Double     | 3.0
        (short) 42        | Integer    | 42
        (short) 42        | Long       | 42L
        (byte) 42         | Integer    | 42
        (byte) 42         | Long       | 42L
        (byte) 42         | Double     | 42.0
        -10.0             | Long       | -10L
        0.0               | Integer    | 0
        1.5               | Float      | 1.5f
        1.414             | Float      | 1.414f
        0.123456789012345 | Float      | 0.12345679f
        'Hello, world!'   | String     | 'Hello, world!'
    }

    def 'test that get returns null for a missing or null value'() {
        given:
        def context = new ApplicationContext(Mock(Application), values)

        expect:
        context.get('value', String) == null

        where:
        values << [[:], [value : null]]
    }

    def 'test that get throws for an invalid numeric conversion'() {
        given:
        def context = new ApplicationContext(Mock(Application), [value : rawValue])

        when:
        context.get('value', targetType)

        then:
        thrown(ApplicationException)

        where:
        rawValue                | targetType
        42.5                    | Long
        42.5                    | Integer
        Integer.MAX_VALUE + 1.0 | Integer
        Short.MAX_VALUE + 1.0   | Short
        Byte.MAX_VALUE + 1.0    | Byte
        Integer.MIN_VALUE - 1.0 | Integer
        Double.MAX_VALUE        | Float
        Double.NaN              | Float
        '42'                    | Integer
        42                      | BigDecimal
    }

}
