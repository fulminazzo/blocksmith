package it.fulminazzo.blocksmith.config.application

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings
import groovy.util.logging.Slf4j
import it.fulminazzo.blocksmith.application.ApplicationComponent
import it.fulminazzo.blocksmith.application.ApplicationContext
import it.fulminazzo.blocksmith.application.LifecycleApplication
import it.fulminazzo.blocksmith.config.ConfigurationAdapter
import it.fulminazzo.blocksmith.config.ConfigurationFormat
import it.fulminazzo.blocksmith.util.ResourceUtils
import org.mockito.Mockito
import spock.lang.Specification

@SuppressFBWarnings(value = ['NP_LOAD_OF_KNOWN_NULL_VALUE', 'NP_ALWAYS_NULL_EXCEPTION'])
@Slf4j
class ConfigurationHookRegisterTest extends Specification {
    private final ConfigurationHookRegister register = new ConfigurationHookRegister()

    void 'test that onStartup sets config bean'() {
        given:
        final resourceUtils = Mockito.mockStatic(ResourceUtils)

        and:
        def dataFolder = new File('build/resources/test')
        def name = 'configuration'
        def file = new File(dataFolder, "${name}.yml")

        and:
        def configAdapter = Mock(ConfigurationAdapter) {
            it.load(file, ConfigBean) >> new ConfigBean(3)
        }

        and:
        def format = Mock(ConfigurationFormat) {
            it.getFile(dataFolder, name) >> file
            it.newAdapter(log) >> configAdapter
        }

        and:
        def context = Mock(ApplicationContext) {
            it.application >> Mock(LifecycleApplication) {
                it.logger >> log
                it.dataFolder >> dataFolder
            }
        }

        and:
        def component = Mock(ApplicationComponent) {
            it.type >> ConfigBean
            it.annotation >> Stub(Configuration) {
                it.format() >> format
                it.name() >> name
            }
        }

        when:
        register.onStartup().execute(context, component)

        then:
        1 * component.set(new ConfigBean(3))

        cleanup:
        resourceUtils?.close()
    }

}
