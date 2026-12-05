package it.fulminazzo.blocksmith.application.plugin.bungee;

import it.fulminazzo.blocksmith.application.plugin.ApplicationMetadata;
import it.fulminazzo.blocksmith.application.plugin.PluginMetadata;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.RequiredArgsConstructor;
import lombok.Value;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Set;

/**
 * Holds metadata about a Bungeecord plugin.
 */
@Value
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
@Builder
public class BungeePluginMetadata implements PluginMetadata {

    @NotNull String name;

    @NotNull String version;

    @NotNull String main;

    @Nullable String description;

    @Nullable String author;

    @NotNull Set<String> depends;

    @NotNull Set<String> softdepends;

    /**
     * Creates a new BungeePluginMetadata from the given ApplicationMetadata.
     *
     * @param applicationMetadata the application metadata
     * @param mainClass           the plugin main class
     * @return the Bungeecord plugin metadata
     */
    public static @NotNull BungeePluginMetadata create(
            final @NotNull ApplicationMetadata applicationMetadata,
            final @NotNull String mainClass
    ) {
        return BungeePluginMetadata.builder()
                .name(applicationMetadata.getName())
                .version(applicationMetadata.getVersion())
                .main(mainClass)
                .description(applicationMetadata.getDescription())
                .author(applicationMetadata.getAuthors().stream().findFirst().orElse(null))
                .depends(applicationMetadata.getDependencies())
                .softdepends(applicationMetadata.getOptionalDependencies())
                .build();
    }

}
