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

    def 'test that get returns correct requested value'() {
        given:
        def context = new ApplicationContext(Mock(Application), [value : 'Hello, world!'])

        when:
        def result = context.get('value', String)

        then:
        result == 'Hello, world!'
    }

    def 'test that get returns null for a missing or null value'() {
        given:
        def context = new ApplicationContext(Mock(Application), values)

        expect:
        context.get('value', String) == null

        where:
        values << [[:], [value : null]]
    }

    def 'test that get throws for an invalid variable type'() {
        given:
        def context = new ApplicationContext(Mock(Application), [value : '42'])

        when:
        context.get('value', Integer)

        then:
        thrown(ApplicationException)
    }

}
