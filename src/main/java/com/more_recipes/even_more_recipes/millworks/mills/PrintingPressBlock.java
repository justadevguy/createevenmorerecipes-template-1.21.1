package com.more_recipes.even_more_recipes.millworks.mills;

import com.simibubi.create.content.kinetics.base.KineticBlock;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * The Printing Press: a flatbed press turned by a shaft from below. Right-click with a template, blank or ink puts it in
 * its slot; an empty hand takes the printed copies (or, with none, the inputs).
 */
public class PrintingPressBlock extends KineticBlock implements IBE<PrintingPressBlockEntity> {

    public PrintingPressBlock(Properties properties) {
        super(properties);
    }

    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        return face == Direction.DOWN;
    }

    @Override
    public Axis getRotationAxis(BlockState state) {
        return Axis.Y;
    }

    @Override
    public Class<PrintingPressBlockEntity> getBlockEntityClass() {
        return PrintingPressBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends PrintingPressBlockEntity> getBlockEntityType() {
        return MillMachines.PRINTING_PRESS_BE.get();
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide)
            return stack.isEmpty() || PrintingPressBlockEntity.slotFor(stack) >= 0 ? ItemInteractionResult.SUCCESS
                : ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        PrintingPressBlockEntity press = getBlockEntity(level, pos);
        if (press == null)
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (stack.isEmpty()) {
            if (!takeAll(press.outputs, player))
                for (ItemStackHandler inv : new ItemStackHandler[] {press.template, press.blank, press.ink})
                    takeAll(inv, player);
            press.notifyUpdate();
            return ItemInteractionResult.SUCCESS;
        }
        int slot = PrintingPressBlockEntity.slotFor(stack);
        if (slot < 0)
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        ItemStackHandler target = press.inventory(slot);
        ItemStack remainder = ItemHandlerHelper.insertItem(target, stack.copy(), false);
        if (remainder.getCount() == stack.getCount())
            return ItemInteractionResult.SUCCESS;
        if (!player.isCreative())
            player.setItemInHand(hand, remainder);
        press.notifyUpdate();
        return ItemInteractionResult.SUCCESS;
    }

    private static boolean takeAll(ItemStackHandler inv, Player player) {
        boolean any = false;
        for (int slot = 0; slot < inv.getSlots(); slot++) {
            ItemStack inSlot = inv.getStackInSlot(slot);
            if (inSlot.isEmpty())
                continue;
            any = true;
            player.getInventory().placeItemBackInInventory(inSlot.copy());
            inv.setStackInSlot(slot, ItemStack.EMPTY);
        }
        return any;
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }
}
