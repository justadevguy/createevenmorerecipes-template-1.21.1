package com.more_recipes.even_more_recipes.gasworks.spray;

import com.more_recipes.even_more_recipes.gasworks.Gasworks;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.fluids.FluidUtil;

/** Holds a paint and a propellant; right-click with a Spray Can to fill it. */
public class AerosolCannerBlock extends Block implements EntityBlock {

    public AerosolCannerBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof AerosolCannerBlockEntity canner))
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (stack.getItem() instanceof SprayCanItem) {
            if (!level.isClientSide)
                canner.fill(stack);
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        return FluidUtil.interactWithFluidHandler(player, hand, canner.handler())
            ? ItemInteractionResult.sidedSuccess(level.isClientSide)
            : ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new AerosolCannerBlockEntity(Gasworks.CANNER_BE.get(), pos, state);
    }
}
