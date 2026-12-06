package it.fulminazzo.blocksmith.application.plugin.velocity;

import it.fulminazzo.blocksmith.application.ApplicationMetadata;
import it.fulminazzo.blocksmith.application.IDelegateApplication;
import it.fulminazzo.blocksmith.application.JavaClass;
import it.fulminazzo.blocksmith.application.plugin.PluginGenerator;
import it.fulminazzo.blocksmith.application.plugin.PluginMetadata;
import it.fulminazzo.blocksmith.config.ConfigurationFormat;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;

import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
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
    protected @NotNull String initializeMainClass() {
        final JavaClass delegateApplication = JavaClass.fromString(IDelegateApplication.class.getName());
        final JavaClass platformApplication = getPlatformApplicationClass();
        final JavaClass pluginClass = getPlatformMainClass();
        final JavaClass mainClass = applicationMetadata.getMainClass().impl();

        return String.format(
                "@Inject%n"
                        + "public %1$s(%n"
                        + "\tProxyServer server,%n"
                        + "\tLogger logger,%n"
                        + "\t@DataDirectory Path dataDirectory%n"
                        + ") {%n"
                        + "\tsuper(new %2$s(), server, logger, dataDirectory);%n"
                        + "\t%3$s application = (%3$s) super.getApplication();%n"
                        + "\tapplication.setDelegate(new %4$s(\"%5$s\", \"%6$s\", this));%n"
                        + "}%n",
                pluginClass.getClassName(),
                mainClass.getClassName(),
                delegateApplication.getClassName(),
                platformApplication.getClassName(),
                applicationMetadata.getName(),
                applicationMetadata.getVersion()
        );
    }

    @Override
    protected @NotNull List<Object> additionalImports() {
        return Arrays.asList(
                "com.google.inject.Inject",
                "com.velocitypowered.api.plugin.annotation.DataDirectory",
                "com.velocitypowered.api.proxy.ProxyServer",
                Path.class.getName(),
                Logger.class.getName()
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
