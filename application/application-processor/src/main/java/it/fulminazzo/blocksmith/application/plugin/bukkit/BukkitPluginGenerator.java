package it.fulminazzo.blocksmith.application.plugin.bukkit;

import it.fulminazzo.blocksmith.application.plugin.ApplicationMetadata;
import it.fulminazzo.blocksmith.application.plugin.JavaClass;
import it.fulminazzo.blocksmith.application.plugin.PluginGenerator;
import it.fulminazzo.blocksmith.application.plugin.PluginMetadata;
import it.fulminazzo.blocksmith.config.ConfigurationFormat;
import org.jetbrains.annotations.NotNull;

import javax.annotation.processing.Filer;
import javax.lang.model.element.Element;

/**
 * Plugin generator for Bukkit.
 *
 * @see PluginGenerator
 */
public final class BukkitPluginGenerator extends PluginGenerator {
    private final boolean foliaSupported;

    /**
     * Instantiates a new Bukkit plugin generator.
     *
     * @param applicationMetadata the application metadata
     * @param originatingElement  the element that originated this generation
     * @param filer               the filer to handle resource operations with
     * @param foliaSupported      whether the plugin supports Folia
     */
    public BukkitPluginGenerator(
            final @NotNull ApplicationMetadata applicationMetadata,
            final @NotNull Element originatingElement,
            final @NotNull Filer filer,
            final boolean foliaSupported
    ) {
        super(applicationMetadata, originatingElement, filer);
        this.foliaSupported = foliaSupported;
    }

    @Override
    protected @NotNull PluginMetadata applicationToPluginMetadata(
            @NotNull ApplicationMetadata applicationMetadata,
            @NotNull JavaClass mainClass
    ) {
        return BukkitPluginMetadata.create(applicationMetadata, mainClass.toString(), foliaSupported);
    }

    @Override
    protected @NotNull String descriptorFileName() {
        return "plugin";
    }

    @Override
    protected @NotNull ConfigurationFormat descriptorFileFormat() {
        return ConfigurationFormat.YAML;
    }

    @Override
    protected @NotNull String getName() {
        return "Bukkit";
    }

}
