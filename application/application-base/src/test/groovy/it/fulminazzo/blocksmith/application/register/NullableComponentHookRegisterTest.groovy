package it.fulminazzo.blocksmith.application.register

import it.fulminazzo.blocksmith.application.ApplicationComponent
import it.fulminazzo.blocksmith.application.ApplicationContext
import it.fulminazzo.blocksmith.application.ExtensionAnnotationHook
import org.jetbrains.annotations.NotNull
import spock.lang.Specification

import java.lang.annotation.Annotation

class NullableComponentHookRegisterTest extends Specification {

    def 'test that shutdown sets the component to null'() {
        given:
        def context = Mock(ApplicationContext)
        def component = Mock(ApplicationComponent)

        when:
        nullableRegister().onShutdown().execute(context, component)

        then:
        1 * component.set(null)
    }

    static NullableComponentHookRegister nullableRegister() {
        return new NullableComponentHookRegister() {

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
