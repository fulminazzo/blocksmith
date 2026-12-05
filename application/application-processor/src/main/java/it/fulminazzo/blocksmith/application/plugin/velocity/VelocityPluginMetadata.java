package it.fulminazzo.blocksmith.application.plugin.velocity;

import it.fulminazzo.blocksmith.application.plugin.ApplicationMetadata;
import it.fulminazzo.blocksmith.application.plugin.PluginMetadata;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.RequiredArgsConstructor;
import lombok.Value;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Holds metadata about a Velocity plugin.
 */
@Value
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
@Builder
public class VelocityPluginMetadata implements PluginMetadata {

    @NotNull String id;

    @NotNull String name;

    @NotNull String main;

    @Nullable String version;

    @Nullable String description;

    @NotNull Set<String> authors;

    @Nullable String url;

    @NotNull Set<VelocityDependency> dependencies;

    /**
     * Creates a new BungeePluginMetadata from the given ApplicationMetadata.
     *
     * @param applicationMetadata the application metadata
     * @param mainClass           the plugin main class
     * @return the Bungeecord plugin metadata
     */
    public static @NotNull VelocityPluginMetadata create(
            final @NotNull ApplicationMetadata applicationMetadata,
            final @NotNull String mainClass
    ) {
        return VelocityPluginMetadata.builder()
                .id(applicationMetadata.getName().toLowerCase(Locale.ROOT))
                .name(applicationMetadata.getName())
                .main(mainClass)
                .version(applicationMetadata.getVersion())
                .description(applicationMetadata.getDescription())
                .authors(applicationMetadata.getAuthors())
                .url(applicationMetadata.getWebsite())
                .dependencies(Stream.concat(
                        applicationMetadata.getDependencies().stream().map(d -> new VelocityDependency(d, false)),
                        applicationMetadata.getOptionalDependencies().stream().map(d -> new VelocityDependency(d, true))
                ).collect(Collectors.toSet()))
                .build();
    }

    /**
     * Represents a dependency of a Velocity plugin.
     */
    @Value
    @RequiredArgsConstructor(access = AccessLevel.PRIVATE)
    public static class VelocityDependency {
        @NotNull String name;
        boolean optional;

    }

}
