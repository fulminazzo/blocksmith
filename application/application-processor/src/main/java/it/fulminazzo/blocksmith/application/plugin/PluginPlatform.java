package it.fulminazzo.blocksmith.application.plugin;

import it.fulminazzo.blocksmith.application.ApplicationMetadata;
import it.fulminazzo.blocksmith.application.plugin.bukkit.BukkitPluginGenerator;
import it.fulminazzo.blocksmith.application.plugin.bungee.BungeePluginGenerator;
import it.fulminazzo.blocksmith.application.plugin.velocity.VelocityPluginGenerator;
import org.jetbrains.annotations.NotNull;

import java.util.Locale;
import javax.annotation.processing.Filer;
import javax.lang.model.element.Element;

/**
 * Identifies all the supported platforms of the processor.
 */
public enum PluginPlatform {
    BUKKIT {
        @Override
        public @NotNull PluginGenerator newGenerator(
                final @NotNull ApplicationMetadata applicationMetadata,
                final @NotNull Element originatingElement,
                final @NotNull Filer filer
        ) {
            return new BukkitPluginGenerator(applicationMetadata, originatingElement, filer, false);
        }

    },
    BUNGEECORD {
        @Override
        public @NotNull PluginGenerator newGenerator(
                final @NotNull ApplicationMetadata applicationMetadata,
                final @NotNull Element originatingElement,
                final @NotNull Filer filer
        ) {
            return new BungeePluginGenerator(applicationMetadata, originatingElement, filer);
        }

    },
    VELOCITY {
        @Override
        public @NotNull PluginGenerator newGenerator(
                final @NotNull ApplicationMetadata applicationMetadata,
                final @NotNull Element originatingElement,
                final @NotNull Filer filer
        ) {
            return new VelocityPluginGenerator(applicationMetadata, originatingElement, filer);
        }

    },
    FOLIA {
        @Override
        public @NotNull PluginGenerator newGenerator(
                final @NotNull ApplicationMetadata applicationMetadata,
                final @NotNull Element originatingElement,
                final @NotNull Filer filer
        ) {
            return new BukkitPluginGenerator(applicationMetadata, originatingElement, filer, true);
        }

    };

    /**
     * Creates a new Plugin generator for the chosen platform.
     *
     * @param applicationMetadata the application metadata
     * @param originatingElement  the element that originated this generation
     * @param filer               the filer to handle resource operations with
     */
    @SuppressWarnings("checkstyle:MethodsOrder")
    public abstract @NotNull PluginGenerator newGenerator(
            final @NotNull ApplicationMetadata applicationMetadata,
            final @NotNull Element originatingElement,
            final @NotNull Filer filer
    );

    /**
     * Gets the formatted name of this platform.
     *
     * @return the name
     */
    public @NotNull String getName() {
        String name = name();
        return name.substring(0, 1).toUpperCase(Locale.ROOT) + name.substring(1).toLowerCase(Locale.ROOT);
    }

}
