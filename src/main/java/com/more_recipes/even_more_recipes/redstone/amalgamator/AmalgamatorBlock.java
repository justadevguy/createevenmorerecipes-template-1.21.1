package com.more_recipes.even_more_recipes.redstone.amalgamator;

import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlock;
import com.simibubi.create.foundation.item.ItemHelper;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** The Amalgamator (see {@link AmalgamatorBlockEntity}): a steel vat turned by a shaft from the TOP. */
public class AmalgamatorBlock extends WorkshopMachineBlock<AmalgamatorBlockEntity> {

    public AmalgamatorBlock(Properties properties) {
        super(properties, false);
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
        return Amalgamators.AMALGAMATOR.type().get();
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
