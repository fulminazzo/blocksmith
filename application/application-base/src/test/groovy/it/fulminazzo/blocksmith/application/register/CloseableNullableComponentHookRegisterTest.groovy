package it.fulminazzo.blocksmith.application.register

import it.fulminazzo.blocksmith.application.ApplicationComponent
import it.fulminazzo.blocksmith.application.ApplicationContext
import it.fulminazzo.blocksmith.application.ExtensionAnnotationHook
import org.jetbrains.annotations.NotNull
import spock.lang.Specification

import java.lang.annotation.Annotation

class CloseableNullableComponentHookRegisterTest extends Specification {

    def 'test that shutdown closes the component and then sets it to null'() {
        given:
        def context = Mock(ApplicationContext)
        def closeable = Mock(Closeable)
        def component = Mock(ApplicationComponent) {
            it.get(Closeable) >> closeable
        }

        when:
        closeableNullableRegister().onShutdown().execute(context, component)

        then:
        1 * closeable.close()

        then:
        1 * component.set(null)
    }

    static CloseableNullableComponentHookRegister closeableNullableRegister() {
        return new CloseableNullableComponentHookRegister() {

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
