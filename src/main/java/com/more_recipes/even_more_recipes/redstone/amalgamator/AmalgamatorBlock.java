package com.more_recipes.even_more_recipes.redstone.amalgamator;

import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlock;
import com.simibubi.create.foundation.item.ItemHelper;

import java.util.function.Supplier;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** The Amalgamator (see {@link AmalgamatorBlockEntity}): a steel vat turned by a shaft from the TOP. */
public class AmalgamatorBlock extends WorkshopMachineBlock<AmalgamatorBlockEntity> {

    private final Supplier<? extends BlockEntityType<? extends AmalgamatorBlockEntity>> type;

    public AmalgamatorBlock(Properties properties) {
        this(properties, false, () -> Amalgamators.AMALGAMATOR.type().get());
    }

    /** Any tier (R11c): the block entity type is passed in. */
    public AmalgamatorBlock(Properties properties, boolean compressed,
                            Supplier<? extends BlockEntityType<? extends AmalgamatorBlockEntity>> type) {
        super(properties, compressed);
        this.type = type;
    }

    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        return face == Direction.UP;
    }

    @Override
    public Class<AmalgamatorBlockEntity> getBlockEntityClass() {
        return AmalgamatorBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends AmalgamatorBlockEntity> getBlockEntityType() {
        return type.get();
    }

    @Override
    public boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    /** Comparator: how full the output slots are. */
    @Override
    public int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return getBlockEntityOptional(level, pos).map(be -> ItemHelper.calcRedstoneFromInventory(be.outputInv)).orElse(0);
    }
}
