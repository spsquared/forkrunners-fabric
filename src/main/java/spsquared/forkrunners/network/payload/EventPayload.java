package spsquared.forkrunners.network.payload;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import spsquared.forkrunners.ForkRunners;

/**
 * Payload type for network-synced {@link spsquared.forkrunners.event.EventEmitter}s.
 */
public record EventPayload(Identifier event) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<EventPayload> TYPE = new CustomPacketPayload.Type<>(ForkRunners.id("event/basic"));
    public static final StreamCodec<RegistryFriendlyByteBuf, EventPayload> CODEC = StreamCodec.composite(
            Identifier.STREAM_CODEC, EventPayload::event,
            EventPayload::new
    );

    @Override
    public Type<EventPayload> type() {
        return TYPE;
    }
}
