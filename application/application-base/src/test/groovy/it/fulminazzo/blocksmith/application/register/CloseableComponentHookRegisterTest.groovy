package it.fulminazzo.blocksmith.application.register

import it.fulminazzo.blocksmith.application.ApplicationComponent
import it.fulminazzo.blocksmith.application.ApplicationContext
import it.fulminazzo.blocksmith.application.ApplicationException
import it.fulminazzo.blocksmith.application.ExtensionAnnotationHook
import org.jetbrains.annotations.NotNull
import spock.lang.Specification

import java.lang.annotation.Annotation

class CloseableComponentHookRegisterTest extends Specification {

    def 'test that shutdown closes the component'() {
        given:
        def context = Mock(ApplicationContext)
        def closeable = Mock(Closeable)
        def component = Mock(ApplicationComponent) {
            it.get(Closeable) >> closeable
        }

        when:
        closeableRegister().onShutdown().execute(context, component)

        then:
        1 * closeable.close()
    }

    def 'test that shutdown does nothing when the component is null'() {
        given:
        def context = Mock(ApplicationContext)
        def component = Mock(ApplicationComponent) {
            it.get(Closeable) >> null
        }

        when:
        closeableRegister().onShutdown().execute(context, component)

        then:
        noExceptionThrown()
    }

    def 'test that shutdown wraps exceptions in an ApplicationException'() {
        given:
        def context = Mock(ApplicationContext)
        def exception = new IOException()
        def closeable = Mock(Closeable) {
            it.close() >> { throw exception }
        }
        def component = Mock(ApplicationComponent) {
            it.get(Closeable) >> closeable
        }

        when:
        closeableRegister().onShutdown().execute(context, component)

        then:
        def applicationException = thrown(ApplicationException)
        applicationException.cause == exception
    }

    static CloseableComponentHookRegister closeableRegister() {
        return new CloseableComponentHookRegister() {

            @Override
            @NotNull ExtensionAnnotationHook onStartup() {
                throw new UnsupportedOperationException()
            }

            @Override
            @NotNull Class<? extends Annotation> getAnnotationType() {
                throw new UnsupportedOperationException()
            }

        }
    }

}
