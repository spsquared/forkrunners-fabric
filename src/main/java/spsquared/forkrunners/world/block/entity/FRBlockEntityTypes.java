package spsquared.forkrunners.world.block.entity;

import java.util.Set;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import spsquared.forkrunners.ForkRunners;

public final class FRBlockEntityTypes {
    private FRBlockEntityTypes() {}

    public static void init() {}

    /**
     * Register a block entity for some blocks
     *
     * @param name The unique ID string of the block entity
     * @param factory Block entity instance factory
     * @param blocks All blocks that are allowed to use the block entity
     * @return The registered block entity type
     */
    private static <T extends BlockEntity> BlockEntityType<T> register(String name, BlockEntityType.BlockEntitySupplier<T> factory, Block... blocks) {
        return Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, ForkRunners.id(name), new BlockEntityType<>(factory, Set.of(blocks)));
    }
}
