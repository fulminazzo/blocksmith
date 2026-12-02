package it.fulminazzo.blocksmith.broker;

import it.fulminazzo.blocksmith.data.mapper.Mapper;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.Executors;

/**
 * Mock {@link MessageBroker} for testing purposes.
 *
 * @see MockMessageChannelSettings
 */
public final class MockMessageBroker extends AbstractMessageBroker<MockMessageChannelSettings> {

    /**
     * Instantiates a new Mock message broker.
     *
     * @param mapper the mapper
     */
    public MockMessageBroker(final @NotNull Mapper mapper) {
        super(mapper);
    }

    @Override
    public @NotNull MessageChannel newChannel(final @NotNull MockMessageChannelSettings settings) {
        return new MockMessageChannel(mapper, "mock", Executors.newSingleThreadScheduledExecutor());
    }

}
