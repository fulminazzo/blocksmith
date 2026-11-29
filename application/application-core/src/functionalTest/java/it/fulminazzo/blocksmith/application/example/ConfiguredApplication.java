package it.fulminazzo.blocksmith.application.example;

import it.fulminazzo.blocksmith.application.BlocksmithApplication;
import lombok.Getter;
import org.jetbrains.annotations.Nullable;

/**
 * Represents a blocksmith application with a configuration field.
 */
public abstract class ConfiguredApplication extends BlocksmithApplication {

    @Getter
    @ConfigAnnotation
    private @Nullable Config config;

}
