package com.more_recipes.even_more_recipes.frontier.galvanizing;

import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * The Galvanizing Vat (see {@link GalvanizingVatBlockEntity}): an open iron tub on a short andesite frame, heated from
 * below. An empty-handed click takes the output buffer; a held item the vat can use (zinc to melt, a part to dip) is
 * put in by hand.
 */
public class GalvanizingVatBlock extends Block implements IBE<GalvanizingVatBlockEntity>, IWrenchable {

    /** The tub: legs are covered by the same box, the top is open in the model but a full shape is fine for walking. */
    private static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 15, 16);

    public GalvanizingVatBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hitResult) {
        if (stack.isEmpty())
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (level.isClientSide)
            return ItemInteractionResult.SUCCESS;
        boolean[] inserted = {false};
        withBlockEntityDo(level, pos, vat -> {
            IItemHandler handler = vat.itemHandler();
            ItemStack rest = stack.copy();
            for (int slot = 0; slot < GalvanizingVatBlockEntity.INPUT_SLOTS && !rest.isEmpty(); slot++)
                rest = handler.insertItem(slot, rest, false);
            if (rest.getCount() != stack.getCount()) {
                inserted[0] = true;
                if (!player.getAbilities().instabuild)
                    stack.setCount(rest.getCount());
            }
        });
        if (!inserted[0])
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        level.playSound(null, pos, SoundEvents.LAVA_POP, SoundSource.BLOCKS, 0.3f, 1.2f);
        return ItemInteractionResult.SUCCESS;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
                                               BlockHitResult hitResult) {
        if (level.isClientSide)
            return InteractionResult.SUCCESS;
        withBlockEntityDo(level, pos, vat -> {
            ItemStackHandler inv = vat.outputInv;
            for (int slot = 0; slot < inv.getSlots(); slot++) {
                ItemStack inSlot = inv.getStackInSlot(slot);
                if (inSlot.isEmpty())
                    continue;
                player.getInventory().placeItemBackInInventory(inSlot.copy());
                inv.setStackInSlot(slot, ItemStack.EMPTY);
            }
        });
        return InteractionResult.SUCCESS;
    }

    /** The heater below may have changed its heat: look again on the next tick. */
    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean isMoving) {
        super.neighborChanged(state, level, pos, block, fromPos, isMoving);
        if (!level.isClientSide)
            withBlockEntityDo(level, pos, GalvanizingVatBlockEntity::requestHeatScan);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        IBE.onRemove(state, level, pos, newState);
    }

    @Override
    public Class<GalvanizingVatBlockEntity> getBlockEntityClass() {
        return GalvanizingVatBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends GalvanizingVatBlockEntity> getBlockEntityType() {
        return GalvanizingVats.VAT_BE.get();
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }
}
