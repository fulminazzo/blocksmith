package it.fulminazzo.blocksmith;

import it.fulminazzo.blocksmith.broker.config.MessageBrokerConfig;
import it.fulminazzo.blocksmith.data.config.DataSourceConfig;
import it.fulminazzo.blocksmith.validation.annotation.NonNull;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.jetbrains.annotations.NotNull;

/**
 * The configuration of the plugin.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PluginConfig {

    @NonNull(exceptionMessage = "Plugin config 'configVersion' cannot be null")
    int configVersion;

    @NonNull(exceptionMessage = "Plugin config 'pluginName' cannot be null")
    @NotNull String pluginName;

    @NonNull(exceptionMessage = "Plugin config 'database' cannot be null")
    @NotNull DataSourceConfig database;

    @NonNull(exceptionMessage = "Plugin config 'broker' cannot be null")
    @NotNull MessageBrokerConfig<?> broker;

}
