package it.fulminazzo.blocksmith.application

import it.fulminazzo.blocksmith.reflect.Reflect
import it.fulminazzo.blocksmith.reflect.ReflectException
import spock.lang.Specification

class BlocksmithApplicationTest extends Specification {

    def 'test that #method.name is delegated'() {
        given:
        def delegate = Mock(Application)
        def application = new TestApplication()
        application.delegate = delegate

        when:
        application."${method.name}"()

        then:
        1 * delegate."${method.name}"()

        where:
        method << Application.methods
    }

    def 'test that BlocksmithApplication throws if delegate is not set'() {
        given:
        def application = new TestApplication()

        when:
        Reflect.on(application).invoke('getDelegate')

        then:
        def e = thrown(ReflectException)
        (e.cause instanceof IllegalStateException)
    }

    static final class TestApplication extends BlocksmithApplication {

        @Override
        void onStartup() {
            // no logic
        }

        @Override
        void onShutdown() {
            // no logic
        }

    }

}
