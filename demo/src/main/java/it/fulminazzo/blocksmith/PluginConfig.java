package it.fulminazzo.blocksmith;

import it.fulminazzo.blocksmith.broker.config.MessageBrokerConfig;
import it.fulminazzo.blocksmith.data.config.DataSourceConfig;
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
    int configVersion;

    @NotNull String pluginName;

    @NotNull DataSourceConfig database;

    @NotNull MessageBrokerConfig<?> broker;

}
