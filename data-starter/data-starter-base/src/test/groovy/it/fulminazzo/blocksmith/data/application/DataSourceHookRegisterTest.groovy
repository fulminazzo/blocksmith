package it.fulminazzo.blocksmith.data.application

import it.fulminazzo.blocksmith.application.ApplicationComponent
import it.fulminazzo.blocksmith.application.ApplicationContext
import it.fulminazzo.blocksmith.data.MockDataSource
import it.fulminazzo.blocksmith.data.config.DataSourceConfig
import it.fulminazzo.blocksmith.data.config.DataSourceFactories
import it.fulminazzo.blocksmith.data.config.MockDataSourceConfig
import it.fulminazzo.blocksmith.data.config.MockDataSourceFactory
import spock.lang.Specification

class DataSourceHookRegisterTest extends Specification {
    private final DataSourceHookRegister register = new DataSourceHookRegister()

    void setup() {
        DataSourceFactories.registerFactory(MockDataSourceConfig, new MockDataSourceFactory())
    }

    def 'test that onStartup sets correct type of data source'() {
        given:
        def context = Mock(ApplicationContext)
        def component = Mock(ApplicationComponent) {
            it.getDependency(DataSourceConfig) >> new MockDataSourceConfig()
        }

        when:
        register.onStartup().execute(context, component)

        then:
        1 * component.set(_ as MockDataSource)
    }

}
