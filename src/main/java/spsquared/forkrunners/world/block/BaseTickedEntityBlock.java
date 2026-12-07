package spsquared.forkrunners.world.block;

import java.util.function.Supplier;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import spsquared.forkrunners.world.block.entity.TickedBlockEntity;

/**
 * Helper/wrapper to make block entities a little easier to make. Used in conjunction with
 * TickedBlockEntity.
 */
public abstract class BaseTickedEntityBlock<E extends TickedBlockEntity<E>> extends BaseEntityBlock implements TickedEntityBlock<E> {
    protected final Supplier<BlockEntityType<E>> blockEntityType;

    protected BaseTickedEntityBlock(Properties properties, Supplier<BlockEntityType<E>> type) {
        super(properties);
        this.blockEntityType = type; // deferred supplier for type to prevent circular dependencies
    }

    @Override
    public BlockEntityType<E> blockEntityType() {
        return this.blockEntityType.get();
    }
}
