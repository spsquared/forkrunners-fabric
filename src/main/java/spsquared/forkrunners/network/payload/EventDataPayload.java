package spsquared.forkrunners.network.payload;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import spsquared.forkrunners.ForkRunners;

/**
 * Payload type for network-synced {@link spsquared.forkrunners.event.EventDataEmitter}s.
 */
public record EventDataPayload(Identifier event, byte[] data) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<EventDataPayload> TYPE = new CustomPacketPayload.Type<>(ForkRunners.id("event/data"));
    public static final StreamCodec<RegistryFriendlyByteBuf, EventDataPayload> CODEC = StreamCodec.composite(
            Identifier.STREAM_CODEC, EventDataPayload::event,
            ByteBufCodecs.BYTE_ARRAY, EventDataPayload::data,
            EventDataPayload::new
    );

    @Override
    public Type<EventDataPayload> type() {
        return TYPE;
    }
}
