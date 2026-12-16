package it.fulminazzo.blocksmith.application.platform;

import it.fulminazzo.blocksmith.application.plugin.PluginMetadata;
import org.jetbrains.annotations.NotNull;

/**
 * Mock plugin metadata class for testing purposes.
 *
 * @param main the main class
 */
public record PlatformPluginMetadata(@NotNull String name, @NotNull String main) implements PluginMetadata {

}
