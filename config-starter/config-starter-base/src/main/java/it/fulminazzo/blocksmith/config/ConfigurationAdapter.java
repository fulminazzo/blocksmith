package it.fulminazzo.blocksmith.config;

import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;

import java.io.File;
import java.io.IOException;

/**
 * A special adapter to handle serialization of configuration data into <b>Java objects</b>.
 * <br>
 * The adapter supports various configuration formats to easily change from a language data format
 * to another without creating a new adapter.
 * <br>
 * Supports validation thanks to the {@code validation-starter} module.
 * It also supports <b>injected comments</b> thanks to the {@link Comment} annotation.
 * <br>
 * For example:
 * <pre>{@code
 * public class Configuration {
 *
 *     @Comment({
 *             "The IP address of the server to connect to.",
 *             "Must be a valid IPv4 address."
 *     })
 *     @IPv4(exceptionMessage = "Invalid IPv4 address specified for 'ip'")
 *     public String ip = "127.0.0.1";
 *
 *     @Comment("The port on which the server is listening.")
 *     @Port(exceptionMessage = "Invalid port specified for 'port'")
 *     public int port = 25565;
 *
 * }
 * }</pre>
 * In this scenario, if {@code ip} or {@code port} is invalid,
 * the specified message will be <b>logged</b> and the <b>default value</b> will be used instead.
 * <br>
 * It is also possible to handle <b>migrations</b> with a {@link ConfigVersion} object.
 *
 * @see ConfigurationFormat
 * @see BaseConfigurationAdapter
 * @see ConfigVersion
 */
public interface ConfigurationAdapter extends BaseConfigurationAdapter {

    /**
     * Attempts to load the configuration file to the specified type.
     * <br>
     * <b>WARNING:</b> requires the class to have a <b>no arguments constructor</b>.
     *
     * @param <T>             the type of the configuration
     * @param parentDirectory the directory where the file is contained
     * @param fileName        the name of the file (without the extension.
     *                        The current {@link ConfigurationFormat} will be used to determine it)
     * @param type            the class of the configuration
     * @return the loaded configuration
     * @throws IOException in case of any errors
     */
    <T> @NotNull T load(
            final @NotNull File parentDirectory,
            final @NotNull String fileName,
            final @NotNull Class<T> type
    ) throws IOException;

    /**
     * Stores the given configuration to file.
     *
     * @param <T>             the type of the configuration
     * @param parentDirectory the directory where the file is contained
     * @param fileName        the name of the file (without the extension.
     *                        The current {@link ConfigurationFormat} will be used to determine it)
     * @param configuration   the configuration
     * @throws IOException in case of any errors
     */
    <T> void store(
            final @NotNull File parentDirectory,
            final @NotNull String fileName,
            final @NotNull T configuration
    ) throws IOException;

    /**
     * Updates the format for this configuration adapter.
     *
     * @param format the format
     * @return this configuration adapter
     */
    @NotNull ConfigurationAdapter setFormat(final @NotNull ConfigurationFormat format);

    /**
     * Instantiates a new Configuration adapter.
     *
     * @param logger the logger
     * @param format the format
     * @return the configuration adapter
     */
    static @NotNull ConfigurationAdapter newAdapter(
            final @NotNull Logger logger,
            final @NotNull ConfigurationFormat format
    ) {
        return new DelegateConfigurationAdapter(logger).setFormat(format);
    }

}
