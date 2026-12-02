package it.fulminazzo.blocksmith.application;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import lombok.Value;
import org.jetbrains.annotations.NotNull;

/**
 * Mock configuration for testing purposes.
 */
@Value
public class MockConfig {
    @NotNull MockSection section = new MockSection();

    /**
     * Mock configuration section for testing purposes.
     */
    @Value
    public static class MockSection {
        @NotNull ServerConfig server = new ServerConfig();

    }

    /**
     * Mock server configuration for testing purposes.
     */
    @Value
    public static class ServerConfig {
        @SuppressFBWarnings("SS_SHOULD_BE_STATIC")
        @NotNull String ip = "127.0.0.1";

    }

}
