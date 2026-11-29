package it.fulminazzo.blocksmith.application.example;

import lombok.Data;
import org.jetbrains.annotations.Nullable;

/**
 * Mock class representing a database connection.
 */
@Data
public final class Database {
    private @Nullable String ip;

    /**
     * Sets the ip of the connection.
     *
     * @param ip the ip
     */
    public void setIp(final @Nullable String ip) {
        if (ip != null && !ip.contains("."))
            throw new IllegalArgumentException("Invalid IP address");
        this.ip = ip;
    }

    /**
     * Checks if the database is connected.
     *
     * @return {@code true} if the database is connected, {@code false} otherwise
     */
    public boolean isConnected() {
        return ip != null;
    }

}
