# Config Starter Generator

The `config-starter-generator` module generates Java configuration beans from configuration files. It is an optional module and is not included by default in [`config-starter`](../).

`config-starter` relies heavily on configuration beans, but this approach has two drawbacks: default values must be duplicated between the bean and the bundled classpath resource and changes must be maintained in both places. Removing the resource would avoid this duplication, but defining configuration in a resource file is generally simpler and faster than expressing it in Java bean syntax. The generator addresses this trade-off by creating the bean from the resource, allowing the resource to remain the source of truth without requiring the configuration to be maintained separately in Java.

The [ConfigurationBeanBuilder](src/main/java/it/fulminazzo/blocksmith/config/ConfigurationBeanBuilder.java) can generate or update a bean from a configuration file. For example, from a Gradle task or plugin implementation:

```java
File generated = ConfigurationBeanBuilder.generate(
        Logging.getLogger(ConfigurationBeanBuilder.class),
        new File("src/main/resources/config.yml"),
        new File("src/main/java"),
        "com.example",
        "ServerConfig"
);
```

Although the generator can be used standalone, it is best used through the official [Blocksmith Gradle plugin](../../gradle-plugin/), which provides the integrated workflow for generating configuration beans.

> **Note:** This README was written with the assistance of AI. If you find errors, inconsistencies, outdated information or have suggestions, please [open an issue](../../../../../issues).
