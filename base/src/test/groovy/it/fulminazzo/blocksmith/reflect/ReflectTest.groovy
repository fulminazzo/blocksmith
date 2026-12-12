package it.fulminazzo.blocksmith.reflect

import spock.lang.Specification

import java.lang.reflect.Constructor
import java.lang.reflect.Field
import java.lang.reflect.InvocationTargetException
import java.lang.reflect.Method

@SuppressWarnings('GroovyAccessibility')
class ReflectTest extends Specification {
    private Reflect reflect

    void setup() {
        reflect = new Reflect(String, '')
    }

    def 'test that getMethod finds a method with a single varargs parameter by its array type'() {
        given:
        def reflect = new Reflect(ProcessBuilder, new ProcessBuilder())
        def expected = ProcessBuilder.getDeclaredMethod('command', String[].class)

        expect:
        reflect.getMethod('command', String[].class) == expected
    }

    def 'test that init with #exception throws ReflectException'() {
        given:
        def constructor = Mock(Constructor) {
            it.newInstance(_) >> { throw exception }
            it.trySetAccessible() >> true
            it.declaringClass >> Object
            it.parameters >> [].toArray()
            it.parameterTypes >> [].toArray()
        }

        when:
        reflect.init(constructor)

        then:
        def e = thrown(ReflectException)
        e.message ==~ /Could not get instance from .*/
        e.cause == exception.cause

        where:
        exception << [
                new InvocationTargetException(new RuntimeException('Test runtime exception')),
                new InvocationTargetException(new Error('Test error')),
                new InvocationTargetException(new Exception('Test exception'))
        ]
    }

    def 'test that init throws ReflectException on IllegalAccessException'() {
        given:
        def constructor = Mock(Constructor) {
            it
            it.newInstance(_) >> { throw new IllegalAccessException() }
            it.trySetAccessible() >> true
            it.declaringClass >> Object
            it.parameters >> [].toArray()
            it.parameterTypes >> [].toArray()
        }

        when:
        reflect.init(constructor)

        then:
        def e = thrown(ReflectException)
        e.message ==~ /Could not get instance from .*/
    }

    def 'test that set throws ReflectException on IllegalAccessException'() {
        given:
        def field = Mock(Field) {
            it.set(_, _) >> { throw new IllegalAccessException() }
            it.trySetAccessible() >> true
        }

        when:
        reflect.set(field, null)

        then:
        def e = thrown(ReflectException)
        e.message ==~ /Could not set value of field.*/
    }

    def 'test that get throws ReflectException on IllegalAccessException'() {
        given:
        def field = Mock(Field) {
            it.get(_) >> { throw new IllegalAccessException() }
            it.trySetAccessible() >> true
        }

        when:
        reflect.get(field)

        then:
        def e = thrown(ReflectException)
        e.message ==~ /Could not get value of field.*/
    }

    def 'test that invoke with #exception throws ReflectException'() {
        given:
        def method = Mock(Method) {
            it.invoke(_, _) >> { throw exception }
            it.trySetAccessible() >> true
            it.parameters >> [].toArray()
            it.parameterTypes >> [].toArray()
            it.returnType >> void
        }

        when:
        reflect.invoke(method)

        then:
        def e = thrown(ReflectException)
        e.message ==~ /Could not invoke method.*/
        e.cause == exception.cause

        where:
        exception << [
                new InvocationTargetException(new RuntimeException('Test runtime exception')),
                new InvocationTargetException(new Error('Test error')),
                new InvocationTargetException(new Exception('Test exception'))
        ]
    }

    def 'test that invoke throws ReflectException on IllegalAccessException'() {
        given:
        def method = Mock(Method) {
            it.invoke(_, _) >> { throw new IllegalAccessException() }
            it.trySetAccessible() >> true
            it.parameters >> [].toArray()
            it.parameterTypes >> [].toArray()
            it.returnType >> void
        }

        when:
        reflect.invoke(method)

        then:
        def e = thrown(ReflectException)
        e.message ==~ /Could not invoke method.*/
    }

    def 'test that Reflect throws if it is not able to set accessible an object'() {
        given:
        def field = Mock(Field) {
            it.trySetAccessible() >> false
        }

        when:
        reflect.get(field)

        then:
        def e = thrown(ReflectException)
        e.message == "Could not set accessible object: ${field}"
    }

}
