package com.more_recipes.even_more_recipes.pyro.upgrades;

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

/** Holds oxygen; while powered by redstone it speeds up the engines next to it. A bucket fills it by hand. */
public class NitrousInjectorBlock extends Block implements IBE<NitrousInjectorBlockEntity> {

    public NitrousInjectorBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        if (FluidUtil.getFluidHandler(stack).isEmpty())
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (!level.isClientSide)
            withBlockEntityDo(level, pos, be -> FluidUtil.interactWithFluidHandler(player, hand, be.fluidHandler()));
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moved) {
        IBE.onRemove(state, level, pos, newState);
    }

    @Override
    public Class<NitrousInjectorBlockEntity> getBlockEntityClass() {
        return NitrousInjectorBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends NitrousInjectorBlockEntity> getBlockEntityType() {
        return PyroUpgrades.NITROUS_BE.get();
    }
}
