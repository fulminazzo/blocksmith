package it.fulminazzo.blocksmith.application;

import it.fulminazzo.blocksmith.config.ConfigurationAdapter;
import it.fulminazzo.blocksmith.config.ConfigurationFormat;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.nio.file.Paths;
import javax.annotation.processing.Filer;
import javax.tools.FileObject;
import javax.tools.StandardLocation;

public abstract class PluginGenerator {
    private final @NotNull Logger logger = LoggerFactory.getLogger(getClass());

    private final @NotNull PluginMetadata pluginMetadata;
    private final @NotNull Filer filer;

    /**
     * Instantiates a new Plugin generator.
     *
     * @param applicationMetadata the application metadata
     * @param filer               the filer to handle resource operations with
     */
    protected PluginGenerator(
            final @NotNull ApplicationMetadata applicationMetadata,
            final @NotNull Filer filer
    ) {
        this.pluginMetadata = applicationToPluginMetadata(applicationMetadata);
        this.filer = filer;
    }

    /**
     * Converts the given application metadata to plugin metadata.
     *
     * @param applicationMetadata the application metadata
     * @return the plugin metadata
     */
    protected abstract @NotNull PluginMetadata applicationToPluginMetadata(
            final @NotNull ApplicationMetadata applicationMetadata
    );

    /**
     * Gets the name of the descriptor file used to describe the plugin.
     * <br>
     * <b>WARNING</b>: the name <b>does not</b> include the file extension.
     *
     * @return the descriptor file name
     */
    protected abstract @NotNull String descriptorFileName();

    /**
     * Gets the format of the descriptor file used to describe the plugin.
     *
     * @return the descriptor file format
     */
    protected abstract @NotNull ConfigurationFormat descriptorFileFormat();

    /**
     * Creates a new descriptor file in the given filer.
     *
     * @throws IOException in case any I/O error occurs
     */
    void writeDescriptorFile() throws IOException {
        ConfigurationFormat fileFormat = descriptorFileFormat();
        ConfigurationAdapter adapter = ConfigurationAdapter.newAdapter(
                logger,
                fileFormat
        );
        FileObject resource = filer.createResource(
                StandardLocation.CLASS_OUTPUT,
                "",
                descriptorFileName() + "." + fileFormat.getFileExtension()
        );
        File file = Paths.get(resource.toUri()).toFile();
        adapter.store(file, pluginMetadata);
    }

}
