package it.fulminazzo.blocksmith.application.plugin.bukkit;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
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
 * Holds metadata about a Bukkit plugin.
 */
@Value
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
@Builder
class BukkitPluginMetadata implements PluginMetadata {

    @NotNull String name;

    @NotNull String version;

    @NotNull String main;

    @Nullable String description;

    @NotNull Set<String> authors;

    @Nullable String website;

    @NotNull Set<String> depend;

    @NotNull Set<String> softdepend;

    // To leave compatibility extended for all Minecraft versions.
    @SuppressFBWarnings("SS_SHOULD_BE_STATIC")
    @NotNull String apiVersion = "1.13";

    boolean foliaSupported;

    /**
     * Creates a new BukkitPluginMetadata from the given ApplicationMetadata.
     *
     * @param applicationMetadata the application metadata
     * @param mainClass           the plugin main class
     * @param foliaSupported      whether the plugin is compatible with Folia
     * @return the Bukkit plugin metadata
     */
    public static @NotNull BukkitPluginMetadata create(
            final @NotNull ApplicationMetadata applicationMetadata,
            final @NotNull String mainClass,
            final boolean foliaSupported
    ) {
        return BukkitPluginMetadata.builder()
                .name(applicationMetadata.getName())
                .version(applicationMetadata.getVersion())
                .main(mainClass)
                .description(applicationMetadata.getDescription())
                .authors(applicationMetadata.getAuthors())
                .website(applicationMetadata.getWebsite())
                .depend(applicationMetadata.getDependencies())
                .softdepend(applicationMetadata.getOptionalDependencies())
                .foliaSupported(foliaSupported)
                .build();
    }

}
