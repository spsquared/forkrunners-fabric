package spsquared.forkrunners.world.block;

import java.util.function.Function;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import spsquared.forkrunners.ForkRunners;

public final class FRBlocks {
    private FRBlocks() {}

    public static void init() {}

    /**
     * Register a block
     *
     * @param name The unique ID string of the block
     * @param factory Block instance factory
     * @param properties Any properties of the block
     * @return The registered block
     */
    private static <T extends Block> T register(String name, Function<BlockBehaviour.Properties, T> factory, BlockBehaviour.Properties properties) {
        ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, ForkRunners.id(name));
        return Registry.register(BuiltInRegistries.BLOCK, key, factory.apply(properties.setId(key)));
    }
}
