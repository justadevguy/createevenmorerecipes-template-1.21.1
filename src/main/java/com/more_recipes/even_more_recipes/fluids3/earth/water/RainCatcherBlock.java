package com.more_recipes.even_more_recipes.fluids3.earth.water;

import com.more_recipes.even_more_recipes.fluids3.earth.Water;
import com.more_recipes.even_more_recipes.fluids3.Tiered;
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

/** The Rain Catcher: a copper funnel that collects Rain Water into a drain-only tank (see {@link RainCatcherBlockEntity}). */
public class RainCatcherBlock extends Block implements IBE<RainCatcherBlockEntity>, Tiered {

    private final boolean compressed;

    public RainCatcherBlock(Properties properties, boolean compressed) {
        super(properties);
        this.compressed = compressed;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        if (!stack.isEmpty() && FluidUtil.interactWithFluidHandler(player, hand, level, pos, hit.getDirection()))
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    public boolean compressedTier() {
        return compressed;
    }

    @Override
    public Class<RainCatcherBlockEntity> getBlockEntityClass() {
        return RainCatcherBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends RainCatcherBlockEntity> getBlockEntityType() {
        return compressed ? Water.RAIN_BARREL.type().get() : Water.RAIN_CATCHER.type().get();
    }
}
