package it.fulminazzo.blocksmith.application.example;

import org.jetbrains.annotations.NotNull;

/**
 * Mock class representing the configuration.
 */
public record Config(@NotNull DatabaseConfig database) {

    /**
     * Instantiates a new default Config.
     */
    public Config() {
        this(new DatabaseConfig());
    }

    /**
     * Mock class representing the database configuration.
     *
     * @param ip the ip of the database
     */
    public record DatabaseConfig(@NotNull String ip) {

        /**
         * Instantiates a new default Database config.
         */
        public DatabaseConfig() {
            this("127.0.0.1");
        }

    }

}
