package it.fulminazzo.blocksmith;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.jetbrains.annotations.NotNull;

/**
 * The configuration of the plugin.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PluginConfig {
    private int configVersion;

    private @NotNull String pluginName;

}
