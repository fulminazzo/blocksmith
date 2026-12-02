package it.fulminazzo.blocksmith.data.application

import it.fulminazzo.blocksmith.application.ApplicationComponent
import it.fulminazzo.blocksmith.application.ApplicationContext
import it.fulminazzo.blocksmith.data.*
import spock.lang.Specification

class RepositoryHookRegisterTest extends Specification {
    private final RepositoryHookRegister register = new RepositoryHookRegister()

    def 'test that onStartup sets correct type of repository'() {
        given:
        def context = Mock(ApplicationContext)
        def component = Mock(ApplicationComponent) {
            it.getDependency(RepositoryDataSource) >> new MockDataSource()
            it.getDependency(RepositorySettings) >> new MockRepositorySettings()
            it.annotation >> Stub(Database) {
                it.entityType() >> User
            }
        }

        when:
        register.onStartup().execute(context, component)

        then:
        1 * component.set(_ as MockRepository)
    }

}
