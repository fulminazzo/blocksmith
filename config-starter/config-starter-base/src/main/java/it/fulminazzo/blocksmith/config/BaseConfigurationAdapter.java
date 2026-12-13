package it.fulminazzo.blocksmith.config;

import it.fulminazzo.blocksmith.util.MapUtils;
import it.fulminazzo.blocksmith.util.ResourceUtils;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

/**
 * A specialized adapter to load and store <b>Java beans</b>
 * representing configuration files in different language data formats.
 *
 * @see ConfigurationAdapter
 */
public interface BaseConfigurationAdapter {

    /**
     * Attempts to load the configuration from the given data.
     * The returned map will contain {@link CommentKey}s as keys
     * to represent the property names with their respective comments.
     * Comment lines will be split into multiple strings inside the key.
     * <br>
     * For example:
     * <pre>{@code
     * player:
     *   # The welcome message to
     *   # send to players when joining.
     *   join: 'Welcome back!'
     * }</pre>
     * will become:
     * <pre>{@code
     * {
     *     {"player", []}: {
     *         {"join", ["The welcome message to", "send to players when joining."]}: "Welcome back!"
     *     }
     * }
     * }</pre>
     * <br>
     * <b>WARNING</b>: only works if the language format supports comments.
     * If comments are not supported, the {@link CommentKey} will always have empty comments.
     *
     * @param data the raw data
     * @return the load configuration with comments
     */
    default @NotNull Map<@NotNull CommentKey, @Nullable Object> loadWithComments(final @NotNull String data)
            throws IOException {
        return loadWithComments(new ByteArrayInputStream(data.getBytes(StandardCharsets.UTF_8)));
    }

    /**
     * Attempts to load the configuration from the given data.
     * The returned map will contain {@link CommentKey}s as keys
     * to represent the property names with their respective comments.
     * Comment lines will be split into multiple strings inside the key.
     * <br>
     * For example:
     * <pre>{@code
     * player:
     *   # The welcome message to
     *   # send to players when joining.
     *   join: 'Welcome back!'
     * }</pre>
     * will become:
     * <pre>{@code
     * {
     *     {"player", []}: {
     *         {
     *           "join",
     *           ["The welcome message to", "send to players when joining."]
     *         }: "Welcome back!"
     *     }
     * }
     * }</pre>
     * <br>
     * <b>WARNING</b>: only works if the language format supports comments.
     * If comments are not supported, the {@link CommentKey} will always have empty comments.
     *
     * @param file the file
     * @return the load configuration with comments
     */
    default @NotNull Map<@NotNull CommentKey, @Nullable Object> loadWithComments(final @NotNull File file)
            throws IOException {
        try (InputStream inputStream = new FileInputStream(file)) {
            return loadWithComments(inputStream);
        }
    }

    /**
     * Attempts to load the configuration from the given data.
     * The returned map will contain {@link CommentKey}s as keys
     * to represent the property names with their respective comments.
     * Comment lines will be split into multiple strings inside the key.
     * <br>
     * For example:
     * <pre>{@code
     * player:
     *   # The welcome message to
     *   # send to players when joining.
     *   join: 'Welcome back!'
     * }</pre>
     * will become:
     * <pre>{@code
     * {
     *     {"player", []}: {
     *         {
     *           "join",
     *           ["The welcome message to", "send to players when joining."]
     *         }: "Welcome back!"
     *     }
     * }
     * }</pre>
     * <br>
     * <b>WARNING</b>: only works if the language format supports comments.
     * If comments are not supported, the {@link CommentKey} will always have empty comments.
     *
     * @param stream the stream of data to load from
     * @return the load configuration with comments
     */
    default @NotNull Map<@NotNull CommentKey, @Nullable Object> loadWithComments(final @NotNull InputStream stream)
            throws IOException {
        return loadWithComments(new InputStreamReader(stream, StandardCharsets.UTF_8));
    }

    /**
     * Attempts to load the configuration from the given data.
     * The returned map will contain {@link CommentKey}s as keys
     * to represent the property names with their respective comments.
     * Comment lines will be split into multiple strings inside the key.
     * <br>
     * For example:
     * <pre>{@code
     * player:
     *   # The welcome message to
     *   # send to players when joining.
     *   join: 'Welcome back!'
     * }</pre>
     * will become:
     * <pre>{@code
     * {
     *     {"player", []}: {
     *         {
     *           "join",
     *           ["The welcome message to", "send to players when joining."]
     *         }: "Welcome back!"
     *     }
     * }
     * }</pre>
     * <br>
     * <b>WARNING</b>: only works if the language format supports comments.
     * If comments are not supported, the {@link CommentKey} will always have empty comments.
     *
     * @param reader the reader to read data from
     * @return the load configuration with comments
     */
    @SuppressWarnings("unchecked")
    default @NotNull Map<@NotNull CommentKey, @Nullable Object> loadWithComments(final @NotNull Reader reader)
            throws IOException {
        String content = readAll(reader);
        Map<String, Object> data = load(content, Map.class);
        Map<String, Object> comments = MapUtils.unflatten(loadComments(content));
        return ConfigUtils.mergeDataMaps(data, comments);
    }

