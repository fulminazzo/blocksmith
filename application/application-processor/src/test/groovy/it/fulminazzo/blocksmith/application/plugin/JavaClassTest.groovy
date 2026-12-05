package it.fulminazzo.blocksmith.application.plugin

import spock.lang.Specification

class JavaClassTest extends Specification {

    def 'test that fromString and toString returns the fully qualified class name'() {
        expect:
        JavaClass.fromString(classPath).toString() == expected

        where:
        classPath         | expected
        'it.example.Main' | 'it.example.Main'
        'Main'            | 'Main'
    }

    def 'impl adds the implementation suffix when missing'() {
        expect:
        new JavaClass(packagePath, className).impl().toString() == expected

        where:
        packagePath  | className | expected
        'it.example' | 'Main'    | 'it.example.MainImpl'
        ''           | 'Main'    | 'MainImpl'
    }

    def 'impl returns the same instance when the implementation suffix is already present'() {
        given:
        def javaClass = new JavaClass('it.example', 'MainImpl')

        expect:
        javaClass.impl().is(javaClass)
    }

}
