package it.fulminazzo.blocksmith;

import it.fulminazzo.blocksmith.application.BlocksmithApplication;
import it.fulminazzo.blocksmith.broker.AllMessageChannelSettings;
import it.fulminazzo.blocksmith.broker.MessageBroker;
import it.fulminazzo.blocksmith.broker.MessageChannel;
import it.fulminazzo.blocksmith.broker.application.Broker;
import it.fulminazzo.blocksmith.broker.application.Channel;
import it.fulminazzo.blocksmith.broker.kafka.KafkaMessageChannelSettings;
import it.fulminazzo.blocksmith.broker.memory.MemoryMessageChannelSettings;
import it.fulminazzo.blocksmith.broker.plugin.PluginMessageChannelSettings;
import it.fulminazzo.blocksmith.broker.rabbitmq.RabbitMQMessageChannelSettings;
import it.fulminazzo.blocksmith.broker.redis.RedisMessageChannelSettings;
import it.fulminazzo.blocksmith.broker.tcp.TcpMessageChannelSettings;
import it.fulminazzo.blocksmith.config.ConfigurationFormat;
import it.fulminazzo.blocksmith.config.application.Configuration;
import it.fulminazzo.blocksmith.data.AllRepositorySettings;
import it.fulminazzo.blocksmith.data.Repository;
import it.fulminazzo.blocksmith.data.RepositoryDataSource;
import it.fulminazzo.blocksmith.data.application.DataSource;
import it.fulminazzo.blocksmith.data.application.Database;
import it.fulminazzo.blocksmith.data.file.FileRepositorySettings;
import it.fulminazzo.blocksmith.data.memory.MemoryRepositorySettings;
import it.fulminazzo.blocksmith.data.mongodb.MongoRepositorySettings;
import it.fulminazzo.blocksmith.data.redis.RedisRepositorySettings;
import it.fulminazzo.blocksmith.data.sql.SqlRepositorySettings;
import it.fulminazzo.blocksmith.sql.Tables;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.SneakyThrows;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.UUID;

/**
 * The main class of the plugin.
 */
@SuppressWarnings({"NotNullFieldNotInitialized", "NullableProblems", "FieldCanBeLocal", "unused"})
@BlocksmithApplication
@FieldDefaults(level = AccessLevel.PRIVATE)
@Slf4j
public abstract class Main {

    final @NotNull AllRepositorySettings databaseSettings;

    final @NotNull AllMessageChannelSettings brokerSettings;

    @Getter
    @Configuration
    @NotNull PluginConfig config;

    @DataSource(dependsOn = "config.database")
    @NotNull RepositoryDataSource<?> dataSource;

    @Getter
    @Database(dependsOn = {"dataSource", "databaseSettings"}, entityType = User.class)
    @NotNull Repository<User, UUID> userRepository;

    @Broker(dependsOn = "config.broker")
    @NotNull MessageBroker<?> messageBroker;

    @Getter
    @Channel(dependsOn = {"messageBroker", "brokerSettings"})
    @NotNull MessageChannel pluginsChannel;

    /**
     * Instantiates a new Main.
     */
    @SneakyThrows
    public Main() {

        // TODO: this should be optimized
        Class.forName("org.mariadb.jdbc.Driver");
        System.setProperty("org.jooq.no-logo", "true");
        System.setProperty("org.jooq.no-tips", "true");
        System.setProperty("io.lettuce.core.iouring", "false");

        databaseSettings = AllRepositorySettings.builder()
                .memory(new MemoryRepositorySettings()
                        .withTtl(Duration.ofMinutes(1))
                        .withExpirationStrategy(MemoryRepositorySettings.ExpiryStrategy.SCHEDULED))
                .file(new FileRepositorySettings()
                        // FIXME: find a better way, getDataFolder and getLogger is still not accessible here...
                        .withDataDirectory(new File("plugins" + File.separator + "Blocksmith", "database"))
                        .withLogger(log)
                        .withFormat(ConfigurationFormat.JSON))
                .sql(new SqlRepositorySettings()
                        .withTable(Tables.USERS)
                        .withIdColumn(Tables.USERS.ID))
                .redis(new RedisRepositorySettings()
                        .withDatabaseName("database")
                        .withCollectionName("users")
                        .withTtl(Duration.ofMinutes(1)))
                .mongo(new MongoRepositorySettings()
                        .withDatabaseName("database")
                        .withCollectionName("users"))
                .build();

        brokerSettings = AllMessageChannelSettings.builder()
                .memory(new MemoryMessageChannelSettings())
                .tcp(new TcpMessageChannelSettings())
                .rabbitMQ(new RabbitMQMessageChannelSettings()
                        .withQueueName("queue")
                        .withQueueSettings(RabbitMQMessageChannelSettings.QueueSettings::durable))
                .redis(new RedisMessageChannelSettings())
                .kafka(new KafkaMessageChannelSettings()
                        .idempotenceWithDefaults()
                        .withMessagesKey("broker-test-message")
                        .withGroupId("integration-tests-group")
                        .withAutoCommit(1_000))
                .plugin(new PluginMessageChannelSettings())
                .build()
                .withChannelName("blocksmith")
                .broadcast();
    }

    /**
     * The name of the plugin.
     *
     * @return the name
     */
    public abstract @NotNull String getName();

    /**
     * The logger of the plugin.
     *
     * @return the logger
     */
    public abstract @NotNull Logger getLogger();

    /**
     * The host of the plugin.
     *
     * @param <H> the host type
     * @return the host
     */
    public abstract <H> @NotNull H getHost();

    /**
     * Called upon plugin startup.
     */
    public void onStartup() {
        getLogger().info("{} v{} successfully started!", config.getPluginName(), config.getConfigVersion());

        UUID uuid = UUID.nameUUIDFromBytes("Alex".getBytes(StandardCharsets.UTF_8));
        userRepository.findByIdOrCreate(
                uuid,
                new User(uuid, "Alex", 24)
        ).thenCompose(u -> {
            getLogger().info("Found user: {}", u);
            return userRepository.save(new User(u.getId(), u.getName(), u.getAge() + 1));
        }).join();

        pluginsChannel.subscribeRaw(s -> {
            getLogger().info("Received message: {}", s);
        });
        pluginsChannel.send(String.format("Hello from %s from %s", getName(), getHost())).join();
    }

}