    /**
     * Loads all the comments from the data.
     * The comments will be grouped by the key they belong to.
     * If a key has no comment, it will not be present in the map.
     * Nested keys will be put in dot notation and will follow Java naming conventions
     * (if a key is in kebab-case, it will be converted to camelCase).
     * For example:
     * <pre>{@code
     * player:
     *   # The welcome message
     *   join: 'Welcome back!'
     * }</pre>
     * will become:
     * <pre>{@code
     * {
     *     "player.join": "The welcome message"
     * }
     * }</pre>
     * <br>
     * <b>WARNING</b>: only works if the language format supports comments.
     * If comments are not supported, an empty map will be returned.
     *
     * @param data the raw data
     * @return the comments
     */
    default @NotNull Map<@NotNull String, @NotNull List<@NotNull String>> loadComments(final @NotNull String data)
            throws IOException {
        return loadComments(new StringReader(data));
    }

    /**
     * Loads all the comments from the data.
     * The comments will be grouped by the key they belong to.
     * If a key has no comment, it will not be present in the map.
     * Nested keys will be put in dot notation and will follow Java naming conventions
     * (if a key is in kebab-case, it will be converted to camelCase).
     * For example:
     * <pre>{@code
     * player:
     *   # The welcome message
     *   join: 'Welcome back!'
     * }</pre>
     * will become:
     * <pre>{@code
     * {
     *     "player.join": "The welcome message"
     * }
     * }</pre>
     * <br>
     * <b>WARNING</b>: only works if the language format supports comments.
     * If comments are not supported, an empty map will be returned.
     *
     * @param file the file
     * @return the comments
     */
    default @NotNull Map<@NotNull String, @NotNull List<@NotNull String>> loadComments(final @NotNull File file)
            throws IOException {
        try (InputStream inputStream = new FileInputStream(file)) {
            return loadComments(inputStream);
        }
    }

    /**
     * Loads all the comments from the data.
     * The comments will be grouped by the key they belong to.
     * If a key has no comment, it will not be present in the map.
     * Nested keys will be put in dot notation and will follow Java naming conventions
     * (if a key is in kebab-case, it will be converted to camelCase).
     * For example:
     * <pre>{@code
     * player:
     *   # The welcome message
     *   join: 'Welcome back!'
     * }</pre>
     * will become:
     * <pre>{@code
     * {
     *     "player.join": "The welcome message"
     * }
     * }</pre>
     * <br>
     * <b>WARNING</b>: only works if the language format supports comments.
     * If comments are not supported, an empty map will be returned.
     *
     * @param stream the stream of data to load from
     * @return the comments
     */
    default @NotNull Map<@NotNull String, @NotNull List<@NotNull String>> loadComments(
            final @NotNull InputStream stream
    ) throws IOException {
        return loadComments(new InputStreamReader(stream, StandardCharsets.UTF_8));
    }

    /**
     * Loads all the comments from the data.
     * The comments will be grouped by the key they belong to.
     * If a key has no comment, it will not be present in the map.
     * Nested keys will be put in dot notation and will follow Java naming conventions
     * (if a key is in kebab-case, it will be converted to camelCase).
     * For example:
     * <pre>{@code
     * player:
     *   # The welcome message
     *   join: 'Welcome back!'
     * }</pre>
     * will become:
     * <pre>{@code
     * {
     *     "player.join": "The welcome message"
     * }
     * }</pre>
     * <br>
     * <b>WARNING</b>: only works if the language format supports comments.
     * If comments are not supported, an empty map will be returned.
     *
     * @param reader the reader of data to load from
     * @return the comments
     */
    @NotNull Map<@NotNull String, @NotNull List<@NotNull String>> loadComments(
            final @NotNull Reader reader
    ) throws IOException;

