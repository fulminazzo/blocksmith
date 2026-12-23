package it.fulminazzo.blocksmith.application

import spock.lang.Specification

class ApplicationUtilsTest extends Specification {

    def 'test that tryConvertNumeric returns the requested numeric type'() {
        when:
        def result = ApplicationUtils.tryConvertNumeric(rawValue, targetType)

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
    }

    def 'test that tryConvertNumeric returns null for unsupported or lossy conversions'() {
        expect:
        ApplicationUtils.tryConvertNumeric(rawValue, targetType) == null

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
