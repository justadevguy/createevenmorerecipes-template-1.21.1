package com.more_recipes.even_more_recipes.oilworks.gaswell;

import com.more_recipes.even_more_recipes.oilworks.sources.OilSources;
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

/** The Gas Wellhead: a passive well head over a gas pocket with an 8000 mB drain-only tank. No Pumpjack. */
public class GasWellheadBlock extends Block implements IBE<GasWellheadBlockEntity> {

    public GasWellheadBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        if (!stack.isEmpty() && FluidUtil.interactWithFluidHandler(player, hand, level, pos, hit.getDirection()))
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    public Class<GasWellheadBlockEntity> getBlockEntityClass() {
        return GasWellheadBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends GasWellheadBlockEntity> getBlockEntityType() {
        return OilSources.GAS_WELLHEAD.type().get();
    }
}
