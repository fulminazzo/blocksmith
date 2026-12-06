package it.fulminazzo.blocksmith.application.plugin;

import it.fulminazzo.blocksmith.application.*;
import it.fulminazzo.blocksmith.config.ConfigurationAdapter;
import it.fulminazzo.blocksmith.config.ConfigurationFormat;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.io.Writer;
import java.nio.file.Paths;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import javax.annotation.processing.Filer;
import javax.annotation.processing.FilerException;
import javax.lang.model.element.Element;
import javax.tools.FileObject;
import javax.tools.JavaFileObject;
import javax.tools.StandardLocation;

/**
 * Generates the plugin descriptor file and the required main class for the implementing platform.
 */
public abstract class PluginGenerator {
    protected final @NotNull ApplicationMetadata applicationMetadata;

    private final @NotNull Logger logger = LoggerFactory.getLogger(getClass());

    private final @NotNull Element originatingElement;
    private final @NotNull Filer filer;

    /**
     * Instantiates a new Plugin generator.
     *
     * @param applicationMetadata the application metadata
     * @param originatingElement  the element that originated this generation
     * @param filer               the filer to handle resource operations with
     */
    protected PluginGenerator(
            final @NotNull ApplicationMetadata applicationMetadata,
            final @NotNull Element originatingElement,
            final @NotNull Filer filer
    ) {
        this.applicationMetadata = applicationMetadata;
        this.originatingElement = originatingElement;
        this.filer = filer;
    }

    /**
     * Converts the given application metadata to plugin metadata.
     *
     * @param applicationMetadata the application metadata
     * @param mainClass           the main class
     * @return the plugin metadata
     */
    protected abstract @NotNull PluginMetadata applicationToPluginMetadata(
            final @NotNull ApplicationMetadata applicationMetadata,
            final @NotNull JavaClass mainClass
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
     * Returns the name of this generator.
     * <br>
     * This is supposed to be the same name as the platform it targets,
     * as well as the prefix used by the corresponding
     * {@code BlocksmithApplication} implementation.
     *
     * @return the name of the generator
     */
    protected abstract @NotNull String getName();

    /**
     * Generates the plugin required files.
     *
     * @throws IOException in case any I/O error occurs
     */
    public void generateFiles() throws IOException {
        writeDescriptorFile();
        writePlatformMainClass();
    }

    /**
     * Returns all the code used in the main class constructor.
     *
     * @return the code
     */
    protected @NotNull String initializeMainClass() {
        final JavaClass delegateApplication = JavaClass.fromString(IDelegateApplication.class.getName());
        final JavaClass platformApplication = getPlatformApplicationClass();
        final JavaClass pluginClass = getPlatformMainClass();
        final JavaClass mainClass = applicationMetadata.getMainClass().impl();

        return String.format(
                "public %1$s() {%n"
                        + "\tsuper(new %2$s());%n"
                        + "\t%3$s application = (%3$s) super.getApplication();%n"
                        + "\tapplication.setDelegate(new %4$s(this));%n"
                        + "}%n",
                pluginClass.getClassName(),
                mainClass.getClassName(),
                delegateApplication.getClassName(),
                platformApplication.getClassName()
        );
    }

    /**
     * Gets additional imports to attach to the generated class.
     *
     * @return the imports
     */
    protected @NotNull List<Object> additionalImports() {
        return Collections.emptyList();
    }

    /**
     * Gets the platform application class.
     * <br>
     * This refers to a class provided by the platform of interested useful for delegation.
     *
     * @return the platform application class
     */
    protected @NotNull JavaClass getPlatformApplicationClass() {
        JavaClass baseClass = JavaClass.fromString(Application.class.getName());
        return new JavaClass(
                baseClass.getPackagePath() + "." + getName().toLowerCase(Locale.ROOT),
                getName() + baseClass.getClassName()
        );
    }

    /**
     * Gets the main class of the final plugin.
     * <br>
     * This is different from the actual application main class,
     * as it is targeted by the plugin descriptor file for the startup and shutdown logics.
     *
     * @return the main class
     */
    protected @NotNull JavaClass getPlatformMainClass() {
        JavaClass mainClass = applicationMetadata.getMainClass();
        return new JavaClass(
                mainClass.getPackagePath(),
                getName() + mainClass.getClassName()
        );
    }

    /**
     * Creates the main class for the platform that will be targeted by the plugin descriptor file.
     *
     * @throws IOException in case any I/O error occurs
     */
    void writePlatformMainClass() throws IOException {
        final JavaClass delegateApplication = JavaClass.fromString(IDelegateApplication.class.getName());
        final JavaClass platformBlocksmithApplication = getPlatformBlocksmithApplicationClass();
        final JavaClass platformApplication = getPlatformApplicationClass();
        final JavaClass pluginClass = getPlatformMainClass();
        final JavaClass mainClass = applicationMetadata.getMainClass().impl();

        JavaFileObject file;
        try {
            file = filer.createSourceFile(pluginClass.toString(), originatingElement);
        } catch (FilerException e) {
            // Already created or user-provided, skip
            return;
        }
        try (Writer writer = file.openWriter()) {
            writer.write(String.format(
                    "package %1$s;%n"
                            + "%n"
                            + "import %2$s;%n"
                            + "import %3$s;%n"
                            + "import %4$s;%n"
                            + "import %5$s;%n"
                            + "%n",
                    pluginClass.getPackagePath(),
                    platformBlocksmithApplication,
                    mainClass,
                    delegateApplication,
                    platformApplication
            ));
            @NotNull List<Object> additionalImports = additionalImports();
            if (!additionalImports.isEmpty()) {
                for (Object i : additionalImports) writer.write(String.format("import %s;%n", i));
                writer.write("\n");
            }
            writer.write(String.format(
                    "public class %s extends %s {%n%n",
                    pluginClass.getClassName(),
                    platformBlocksmithApplication.getClassName()
            ));
            String[] constructorCode = initializeMainClass().split("\n");
            for (String code : constructorCode)
                writer.write(String.format("\t%s%n", code));
            writer.write("\n}\n");
        }
    }

    /**
     * Creates a new descriptor file in the given filer.
     *
     * @throws IOException in case any I/O error occurs
     */
    void writeDescriptorFile() throws IOException {
        PluginMetadata pluginMetadata = applicationToPluginMetadata(applicationMetadata, getPlatformMainClass());

        ConfigurationFormat fileFormat = descriptorFileFormat();
        ConfigurationAdapter adapter = ConfigurationAdapter.newAdapter(
                logger,
                fileFormat
        );
        try {
            FileObject resource = filer.createResource(
                    StandardLocation.CLASS_OUTPUT,
                    "",
                    descriptorFileName() + "." + fileFormat.getFileExtension(),
                    originatingElement
            );
            File file = Paths.get(resource.toUri()).toFile();
            adapter.store(file, pluginMetadata);
        } catch (FilerException e) {
            // Already created or user-provided, skip
        }
    }

    private @NotNull JavaClass getPlatformBlocksmithApplicationClass() {
        JavaClass baseClass = JavaClass.fromString(BlocksmithApplication.class.getName());
        return new JavaClass(
                baseClass.getPackagePath() + "." + getName().toLowerCase(Locale.ROOT),
                getName() + baseClass.getClassName()
        );
    }

}
