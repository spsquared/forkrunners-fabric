package spsquared.forkrunners.world.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Helper/wrapper to make block entities a little easier to make. Used in conjunction with
 * TickedEntityBlock/BaseTickedEntityBlock.
 */
public abstract class TickedBlockEntity<E extends TickedBlockEntity<E>> extends BlockEntity {
    public TickedBlockEntity(BlockEntityType<E> type, BlockPos worldPosition, BlockState blockState) {
        super(type, worldPosition, blockState);
    }

    public static void tickServer(BlockState blockState, TickedBlockEntity<?> entity) {
        entity.tick(blockState);
        entity.tickServer(blockState);
    }

    public static void tickClient(BlockState blockState, TickedBlockEntity<?> entity) {
        entity.tick(blockState);
        entity.tickClient(blockState);
    }

    public void tick(final BlockState blockState) {}

    public void tickServer(final BlockState blockState) {}

    public void tickClient(final BlockState blockState) {}
}
