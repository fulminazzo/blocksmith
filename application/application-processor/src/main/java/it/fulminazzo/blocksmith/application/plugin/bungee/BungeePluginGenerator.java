package it.fulminazzo.blocksmith.application.plugin.bungee;

import it.fulminazzo.blocksmith.application.plugin.ApplicationMetadata;
import it.fulminazzo.blocksmith.application.plugin.JavaClass;
import it.fulminazzo.blocksmith.application.plugin.PluginGenerator;
import it.fulminazzo.blocksmith.application.plugin.PluginMetadata;
import it.fulminazzo.blocksmith.config.ConfigurationFormat;
import org.jetbrains.annotations.NotNull;

import javax.annotation.processing.Filer;
import javax.lang.model.element.Element;

/**
 * Plugin generator for Bungeecord.
 *
 * @see PluginGenerator
 */
public final class BungeePluginGenerator extends PluginGenerator {

    /**
     * Instantiates a new Bungee plugin generator.
     *
     * @param applicationMetadata the application metadata
     * @param originatingElement  the element that originated this generation
     * @param filer               the filer to handle resource operations with
     */
    public BungeePluginGenerator(
            final @NotNull ApplicationMetadata applicationMetadata,
            final @NotNull Element originatingElement,
            final @NotNull Filer filer
    ) {
        super(applicationMetadata, originatingElement, filer);
    }

    @Override
    protected @NotNull PluginMetadata applicationToPluginMetadata(
            @NotNull ApplicationMetadata applicationMetadata,
            @NotNull JavaClass mainClass
    ) {
        return BungeePluginMetadata.create(applicationMetadata, mainClass.toString());
    }

    @Override
    protected @NotNull String descriptorFileName() {
        return "bungee";
    }

    @Override
    protected @NotNull ConfigurationFormat descriptorFileFormat() {
        return ConfigurationFormat.YAML;
    }

    @Override
    protected @NotNull String getName() {
        return "Bungee";
    }

}
