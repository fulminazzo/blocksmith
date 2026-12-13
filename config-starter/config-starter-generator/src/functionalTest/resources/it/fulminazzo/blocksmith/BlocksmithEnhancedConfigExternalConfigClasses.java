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

        private MyBrokerConfig broker;

    }

}
