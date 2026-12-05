package it.fulminazzo.blocksmith.application.platform;

import it.fulminazzo.blocksmith.application.plugin.ApplicationMetadata;
import it.fulminazzo.blocksmith.application.plugin.JavaClass;
import it.fulminazzo.blocksmith.application.plugin.PluginGenerator;
import it.fulminazzo.blocksmith.application.plugin.PluginMetadata;
import it.fulminazzo.blocksmith.config.ConfigurationFormat;
import org.jetbrains.annotations.NotNull;

import javax.annotation.processing.Filer;
import javax.lang.model.element.Element;

/**
 * Mock plugin generator class for testing purposes.
 */
public final class PlatformPluginGenerator extends PluginGenerator {

    /**
     * Instantiates a new Plugin generator.
     *
     * @param applicationMetadata the application metadata
     * @param originatingElement  the element that originated this generation
     * @param filer               the filer to handle resource operations with
     */
    public PlatformPluginGenerator(
            final @NotNull ApplicationMetadata applicationMetadata,
            final @NotNull Element originatingElement,
            final @NotNull Filer filer
    ) {
        super(applicationMetadata, originatingElement, filer);
    }

    @Override
    protected @NotNull PluginMetadata applicationToPluginMetadata(
            final @NotNull ApplicationMetadata applicationMetadata,
            final @NotNull JavaClass mainClass
    ) {
        return new PlatformPluginMetadata(applicationMetadata.getName(), mainClass.toString());
    }

    @Override
    protected @NotNull String descriptorFileName() {
        return "platform-plugin";
    }

    @Override
    protected @NotNull ConfigurationFormat descriptorFileFormat() {
        return ConfigurationFormat.JSON;
    }

    @Override
    protected @NotNull String getName() {
        return "Platform";
    }

}
