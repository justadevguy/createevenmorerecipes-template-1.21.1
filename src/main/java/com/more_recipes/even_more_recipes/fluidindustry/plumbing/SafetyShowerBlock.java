package com.more_recipes.even_more_recipes.fluidindustry.plumbing;

import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** The Safety Shower: hung overhead and piped with water; see {@link SafetyShowerBlockEntity}. */
public class SafetyShowerBlock extends Block implements IBE<SafetyShowerBlockEntity>, IWrenchable {

    public SafetyShowerBlock(Properties properties) {
        super(properties);
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moving) {
        IBE.onRemove(state, level, pos, newState);
    }

    @Override
    public Class<SafetyShowerBlockEntity> getBlockEntityClass() {
        return SafetyShowerBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends SafetyShowerBlockEntity> getBlockEntityType() {
        return BronzePlumbing.SAFETY_SHOWER.type().get();
    }
}
