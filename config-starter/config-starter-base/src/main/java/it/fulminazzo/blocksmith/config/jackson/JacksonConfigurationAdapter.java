package it.fulminazzo.blocksmith.config.jackson;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.PropertyNamingStrategy;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import it.fulminazzo.blocksmith.config.BaseConfigurationAdapter;
import it.fulminazzo.blocksmith.config.ConfigUtils;
import it.fulminazzo.blocksmith.config.ConfigVersion;
import it.fulminazzo.blocksmith.naming.CaseConverter;
import it.fulminazzo.blocksmith.naming.Convention;
import it.fulminazzo.blocksmith.util.MapUtils;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

import java.io.*;
import java.nio.file.Files;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * A special implementation of {@link BaseConfigurationAdapter}
 * that uses the <a href="https://github.com/FasterXML/jackson">jackson project</a>
 * for serialization and deserialization.
 * <br>
 * Custom implementations may use this adapter as a delegate for implementing
 * {@link it.fulminazzo.blocksmith.config.ConfigurationAdapter}s not provided by
 * this library.
 *
 * @see it.fulminazzo.blocksmith.config.ConfigurationAdapter
 */
@SuppressWarnings("unchecked")
public final class JacksonConfigurationAdapter implements BaseConfigurationAdapter {
    private final @NotNull SimpleDateFormat backupTimeFormat = new SimpleDateFormat("yyyy-MM-dd_HH-mm-ss.SSS");

    private final @NotNull ObjectMapper mapper;
    private final @NotNull Logger logger;

    /**
     * Instantiates a new Jackson configuration adapter.
     *
     * @param mapper                    the object mapper
     * @param logger                    the logger
     * @param commentPropertyWriterType the type of {@link CommentPropertyWriter} responsible for writing comments
     */
    public JacksonConfigurationAdapter(
            final @NotNull ObjectMapper mapper,
            final @NotNull Logger logger,
            final @Nullable Class<? extends CommentPropertyWriter> commentPropertyWriterType
    ) {
        this.mapper = JacksonUtils.setupMapper(mapper, logger, commentPropertyWriterType);
        this.logger = logger;
    }

    @Override
    public @NotNull Map<@NotNull String, @NotNull List<@NotNull String>> loadComments(
            final @NotNull Reader reader
    ) throws IOException {
        // JSON does not support comments
        return Collections.emptyMap();
    }

    @Override
    public <T> @NotNull T load(final @NotNull String data, final @NotNull Class<T> type) throws IOException {
        return load(new StringReader(data), type);
    }

    @SuppressFBWarnings("SIC_INNER_SHOULD_BE_STATIC_ANON")
    @Override
    public <T> @NotNull T load(final @NotNull File file, final @NotNull Class<T> type) throws IOException {
        JsonNode tree = mapper.readTree(file);
        if (tree.isObject()) {
            Map<String, Object> data = mapper.convertValue(tree, new TypeReference<>() {
            });
            @NotNull Optional<ConfigVersion> versionOpt = ConfigVersion.getVersion(type);
            if (versionOpt.isPresent()) {
                final ConfigVersion version = versionOpt.get();
                unapplyNamingStrategy(data, mapper.getPropertyNamingStrategy());
                data = MapUtils.flatten(data);

                Object rawVersion = data.get(ConfigVersion.PROPERTY_NAME);
                Double latest = version.getVersion();
                Double currentVersion = null;
                if (rawVersion != null)
                    try {
                        currentVersion = Double.parseDouble(rawVersion.toString());
                    } catch (NumberFormatException ignored) {
                        // could not parse version
                    }
                if (currentVersion == null) {
                    logger.warn("Invalid version '{}'. Expected a decimal number.", rawVersion);
                    logger.warn("Using latest version {}", latest);
                    currentVersion = latest;
                }

                if (!currentVersion.equals(latest)) {
                    logger.info("Migrating configuration '{}' from version {} to version {}",
                            file.getName(), currentVersion, latest
                    );

                    String tmp = file.getName();
                    String name = tmp.substring(0, tmp.lastIndexOf('.'));
                    String extension = tmp.substring(tmp.lastIndexOf('.') + 1);
                    File backupFile = new File(file.getParentFile(), String.format("%s-%s.%s.bk",
                            name,
                            backupTimeFormat.format(System.currentTimeMillis()),
                            extension
                    ));
                    Files.move(file.toPath(), backupFile.toPath());
                    logger.info("Configuration '{}' has been backed up to '{}'", file.getName(), backupFile.getName());

                    data = version.applyMigrations(currentVersion, data);
                    data = MapUtils.unflatten(data);
                    data.put(ConfigVersion.PROPERTY_NAME, latest);
                    applyNamingStrategy(data, mapper.getPropertyNamingStrategy());
                    store(file, data);
                    return load(file, type);
                }
            }
        }
        try (InputStream input = new FileInputStream(file)) {
            return load(input, type);
        }
    }

    @Override
    public <T> @NotNull T load(final @NotNull Reader reader, final @NotNull Class<T> type) throws IOException {
        return mapper.readValue(reader, type);
    }

    @Override
    public <T> @NotNull String serialize(final @NotNull T configuration) throws IOException {
        return mapper.writeValueAsString(configuration);
    }

    @Override
    public <T> void store(final @NotNull File file, final @NotNull T configuration) throws IOException {
        Files.createDirectories(file.getParentFile().toPath());
        ObjectMapper writer = ConfigVersion.getVersion(configuration.getClass()).isPresent()
                ? mapper.copy().addMixIn(configuration.getClass(), VersionMixin.class)
                : mapper;
        writer.writeValue(file, configuration);
    }

    @Override
    public <T> void store(final @NotNull Writer writer, final @NotNull T configuration) throws IOException {
        mapper.writeValue(writer, configuration);
    }

    private static void applyNamingStrategy(
            final @NotNull Map<String, Object> data,
            final @Nullable PropertyNamingStrategy strategy
    ) {
        if (strategy == null) return;
        for (String key : new ArrayList<>(data.keySet())) {
            Object value = data.remove(key);
            if (value instanceof Map) applyNamingStrategy((Map<String, Object>) value, strategy);
            data.put(strategy.nameForField(null, null, key), value);
        }
    }

    private static void unapplyNamingStrategy(
            final @NotNull Map<String, Object> data,
            final @Nullable PropertyNamingStrategy strategy
    ) {
        if (strategy == null) return;
        for (String key : new ArrayList<>(data.keySet())) {
            Object value = data.remove(key);
            if (value instanceof Map) unapplyNamingStrategy((Map<String, Object>) value, strategy);
            if (strategy.equals(PropertyNamingStrategies.KEBAB_CASE))
                key = CaseConverter.convert(key, Convention.KEBAB_CASE, ConfigUtils.JAVA_NAMING_CONVENTION);
            else if (strategy.equals(PropertyNamingStrategies.SNAKE_CASE))
                key = CaseConverter.convert(key, Convention.SNAKE_CASE, ConfigUtils.JAVA_NAMING_CONVENTION);
            else key = key.substring(0, 1).toLowerCase(Locale.ROOT) + key.substring(1);
            data.put(key, value);
        }
    }

}
