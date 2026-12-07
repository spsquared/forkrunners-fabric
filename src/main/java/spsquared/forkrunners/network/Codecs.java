package spsquared.forkrunners.network;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufUtil;
import io.netty.buffer.Unpooled;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

/**
 * Encode values to and decode values from byte arrays with stream codecs.
 */
public final class Codecs {
    private Codecs() {}

    public static <T> byte[] encode(StreamCodec<ByteBuf, T> codec, T value) {
        ByteBuf buf = Unpooled.buffer();
        try {
            codec.encode(buf, value);
            return ByteBufUtil.getBytes(buf);
        } finally {
            buf.release();
        }
    }

    public static <T> T decode(StreamCodec<ByteBuf, T> codec, byte[] data) {
        ByteBuf buf = Unpooled.wrappedBuffer(data);
        try {
            return codec.decode(buf);
        } finally {
            buf.release();
        }
    }

    public static <T> byte[] encode(StreamCodec<RegistryFriendlyByteBuf, T> codec, RegistryAccess registryAccess, T value) {
        RegistryFriendlyByteBuf buf = new RegistryFriendlyByteBuf(Unpooled.buffer(), registryAccess);
        try {
            codec.encode(buf, value);
            return ByteBufUtil.getBytes(buf);
        } finally {
            buf.release();
        }
    }

    public static <T> T decode(StreamCodec<RegistryFriendlyByteBuf, T> codec, RegistryAccess registryAccess, byte[] data) {
        RegistryFriendlyByteBuf buf = new RegistryFriendlyByteBuf(Unpooled.wrappedBuffer(data), registryAccess);
        try {
            return codec.decode(buf);
        } finally {
            buf.release();
        }
    }
}
