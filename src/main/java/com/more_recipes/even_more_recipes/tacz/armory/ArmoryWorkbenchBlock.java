package com.more_recipes.even_more_recipes.tacz.armory;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * The Armory Workbench: a repair bench for Armory weapons and tools. Hold the worn item in the main hand and its repair
 * material in the off hand, then click: one material restores {@link #REPAIR_FRACTION} of the item's durability.
 * Any item with a repair material works (swords by tier, the dies and end mills by their metal's bolts).
 */
public class ArmoryWorkbenchBlock extends Block {
    public static final float REPAIR_FRACTION = 0.25f;
    private static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 14, 16);

    public ArmoryWorkbenchBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        if (hand != InteractionHand.MAIN_HAND || !stack.isDamaged())
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        ItemStack material = player.getOffhandItem();
        if (material.isEmpty() || !stack.getItem().isValidRepairItem(stack, material))
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (!level.isClientSide) {
            int restore = Math.max(1, Math.round(stack.getMaxDamage() * REPAIR_FRACTION));
            stack.setDamageValue(Math.max(0, stack.getDamageValue() - restore));
            if (!player.isCreative())
                material.shrink(1);
            level.playSound(null, pos, SoundEvents.ANVIL_USE, SoundSource.BLOCKS, 0.4f, 1.4f);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }
}
