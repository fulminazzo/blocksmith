package it.fulminazzo.blocksmith.application.plugin.velocity;

import it.fulminazzo.blocksmith.application.plugin.ApplicationMetadata;
import it.fulminazzo.blocksmith.application.plugin.JavaClass;
import it.fulminazzo.blocksmith.application.plugin.PluginGenerator;
import it.fulminazzo.blocksmith.application.plugin.PluginMetadata;
import it.fulminazzo.blocksmith.config.ConfigurationFormat;
import org.jetbrains.annotations.NotNull;

import javax.annotation.processing.Filer;
import javax.lang.model.element.Element;

/**
 * Plugin generator for Velocity.
 *
 * @see PluginGenerator
 */
public final class VelocityPluginGenerator extends PluginGenerator {

    /**
     * Instantiates a new Velocity plugin generator.
     *
     * @param applicationMetadata the application metadata
     * @param originatingElement  the element that originated this generation
     * @param filer               the filer to handle resource operations with
     */
    public VelocityPluginGenerator(
            final @NotNull ApplicationMetadata applicationMetadata,
            final @NotNull Element originatingElement,
            final @NotNull Filer filer
    ) {
        super(applicationMetadata, originatingElement, filer);
    }

    @Override
    protected @NotNull String initializeDelegateApplication() {
        final JavaClass platformApplication = getPlatformApplicationClass();
        return String.format("new %1$s(\"%2$s\", \"%3$s\", this)",
                platformApplication.getClassName(),
                applicationMetadata.getName(),
                applicationMetadata.getVersion()
        );
    }

    @Override
    protected @NotNull PluginMetadata applicationToPluginMetadata(
            @NotNull ApplicationMetadata applicationMetadata,
            @NotNull JavaClass mainClass
    ) {
        return VelocityPluginMetadata.create(applicationMetadata, mainClass.toString());
    }

    @Override
    protected @NotNull String descriptorFileName() {
        return "velocity-plugin";
    }

    @Override
    protected @NotNull ConfigurationFormat descriptorFileFormat() {
        return ConfigurationFormat.JSON;
    }

    @Override
    protected @NotNull String getName() {
        return "Velocity";
    }

}
