# Config Starter

`config-starter` maps configuration files to Java beans and writes those beans back to disk. Rather than leaving malformed settings opaque, it reports issues through the supplied logger with useful property context and, where recovery is possible, retains the bean's initialized default value and reports that fallback.

Serialization and deserialization rely heavily on [Jackson](https://github.com/FasterXML/jackson), whose data-format support allows the same Java configuration beans to be handled in several syntaxes. The common API is provided by [`config-starter-base`](config-starter-base/); a corresponding format module must also be present at runtime.

| Data format | File extension | Module |
| --- | --- | --- |
| JSON | `.json` | [`config-starter-json`](config-starter-json/) |
| Java Properties | `.properties` | [`config-starter-properties`](config-starter-properties/) |
| TOML | `.toml` | [`config-starter-toml`](config-starter-toml/) |
| XML | `.xml` | [`config-starter-xml`](config-starter-xml/) |
| YAML | `.yml` | [`config-starter-yaml`](config-starter-yaml/) |

## Table of contents

- [Adapter API and data formats](#adapter-api-and-data-formats)
  - [Comments](#comments)
- [`validation-starter` integration](#validation-starter-integration)
- [`application` integration](#application-integration)
- [Configuration migrations and versions](#configuration-migrations-and-versions)
- [Custom adapters](#custom-adapters)
  - [Direct implementation](#direct-implementation)
  - [Jackson-based implementation](#jackson-based-implementation)

## Adapter API and data formats

The [`ConfigurationAdapter`](config-starter-base/src/main/java/it/fulminazzo/blocksmith/config/ConfigurationAdapter.java) interface provides a format-selecting facade over a [`BaseConfigurationAdapter`](config-starter-base/src/main/java/it/fulminazzo/blocksmith/config/BaseConfigurationAdapter.java). `ConfigurationAdapter.newAdapter(logger, format)` creates that facade; selecting a format initializes the matching adapter from the format module on the runtime classpath. If the matching module is absent, initialization reports that the module could not be found.

The [`ConfigurationFormat`](config-starter-base/src/main/java/it/fulminazzo/blocksmith/config/ConfigurationFormat.java) enum defines the supported data formats. It also associates each format with its file extension and can resolve a format from a file name. The extension is appended when the parent-directory and file-name overloads of `load` and `store` are used; the file name in those overloads is supplied without an extension. For example, `YAML` and `"server"` refer to `server.yml`:

```java
ConfigurationAdapter adapter = ConfigurationAdapter.newAdapter(logger, ConfigurationFormat.YAML);

ServerConfiguration configuration = adapter.load(
        new File("config"),
        "server",
        ServerConfiguration.class
); // loads from server.yml
adapter.store(new File("config"), "server", configuration);
```

The file-based `load` operation requires the configuration type to have a no-argument constructor. The same adapter can also load or store a specific `File`, or serialize to and load from strings, readers, and writers through the base API.

Property names in serialized files follow the selected format's naming convention, while Java field names remain unchanged:

- YAML uses kebab-case, so `maxPlayers` is serialized as `max-players`
- TOML uses snake_case, so `maxPlayers` is serialized as `max_players`;
- XML uses PascalCase, so `maxPlayers` is serialized as `MaxPlayers;
- JSON and Properties use the default Java naming convention (camelCase).

During deserialization, the supplied Jackson-backed adapters report many malformed, incompatible or otherwise invalid values through the configured logger with property context. Where deserialization can continue, a field that cannot accept its input retains its bean-initialized value and the fallback is reported; fields without an explicit initializer fall back to `0`, `false` or `null` value. Unknown properties are also reported and ignored by these adapters. Custom adapters define their own diagnostics and recovery behavior.

### Comments

The [`Comment`](config-starter-base/src/main/java/it/fulminazzo/blocksmith/config/Comment.java) annotation defines comment text associated with a configuration property. For example:

```java
public class ServerConfiguration {

    @Comment({
            "Address on which the server listens.",
            "A valid IPv4 address is required."
    })
    public String bindAddress = "127.0.0.1";

}
```

Will be converted to the following YAML file (if the adapter is configured to do so):

```yaml
# Address on which the server listens.
# A valid IPv4 address is required.
bind-address: "127.0.0.1"
```

Comments are only written or read when the selected format supports them. The supplied Properties, TOML, XML and YAML adapters all handle comments. On the other hand, JSON does not support comments, so `@Comment` has no effect for JSON configurations.

## [`validation-starter`](../validation-starter/) integration

[`validation-starter`](../validation-starter) constraints can be used to check and validate configuration values during deserialization. Constraint annotations such as [`@Port`](../validation-starter/src/main/java/it/fulminazzo/blocksmith/validation/annotation/Port.java) and [`@IPv4`](../validation-starter/src/main/java/it/fulminazzo/blocksmith/validation/annotation/IPv4.java) can therefore be declared directly on configuration fields:

```java
public class ServerConfiguration {

    @IPv4(exceptionMessage = "The bind address must be an IPv4 address")
    public String bindAddress = "127.0.0.1";

    @Port(exceptionMessage = "The server port is outside the valid range")
    public int port = 25565;

}
```

If a value violates a constraint, the adapter logs the violation and, when it can continue deserialization, leaves the field at the value initialized by the bean.

## [`application`](../application/) integration

The [`@Configuration`](config-starter-base/src/main/java/it/fulminazzo/blocksmith/config/application/Configuration.java) annotation integrates configuration loading with the [application](../application) lifecycle for a [`LifecycleApplication`](../application/application-core/src/main/java/it/fulminazzo/blocksmith/application/LifecycleApplication.java). An annotated application field is populated during startup using the selected format and the application's data folder. If the file is absent, the hook attempts to extract a resource with the same name and extension before loading it. The format defaults to YAML and the file name defaults to `config`.

```java
public final class ServerApplication implements LifecycleApplication {

    @Configuration(format = ConfigurationFormat.YAML, name = "server")
    private ServerConfiguration server;

    @Override
    public void onStartup() {
        // The configuration field is available here.
        int port = server.port;
    }

    // Other LifecycleApplication methods are implemented here.
}
```

With this declaration, the application loads `server.yml` from its data folder, extracting the matching classpath resource if necessary. The field type is the bean type to deserialize and it must satisfy the no-argument-constructor requirement.

## Configuration migrations and versions

The [`ConfigVersion`](config-starter-base/src/main/java/it/fulminazzo/blocksmith/config/ConfigVersion.java) class associates a bean's current version with ordered migration steps. A static field of this type is discovered on the configuration class. The supplied format adapters write the current version as a property whose serialized spelling follows the selected format's naming strategy; the version does not need to be an instance field on the bean.

Each call to `migrate(version, operation)` defines the transformation that upgrades data to that version. Steps are applied in ascending version order and only steps newer than the file's current version are run; each step receives the result of the preceding step. For example, a file at version `1.0` skips the `1.0` migration and runs the `2.0` migration. For file-based loads, the adapter creates a timestamped backup before writing migrated data. A migration can rename, add, update, or remove properties:

```java
public final class ServerConfiguration {
    private static final ConfigVersion VERSION = ConfigVersion.of(2.0)
            .migrate(1.0, migration -> migration
                    .rename("hostName", "server.host")
                    .add("server.port", 25565)
            )
            .migrate(2.0, migration -> migration
                    .update("server.port", 25566)
            );

    public Server server = new Server();

    public static final class Server {
        public String host = "localhost";
        public int port = 25565;
    }
}
```

The [`Migration`](config-starter-base/src/main/java/it/fulminazzo/blocksmith/config/Migration.java) methods operate on a flattened property map. Nested properties are addressed with dot-separated paths; for example, `server.host`. The available operations include:

- `rename(from, to)` moves a value to a new path without changing it;
- `add(path, value)` introduces a new property;
- `remove(path)` deletes an existing property;
- `update(path, value)` replaces a property's value;
- `update(path, modifier)` mutates a property's existing value, which is useful for collections;
- `update(from, to, value)` and `update(from, to, modifier)` update the value while also renaming the property.

A rename, remove, or update requires the source path to exist, while `add` requires that the destination path does not already exist. These operations can be chained to express a migration step.

Migration paths use Java property names, not the serialized spelling chosen by the format. Thus the YAML key `server.max-players`, the TOML key `server.max_players` or the corresponding XML element maps to the Java-style path `server.maxPlayers` when referenced in a migration. This normalization allows migration definitions to remain the same when a configuration changes formats or naming strategies.

The built-in file-based adapters apply migrations only when loading a file. If a configuration has a version field but the file's version is missing or cannot be parsed, a warning is logged and the current version is assumed; legacy files should therefore carry a valid version if they require migration. Direct custom adapters must implement migration handling themselves if it is required.

## Custom adapters

The [`BaseConfigurationAdapter`](config-starter-base/src/main/java/it/fulminazzo/blocksmith/config/BaseConfigurationAdapter.java) interface is the extension point for a serializer not provided by the format modules. A custom adapter implements loading from strings, files and readers; serialization to strings, files and writers; finally, comment extraction. The convenience overloads on the base interface handle other input forms. Custom adapters are responsible for any validation, diagnostics, fallback behavior, naming conversion and comment support they require.

### Direct implementation

The following example uses Gson as a codec. It demonstrates the core adapter methods; Gson must be added as a dependency in the consuming project. This implementation deliberately returns no comments and does not provide `config-starter`'s Jackson-based validation or recovery behavior.

```java
import com.google.gson.Gson;
import it.fulminazzo.blocksmith.config.BaseConfigurationAdapter;

import java.io.File;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public final class GsonConfigurationAdapter implements BaseConfigurationAdapter {
    private final Gson gson = new Gson();

    @Override
    public Map<String, List<String>> loadComments(Reader reader) {
        return Collections.emptyMap();
    }

    @Override
    public <T> T load(String data, Class<T> type) {
        return gson.fromJson(data, type);
    }

    @Override
    public <T> T load(File file, Class<T> type) throws IOException {
        try (Reader reader = Files.newBufferedReader(file.toPath(), StandardCharsets.UTF_8)) {
            return load(reader, type);
        }
    }

    @Override
    public <T> T load(Reader reader, Class<T> type) {
        return gson.fromJson(reader, type);
    }

    @Override
    public <T> String serialize(T configuration) {
        return gson.toJson(configuration);
    }

    @Override
    public <T> void store(File file, T configuration) throws IOException {
        Files.createDirectories(file.toPath().toAbsolutePath().getParent());
        try (Writer writer = Files.newBufferedWriter(file.toPath(), StandardCharsets.UTF_8)) {
            store(writer, configuration);
        }
    }

    @Override
    public <T> void store(Writer writer, T configuration) {
        gson.toJson(configuration, writer);
    }

}
```

This direct implementation can be used through the base adapter's file and stream APIs. The `ConfigurationAdapter` facade selects only the formats represented by `ConfigurationFormat`; a new format therefore requires its own integration strategy rather than being selected by an existing enum value.

### Jackson-based implementation

For a custom data format that already has a Jackson mapper, the [`JacksonConfigurationAdapter`](config-starter-base/src/main/java/it/fulminazzo/blocksmith/config/jackson/JacksonConfigurationAdapter.java) can provide the `BaseConfigurationAdapter` implementation. It accepts a configured `ObjectMapper`, a logger and an optional comment writer. Mapper settings such as naming strategies and modules can be applied before construction.

```java
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import it.fulminazzo.blocksmith.config.BaseConfigurationAdapter;
import it.fulminazzo.blocksmith.config.jackson.JacksonConfigurationAdapter;

import java.io.File;

ObjectMapper mapper = new ObjectMapper()
        .setPropertyNamingStrategy(PropertyNamingStrategies.SNAKE_CASE);

BaseConfigurationAdapter adapter = new JacksonConfigurationAdapter(mapper, logger, null);
ServerConfiguration configuration = adapter.load(new File("server.json"), ServerConfiguration.class);
adapter.store(new File("server.json"), configuration);
```

The adapter configures Jackson to report many deserialization problems through the supplied logger, applies `validation-starter` field constraints and falls back to initialized defaults for recoverable invalid values. The third constructor argument can be `null` when the target format cannot write comments. For a comment-capable generator, it can instead be a concrete [`CommentPropertyWriter`](config-starter-base/src/main/java/it/fulminazzo/blocksmith/config/jackson/CommentPropertyWriter.java) implementation that emits `@Comment` text in that format's syntax. The built-in YAML, Properties and XML adapters illustrate format-specific comment writers.

> **Note:** This README was written with the assistance of AI. If you find errors, inconsistencies, outdated information or have suggestions, please [open an issue](../../../../issues).
