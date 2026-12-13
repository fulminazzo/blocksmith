package it.fulminazzo.blocksmith;

import it.fulminazzo.blocksmith.config.Comment;
import it.fulminazzo.blocksmith.config.MyDatabaseConfig;
import it.fulminazzo.blocksmith.config.MyServerConfig;
import it.fulminazzo.blocksmith.validation.annotation.Alphabetical;
import it.fulminazzo.blocksmith.validation.annotation.NonNull;
import lombok.Value;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * The blocksmith configuration
 */
@Value
public class BlocksmithEnhancedConfigExternalConfigClasses {

    /**
     * This field has remained untouched by Blocksmith,
     * assuming the user has specified a custom configuration section bean.
     * If this is not the case, either remove the import or the field
     * and re-generate the configuration class.
     */
    @Comment({
            "Server settings of the application.",
            "Set these accordingly!"
    })
    @NotNull
    @NonNull
    private MyServerConfig server;

    @Comment("Name of the application")
    @NotNull
    @NonNull
    @Alphabetical
    private String name = "blocksmith";

    @NotNull
    @NonNull
    private List<String> authors = new ArrayList<>(Arrays.asList("Fulminazzo"));

    @Nullable
    private Object lastUpdate = null;

    private Applications applications = new Applications();

    public static final class Applications {

        /**
         * The database configuration.
         */
        @NotNull
        @NonNull
        private MyDatabaseConfig database;

        private Broker broker = new Broker();

        public MyDatabaseConfig getDatabase() {
            return database;
        }

        public void setDatabase(final MyDatabaseConfig database) {
            this.database = database;
        }

        public Broker getBroker() {
            return broker;
        }

        public void setBroker(final Broker broker) {
            this.broker = broker;
        }

        public static final class Broker {

            private String host = "localhost";

            private Integer port = 5672;

            public String getHost() {
                return host;
            }

            public void setHost(final String host) {
                this.host = host;
            }

            public Integer getPort() {
                return port;
            }

            public void setPort(final Integer port) {
                this.port = port;
            }

        }

    }

}
