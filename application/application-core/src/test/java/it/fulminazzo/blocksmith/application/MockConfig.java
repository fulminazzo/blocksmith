package it.fulminazzo.blocksmith.application;

import lombok.Value;
import org.jetbrains.annotations.NotNull;

@Value
class MockConfig {
    @NotNull MockSection section = new MockSection();

    @Value
    static class MockSection {
        @NotNull ServerConfig server = new ServerConfig();

    }

    @Value
    static class ServerConfig {
        @NotNull String ip = "127.0.0.1";

    }

}
