package it.fulminazzo.blocksmith.application;

import lombok.Getter;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.ILoggerFactory;
import org.slf4j.IMarkerFactory;
import org.slf4j.helpers.BasicMDCAdapter;
import org.slf4j.helpers.BasicMarkerFactory;
import org.slf4j.spi.MDCAdapter;
import org.slf4j.spi.SLF4JServiceProvider;

/**
 * Provider for {@link MessagerLogger}.
 *
 * @see MessagerLogger
 */
@Getter
public final class MessagerServiceProvider implements SLF4JServiceProvider {
    private final @NotNull IMarkerFactory markerFactory = new BasicMarkerFactory();
    @SuppressWarnings({"checkstyle:AbbreviationAsWordInName", "checkstyle:GoogleNonConstantFieldName"})
    private final @NotNull MDCAdapter mDCAdapter = new BasicMDCAdapter();
    private @Nullable ILoggerFactory loggerFactory;

    @Override
    public void initialize() {
        this.loggerFactory = MessagerLogger::new;
    }

    @Override
    public String getRequestedApiVersion() {
        return "2.0.17";
    }

}