    /**
     * Attempts to load the configuration to the specified type.
     * <br>
     * <b>WARNING:</b> requires the class to have a <b>no argument constructor</b>.
     *
     * @param <T>  the type of the configuration
     * @param data the raw data
     * @param type the class of the configuration
     * @return the loaded configuration
     * @throws IOException in case of any errors
     */
    <T> @NotNull T load(final @NotNull String data, final @NotNull Class<T> type) throws IOException;

    /**
     * Attempts to load the configuration file to the specified type.
     * <br>
     * <b>WARNING:</b> requires the class to have a <b>no argument constructor</b>.
     *
     * @param <T>  the type of the configuration
     * @param file the file
     * @param type the class of the configuration
     * @return the loaded configuration
     * @throws IOException in case of any errors
     */
    <T> @NotNull T load(final @NotNull File file, final @NotNull Class<T> type) throws IOException;

    /**
     * Attempts to load the configuration to the specified type.
     * <br>
     * <b>WARNING:</b> requires the class to have a <b>no argument constructor</b>.
     *
     * @param <T>    the type of the configuration
     * @param stream the stream of data to load from
     * @param type   the class of the configuration
     * @return the loaded configuration
     * @throws IOException in case of any errors
     */
    default <T> @NotNull T load(final @NotNull InputStream stream, final @NotNull Class<T> type) throws IOException {
        return load(new InputStreamReader(stream, StandardCharsets.UTF_8), type);
    }

    /**
     * Attempts to load the configuration to the specified type from the given reader.
     * <br>
     * <b>WARNING:</b> requires the class to have a <b>no argument constructor</b>.
     *
     * @param <T>    the type of the configuration
     * @param reader the reader to read data from
     * @param type   the class of the configuration
     * @return the loaded configuration
     * @throws IOException in case of any errors
     */
    <T> @NotNull T load(final @NotNull Reader reader, final @NotNull Class<T> type) throws IOException;

    /**
     * Attempts to load the configuration to the specified type from a resource of the current classloader.
     * <br>
     * <b>WARNING:</b> requires the class to have a <b>no argument constructor</b>.
     *
     * @param <T>      the type of the configuration
     * @param resource the resource name
     * @param type     the class of the configuration
     * @return the loaded configuration
     * @throws IOException in case of any errors
     */
    default <T> @NotNull T loadFromResource(final @NotNull String resource, final @NotNull Class<T> type)
            throws IOException {
        return load(ResourceUtils.getResource(BaseConfigurationAdapter.class.getClassLoader(), resource), type);
    }

    /**
     * Serializes the given configuration to the format of this adapter.
     *
     * @param <T>           the type of the configuration
     * @param configuration the configuration
     * @return the @ not null string
     * @throws IOException in case of any errors
     */
    <T> @NotNull String serialize(final @NotNull T configuration) throws IOException;

    /**
     * Stores the given configuration to a file.
     *
     * @param <T>           the type of the configuration
     * @param file          the file
     * @param configuration the configuration
     * @throws IOException in case of any errors
     */
    <T> void store(final @NotNull File file, final @NotNull T configuration) throws IOException;

    /**
     * Stores the given configuration to a general output stream.
     *
     * @param <T>           the type of the configuration
     * @param stream        the stream of data to store to
     * @param configuration the configuration
     * @throws IOException in case of any errors
     */
    default <T> void store(final @NotNull OutputStream stream, final @NotNull T configuration) throws IOException {
        store(new OutputStreamWriter(stream, StandardCharsets.UTF_8), configuration);
    }

    /**
     * Stores the given configuration to a general writer.
     *
     * @param <T>           the type of the configuration
     * @param writer        the writer to write data into
     * @param configuration the configuration
     * @throws IOException in case of any errors
     */
    <T> void store(final @NotNull Writer writer, final @NotNull T configuration) throws IOException;

    /**
     * Tries to find the specified resource in the directory.
     * If it was found, it will be loaded.
     * If it was not found, will look up the current classloader for the resource
     * and extract it to the directory before loading it.
     *
     * @param <T>       the type of the configuration
     * @param resource  the resource name
     * @param directory the directory to look for the configuration
     * @param type      the class of the configuration
     * @return the loaded configuration
     * @throws IOException in case of any errors
     */
    default <T> @NotNull T extractAndLoad(
            final @NotNull String resource,
            final @NotNull File directory,
            final @NotNull Class<T> type
    ) throws IOException {
        File file = ResourceUtils.extractIfAbsent(BaseConfigurationAdapter.class.getClassLoader(), resource, directory);
        return load(file, type);
    }

    private static String readAll(final @NotNull Reader reader) throws IOException {
        StringWriter writer = new StringWriter();
        reader.transferTo(writer);
        return writer.toString();
    }

}
