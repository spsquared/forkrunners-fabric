package spsquared.forkrunners.sounds;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.protocol.game.ClientboundSoundEntityPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import spsquared.forkrunners.ForkRunners;

/**
 * Mod sound events, and playback of sounds every player in a level hears regardless of distance.
 */
public final class FRSounds {
    private FRSounds() {}

    public static void init() {}

    /**
     * Register a variable range sound event
     *
     * @param name The unique ID string of the sound event
     * @return Holder of the registered sound event, bound once the registry freezes
     */
    private static Holder.Reference<SoundEvent> register(String name) {
        Identifier id = ForkRunners.id(name);
        return Registry.registerForHolder(BuiltInRegistries.SOUND_EVENT, id, SoundEvent.createVariableRangeEvent(id));
    }

    /**
     * Register a fixed range sound event
     *
     * @param name The unique ID string of the sound event
     * @param range The audible range of the event
     * @return Holder of the registered sound event, bound once the registry freezes
     */
    private static Holder.Reference<SoundEvent> register(String name, float range) {
        Identifier id = ForkRunners.id(name);
        return Registry.registerForHolder(BuiltInRegistries.SOUND_EVENT, id, SoundEvent.createFixedRangeEvent(id, range));
    }

    /**
     * Play a sound to all players in a level, positioned on each player.
     */
    public static void playGlobal(ServerLevel level, Holder<SoundEvent> sound, SoundSource source) {
        playGlobal(level, sound, source, 1.0F, 1.0F);
    }

    /**
     * Play a sound to all players in a level, positioned on each player.
     */
    public static void playGlobal(ServerLevel level, Holder<SoundEvent> sound, SoundSource source, float volume, float pitch) {
        long seed = level.getRandom().nextLong();
        for (ServerPlayer player : level.players()) {
            player.connection.send(new ClientboundSoundEntityPacket(sound, source, player, volume, pitch, seed));
        }
    }
}
