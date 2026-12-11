package com.more_recipes.even_more_recipes.ironworks.boiler;

import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.fluids.FluidUtil;

public class PressureCookerBoilerBlock extends Block implements IBE<PressureCookerBoilerBlockEntity> {

    public PressureCookerBoilerBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
            Player player, InteractionHand hand, BlockHitResult hit) {
        if (FluidUtil.interactWithFluidHandler(player, hand, level, pos, hit.getDirection())) {
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hit);
    }

    @Override
    public Class<PressureCookerBoilerBlockEntity> getBlockEntityClass() {
        return PressureCookerBoilerBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends PressureCookerBoilerBlockEntity> getBlockEntityType() {
        return PressureCookerBoilers.PRESSURE_COOKER_BOILER_BE.get();
    }
}
