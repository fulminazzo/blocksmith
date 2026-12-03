package it.fulminazzo.blocksmith.application

import org.jetbrains.annotations.NotNull
import spock.lang.Specification

import java.lang.annotation.Annotation

class ApplicationComponentTest extends Specification {

    def 'test that get returns the value with the requested type'() {
        given:
        def component = new TestApplicationComponent(rawValue)

        when:
        def result = component.get(targetType)

        then:
        result == expected
        result.class == targetType

        where:
        rawValue        | targetType | expected
        'Hello, world!' | String     | 'Hello, world!'
        42.0            | Integer    | 42
    }

    def 'test that get returns null for a null value'() {
        expect:
        new TestApplicationComponent(null).get(String) == null
    }

    def 'test that get throws for an invalid value type'() {
        when:
        new TestApplicationComponent('42').get(Integer)

        then:
        thrown(ApplicationException)
    }

    private static class TestApplicationComponent implements ApplicationComponent {
        String name = 'test'
        Class<?> type = String
        private Object value

        TestApplicationComponent(final Object value) {
            this.value = value
        }

        @Override
        <T> T get() {
            return (T) value
        }

        @Override
        void set(final Object value) {
            this.value = value
        }

        @Override
        <T> T getDependency(final @NotNull Class<T> dependencyClass) {
            throw new UnsupportedOperationException()
        }

        @NotNull
        @Override
        <A extends Annotation> A getAnnotation() {
            throw new UnsupportedOperationException()
        }

    }

}
