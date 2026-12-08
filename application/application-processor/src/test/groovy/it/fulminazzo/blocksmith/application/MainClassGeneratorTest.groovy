package it.fulminazzo.blocksmith.application

import io.github.spannm.figlet4j.FigletFontRegistry
import io.github.spannm.figlet4j.FigletRenderer
import it.fulminazzo.blocksmith.application.banner.Banner
import it.fulminazzo.blocksmith.application.banner.BannerLines
import it.fulminazzo.blocksmith.application.banner.BannerPhase
import spock.lang.Specification

import javax.annotation.processing.Filer
import javax.lang.model.element.*

class MainClassGeneratorTest extends Specification {
    private final MainClassGenerator generator = new MainClassGenerator(
            JavaClass.fromString(getClass().name),
            Mock(Element),
            Mock(Filer)
    )

    def 'test that extractMethodsToOverride excludes methods already implemented by the main class'() {
        given:
        def mainClassElement = Mock(TypeElement)
        mainClassElement.enclosedElements >> [
                Mock(ExecutableElement) {
                    it.kind >> ElementKind.METHOD
                    it.simpleName >> new TestName('getName')
                    it.parameters >> []
                    it.modifiers >> []
                },
                Mock(ExecutableElement) {
                    it.kind >> ElementKind.METHOD
                    it.simpleName >> new TestName('getLogger')
                    it.parameters >> []
                    it.modifiers >> [Modifier.ABSTRACT]
                },
                Mock(ExecutableElement) {
                    it.kind >> ElementKind.METHOD
                    it.simpleName >> new TestName('getVersion')
                    it.parameters >> [Mock(VariableElement)]
                    it.modifiers >> []
                }
        ]

        when:
        def methodsToOverride = generator.extractMethodsToOverride(mainClassElement)

        then:
        methodsToOverride.collect {
            it.methodCode.readLines()[1].tokenize(' ')[-2].replace('()', '')
        }.toSet() == ['getVersion', 'getDataFolder', 'getLogger', 'getHost', 'onStartup', 'onShutdown'] as Set
    }

    def 'test that handleBanners returns correct code'() {
        given:
        def typeElement = Mock(TypeElement)
        typeElement.getAnnotationsByType(Banner) >> ([Stub(Banner) {
            it.font() >> '3d'
            it.text() >> 'Hello, blocksmith!'
            it.preLines() >> (['Hello'] as String[])
            it.postLines() >> (['World'] as String[])
        }] as Banner[])

        and:
        def imports = [].toSet()

        when:
        def result = generator.handleBanners(typeElement, imports)

        then:
        imports == [BannerLines.name, BannerPhase.name].toSet()

        and:
        result == """@${BannerLines.simpleName}(
\tlines = {
\t\t"Hello",
${renderer.render('Hello, blocksmith!')
                .split('\n')
                .collect { it -> "\t\t\"$it\"" }
                .join(',\n')
        },
\t\t"World"
\t},
\tphases = ${BannerPhase.simpleName}.${BannerPhase.INITIALIZATION.name()}
)
"""
    }

    def 'test that getBannerLines correctly returns lines'() {
        given:
        def banner = Stub(Banner) {
            it.font() >> '3d'
            it.text() >> 'Hello, blocksmith!'
            it.preLines() >> (['Hello'] as String[])
            it.postLines() >> (['World'] as String[])
        }

        and:
        def expected = [
                'Hello',
                *renderer.render('Hello, blocksmith!').split('\n'),
                'World'
        ]

        when:
        def lines = generator.getBannerLines(banner)

        then:
        lines == expected
    }

    def 'test that from creates an overridden getName method'() {
        when:
        def overriddenMethod = MainClassGenerator.OverrideMethod.from(Application.getMethod('getName'), true)

        then:
        overriddenMethod.importPaths == []
        overriddenMethod.methodCode == '@Override\n' +
                'public String getName() {\n' +
                '\treturn delegate.getName();\n' +
                '}\n'
    }

    def 'test that from creates an overridden getLogger method'() {
        when:
        def overriddenMethod = MainClassGenerator.OverrideMethod.from(Application.getMethod('getLogger'), true)

        then:
        overriddenMethod.importPaths == ['org.slf4j.Logger']
        overriddenMethod.methodCode == '@Override\n' +
                'public Logger getLogger() {\n' +
                '\treturn delegate.getLogger();\n' +
                '}\n'
    }

    def 'test that from creates an overridden generic getHost method'() {
        when:
        def overriddenMethod = MainClassGenerator.OverrideMethod.from(Application.getMethod('getHost'), true)

        then:
        overriddenMethod.importPaths == []
        overriddenMethod.methodCode == '@Override\n' +
                'public <H> H getHost() {\n' +
                '\treturn delegate.getHost();\n' +
                '}\n'
    }

    def 'test that from omits delegation when delegate is false'() {
        when:
        def overriddenMethod = MainClassGenerator.OverrideMethod.from(Application.getMethod('getName'), false)

        then:
        overriddenMethod.importPaths == []
        overriddenMethod.methodCode == '@Override\n' +
                'public String getName() {\n' +
                '}\n'
    }

    def 'test that from delegates a void method without a return statement'() {
        when:
        def overriddenMethod = MainClassGenerator.OverrideMethod.from(Methods.getMethod('withNoReturn'), true)

        then:
        overriddenMethod.importPaths == []
        overriddenMethod.methodCode == '@Override\n' +
                'public void withNoReturn() {\n' +
                '\tdelegate.withNoReturn();\n' +
                '}\n'
    }

    def 'test that from rejects a method with one parameter'() {
        when:
        MainClassGenerator.OverrideMethod.from(Methods.getMethod('withParameter', String), false)

        then:
        def exception = thrown(UnsupportedOperationException)
        exception.message == 'Method with parameters are not supported yet'
    }

    def 'test that from rejects a method with an unsupported return type'() {
        when:
        MainClassGenerator.OverrideMethod.from(Methods.getMethod('withUnsupportedReturnType'), false)

        then:
        def exception = thrown(UnsupportedOperationException)
        exception.message == "Unsupported return type 'java.util.List<java.lang.String>' in method: withUnsupportedReturnType "
    }

    static FigletRenderer getRenderer() {
        def font = FigletFontRegistry.loadFont('3d')
        def renderer = new FigletRenderer(font)
        renderer.strict = false
        return renderer
    }

    private interface Methods {

        void withNoReturn()

        String withParameter(final String value)

        List<String> withUnsupportedReturnType()

    }

    private static class TestName implements Name {
        private final String value

        TestName(final String value) {
            this.value = value
        }

        @Override
        int length() {
            return value.length()
        }

        @Override
        char charAt(final int index) {
            return value.charAt(index)
        }

        @Override
        CharSequence subSequence(final int start, final int end) {
            return value.subSequence(start, end)
        }

        @Override
        boolean contentEquals(final CharSequence cs) {
            return value.contentEquals(cs)
        }

        @Override
        String toString() {
            return value
        }

    }

}
