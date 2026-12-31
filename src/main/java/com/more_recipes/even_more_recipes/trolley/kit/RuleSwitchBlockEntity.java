package com.more_recipes.even_more_recipes.trolley.kit;

import com.more_recipes.even_more_recipes.trolley.ExitSwitchBlock;
import com.more_recipes.even_more_recipes.trolley.RailPartBlock;
import com.more_recipes.even_more_recipes.trolley.RailPartBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class RuleSwitchBlockEntity extends RailPartBlockEntity {

    public RuleSwitchBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    protected int exitMask(ItemStack stack, Direction from) {
        int mask = super.exitMask(stack, from);
        BlockState state = getBlockState();
        int output = 1 << state.getValue(ExitSwitchBlock.OUTPUT).get3DDataValue();
        boolean take = ((RuleSwitchBlock) state.getBlock()).rule().test(stack, state.getValue(RailPartBlock.POWERED));
        return take ? mask & output : mask & ~output;
    }

    @Override
    protected boolean advancesRoundRobin() {
        return true;
    }
}
