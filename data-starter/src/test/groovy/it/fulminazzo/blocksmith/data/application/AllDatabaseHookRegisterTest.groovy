package it.fulminazzo.blocksmith.data.application

import it.fulminazzo.blocksmith.application.ApplicationComponent
import it.fulminazzo.blocksmith.application.ApplicationContext
import it.fulminazzo.blocksmith.data.AllRepositorySettings
import it.fulminazzo.blocksmith.data.RepositoryDataSource
import it.fulminazzo.blocksmith.data.RepositorySettings
import it.fulminazzo.blocksmith.data.User
import it.fulminazzo.blocksmith.data.cache.CachedDataSource
import it.fulminazzo.blocksmith.data.cache.CachedRepository
import it.fulminazzo.blocksmith.data.cache.CachedRepositorySettings
import it.fulminazzo.blocksmith.data.file.FileDataSource
import it.fulminazzo.blocksmith.data.file.FileRepository
import it.fulminazzo.blocksmith.data.file.FileRepositorySettings
import it.fulminazzo.blocksmith.data.memory.MemoryDataSource
import it.fulminazzo.blocksmith.data.memory.MemoryRepository
import it.fulminazzo.blocksmith.data.memory.MemoryRepositorySettings
import it.fulminazzo.blocksmith.data.mongodb.MongoDataSource
import it.fulminazzo.blocksmith.data.mongodb.MongoRepository
import it.fulminazzo.blocksmith.data.mongodb.MongoRepositorySettings
import it.fulminazzo.blocksmith.data.redis.RedisDataSource
import it.fulminazzo.blocksmith.data.redis.RedisRepository
import it.fulminazzo.blocksmith.data.redis.RedisRepositorySettings
import it.fulminazzo.blocksmith.data.sql.SqlDataSource
import it.fulminazzo.blocksmith.data.sql.SqlRepository
import it.fulminazzo.blocksmith.data.sql.SqlRepositorySettings
import spock.lang.Specification

class AllDatabaseHookRegisterTest extends Specification {
    private final DatabaseHookRegister register = new DatabaseHookRegister()

    def 'test that onStartup sets correct #expectedRepositoryType for #dataSourceType'() {
        given:
        def settingsRepositories = [
                (CachedRepositorySettings) : [CachedDataSource, CachedRepository],
                (MemoryRepositorySettings) : [MemoryDataSource, MemoryRepository],
                (FileRepositorySettings)   : [FileDataSource, FileRepository],
                (SqlRepositorySettings)    : [SqlDataSource, SqlRepository],
                (RedisRepositorySettings)  : [RedisDataSource, RedisRepository],
                (MongoRepositorySettings)  : [MongoDataSource, MongoRepository],
        ]

        and:
        def dataSource = Mock(dataSourceType) {
            it.newRepository(User, _) >> { a ->
                return Mock(settingsRepositories[a[1].class][1])
            }
        }

        and:
        def settings = Mock(AllRepositorySettings) {
            it.getRepositorySettings(dataSource) >> { a ->
                return Mock(settingsRepositories.find {
                    it.value[0].isAssignableFrom(dataSourceType)
                }?.key)
            }
        }

        and:
        def context = Mock(ApplicationContext)
        def component = Mock(ApplicationComponent) {
            it.getDependency(RepositoryDataSource) >> dataSource
            it.getDependency(RepositorySettings) >> settings
            it.annotation >> Stub(Database) {
                it.entityType() >> User
            }
        }

        when:
        register.onStartup().execute(context, component)

        then:
        1 * component.set({ expectedRepositoryType.isAssignableFrom(it.class) })

        where:
        dataSourceType   || expectedRepositoryType
        CachedDataSource || CachedRepository
        MemoryDataSource || MemoryRepository
        FileDataSource   || FileRepository
        SqlDataSource    || SqlRepository
        RedisDataSource  || RedisRepository
        MongoDataSource  || MongoRepository
    }

}
