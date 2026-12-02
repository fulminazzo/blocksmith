package it.fulminazzo.blocksmith.data.application

import it.fulminazzo.blocksmith.application.ApplicationInitializer
import it.fulminazzo.blocksmith.data.Repository
import it.fulminazzo.blocksmith.data.RepositoryDataSource
import it.fulminazzo.blocksmith.data.RepositorySettings
import it.fulminazzo.blocksmith.data.User
import it.fulminazzo.blocksmith.data.config.DataSourceConfig
import it.fulminazzo.blocksmith.data.config.DataSourceFactories
import spock.lang.Specification

class DataHooksFunctionalTest extends Specification {
    private DataSourceConfig config
    private RepositorySettings settings

    private RepositoryDataSource dataSource
    private Repository repository

    void setup() {
        config = new MockDataSourceConfig()
        settings = Mock(RepositorySettings)

        repository = Mock(Repository)
        dataSource = Mock(RepositoryDataSource) {
            it.newRepository(User, settings) >> repository
        }

        DataSourceFactories.registerFactory(MockDataSourceConfig, c -> dataSource)
    }

    def 'test application lifecycle correctly sets components'() {
        given:
        final application = new TestApplication()
        application.dataSourceConfig = config
        application.settings = settings

        and:
        final initializer = new ApplicationInitializer(application)

        when:
        initializer.initialize()

        then:
        noExceptionThrown()

        when:
        initializer.start()

        then:
        def ds = application.dataSource
        ds != null
        ds.is(dataSource)

        and:
        def r = application.repository
        r != null
        r.is(repository)

        when:
        initializer.stop()

        then:
        1 * dataSource.close()
        application.dataSource == null

        and:
        application.repository == null
    }

    static class MockDataSourceConfig implements DataSourceConfig {

    }

}
