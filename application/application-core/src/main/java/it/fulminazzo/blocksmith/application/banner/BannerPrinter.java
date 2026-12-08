package it.fulminazzo.blocksmith.application.banner;

import lombok.Value;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/**
 * A printer for displaying banner lines at given {@link BannerPhase}s.
 */
@Value
public class BannerPrinter {
    @NotNull Map<BannerPhase, List<String>> lines = new HashMap<>();
    @NotNull Map<BannerPhase, BannerPlaceholderParser> placeholderParsers = new HashMap<>();

    /**
     * Prints the lines at the given phase (if present).
     *
     * @param logger the logger to print with
     * @param phase  the current phase
     */
    public void printLines(final @NotNull Logger logger, final @NotNull BannerPhase phase) {
        List<String> lines = this.lines.get(phase);
        if (lines != null) {
            BannerPlaceholderParser placeholderParser = getPlaceholderParser(phase);
            for (String l : lines)
                logger.info(placeholderParser.parsePlaceholders(l));
        }
    }

    /**
     * Sets banner lines at the given phase.
     *
     * @param phase the current phase
     * @param lines the lines to set
     */
    public void setLines(final @NotNull BannerPhase phase, final @NotNull List<String> lines) {
        this.lines.put(phase, lines);
    }

    /**
     * Registers a new placeholder to be replaced in the banner lines.
     * <br>
     * The placeholder <b>should not</b> contain {@code %} characters (will be added later).
     *
     * @param placeholder the name of the placeholder
     * @param supplier    the supplier to get the replacement from
     * @return this object (for method chaining)
     */
    public @NotNull BannerPrinter setPlaceholder(
            final @NotNull String placeholder,
            final @NotNull Supplier<Object> supplier
    ) {
        for (final BannerPhase phase : BannerPhase.values()) setPlaceholder(phase, placeholder, supplier);
        return this;
    }

    /**
     * Registers a new placeholder to be replaced in the banner lines.
     * <br>
     * The placeholder <b>should not</b> contain {@code %} characters (will be added later).
     *
     * @param phase       the phase to set the placeholder for
     * @param placeholder the name of the placeholder
     * @param supplier    the supplier to get the replacement from
     * @return this object (for method chaining)
     */
    public @NotNull BannerPrinter setPlaceholder(
            final @NotNull BannerPhase phase,
            final @NotNull String placeholder,
            final @NotNull Supplier<Object> supplier
    ) {
        getPlaceholderParser(phase).setPlaceholder(placeholder, supplier);
        return this;
    }

    private @NotNull BannerPrinter.BannerPlaceholderParser getPlaceholderParser(final @NotNull BannerPhase phase) {
        return this.placeholderParsers.computeIfAbsent(phase, p -> new BannerPlaceholderParser());
    }

    /**
     * Container and parser for placeholders that can be used in banner lines.
     */
    @Value
    private static class BannerPlaceholderParser {
        private static final @NotNull String PLACEHOLDER_FORMAT = "%%%s%%";

        @NotNull Map<String, Supplier<Object>> placeholders = new HashMap<>();

        /**
         * Parses the placeholders in the given string.
         *
         * @param string the string to parse
         * @return the parsed string
         */
        public @NotNull String parsePlaceholders(@NotNull String string) {
            for (Map.Entry<String, Supplier<Object>> p : placeholders.entrySet()) {
                Object value = p.getValue().get();
                string = string.replace(
                        String.format(PLACEHOLDER_FORMAT, p.getKey()),
                        value == null ? "null" : value.toString()
                );
            }
            return string;
        }

        /**
         * Registers a new placeholder to be replaced in the banner lines.
         * <br>
         * The placeholder <b>should not</b> contain {@code %} characters (will be added later).
         *
         * @param placeholder the name of the placeholder
         * @param supplier    the supplier to get the replacement from
         */
        public void setPlaceholder(final @NotNull String placeholder, final @NotNull Supplier<Object> supplier) {
            placeholders.put(placeholder, supplier);
        }

    }

}
