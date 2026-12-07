package spsquared.forkrunners.world.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import spsquared.forkrunners.world.block.entity.TickedBlockEntity;

/**
 * Helper/wrapper to make block entities a little easier to make. Used in conjunction with
 * TickedBlockEntity.
 */
public interface TickedEntityBlock<E extends TickedBlockEntity<E>> extends EntityBlock {
    public BlockEntityType<E> blockEntityType();

    @Override
    public default TickedBlockEntity<E> newBlockEntity(final BlockPos worldPosition, final BlockState blockState) {
        return this.blockEntityType().create(worldPosition, blockState);
    }

    @Override
    public default <T extends BlockEntity> BlockEntityTicker<T> getTicker(final Level level, final BlockState state, final BlockEntityType<T> type) {
        return getTicker(level, state, type, this.blockEntityType());
    }

    public static <T extends BlockEntity, E extends TickedBlockEntity<E>> BlockEntityTicker<T> getTicker(final Level level, final BlockState state, final BlockEntityType<T> type, final BlockEntityType<E> expected) {
        if (level.isClientSide()) {
            return type == expected
                    ? (l, p, s, e) -> TickedBlockEntity.tickClient(s, (TickedBlockEntity<?>) e)
                    : null;
        } else {
            return type == expected
                    ? (l, p, s, e) -> TickedBlockEntity.tickServer(s, (TickedBlockEntity<?>) e)
                    : null;
        }
    }
}
