package it.fulminazzo.blocksmith.application.plugin;

import lombok.Builder;
import lombok.Value;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Set;

/**
 * Holds metadata about an application.
 */
@Value
@Builder
public class ApplicationMetadata {

    @NotNull String name;

    @NotNull String version;

    @Nullable String description;

    @NotNull Set<String> authors;

    @NotNull JavaClass mainClass;

    @Nullable String website;

    @NotNull Set<String> dependencies;

    @NotNull Set<String> optionalDependencies;

}
