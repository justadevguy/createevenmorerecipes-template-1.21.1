package com.more_recipes.even_more_recipes.fluids.concrete;

import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.fluids.FluidUtil;

/**
 * The Formwork: a wooden mould (half a block high) that takes 250 mB of Liquid Concrete from a pipe, a Spout or a fluid
 * container. Once full it sets for 600 ticks and turns into Poured Concrete: light gray, or the colour of the dye in its
 * slot, or Reinforced Concrete with a steel rod (rebar) in the rebar slot. Right-click with a dye to load the slot, with an empty hand to take the dye back.
 */
public class FormworkBlock extends Block implements IBE<FormworkBlockEntity>, IWrenchable {

    private static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 8, 16);

    public FormworkBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        if (stack.isEmpty()) {
            if (level.isClientSide)
                return ItemInteractionResult.SUCCESS;
            withBlockEntityDo(level, pos, form -> {
                ItemStack held = form.dyeInv.getStackInSlot(0);
                if (!held.isEmpty()) {
                    player.getInventory().placeItemBackInInventory(held.copy());
                    form.dyeInv.setStackInSlot(0, ItemStack.EMPTY);
                }
                ItemStack rebar = form.rebarInv.getStackInSlot(0);
                if (!rebar.isEmpty()) {
                    player.getInventory().placeItemBackInInventory(rebar.copy());
                    form.rebarInv.setStackInSlot(0, ItemStack.EMPTY);
                }
            });
            return ItemInteractionResult.SUCCESS;
        }
        if (stack.getItem() instanceof DyeItem) {
            if (level.isClientSide)
                return ItemInteractionResult.SUCCESS;
            withBlockEntityDo(level, pos, form -> {
                ItemStack rest = form.dyeInv.insertItem(0, stack.copy(), false);
                if (!player.getAbilities().instabuild)
                    player.setItemInHand(hand, rest);
            });
            return ItemInteractionResult.SUCCESS;
        }
        if (stack.is(FormworkBlockEntity.REBAR)) {
            if (level.isClientSide)
                return ItemInteractionResult.SUCCESS;
            withBlockEntityDo(level, pos, form -> {
                ItemStack rest = form.rebarInv.insertItem(0, stack.copy(), false);
                if (!player.getAbilities().instabuild)
                    player.setItemInHand(hand, rest);
            });
            return ItemInteractionResult.SUCCESS;
        }
        if (FluidUtil.interactWithFluidHandler(player, hand, level, pos, hit.getDirection()))
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        IBE.onRemove(state, level, pos, newState);
    }

    @Override
    public Class<FormworkBlockEntity> getBlockEntityClass() {
        return FormworkBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends FormworkBlockEntity> getBlockEntityType() {
        return ConcreteWorks.FORMWORK_BE.get();
    }
}
