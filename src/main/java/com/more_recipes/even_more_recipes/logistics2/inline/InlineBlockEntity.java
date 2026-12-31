package com.more_recipes.even_more_recipes.logistics2.inline;

import java.util.List;

import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/**
 * The shared half of the inline machines (Address Relabeler, Package Scanner, Order Reader). Like the Sorting
 * Manifold it stores nothing: {@code insertItem} changes the stack ({@link #process}) and hands it straight to the
 * neighbour in front, and refuses it whole while the neighbour is full, so a backed-up line stays backed up.
 * No ticker: belts, chutes, funnels, hoppers and arms feed it like any inventory.
 */
public abstract class InlineBlockEntity extends SmartBlockEntity {

    /** Inline machines feeding inline machines: stop a ring from recursing forever. */
    private static final int MAX_DEPTH = 6;
    private static int depth;

    private final IItemHandler intake = new Intake();

    protected InlineBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public static <T extends InlineBlockEntity> void registerCapabilities(RegisterCapabilitiesEvent event, BlockEntityType<T> type) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type, (be, side) -> side == be.front() ? null : ((InlineBlockEntity) be).intake);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    public Direction front() {
        return getBlockState().getValue(HorizontalDirectionalBlock.FACING);
    }

    /** Whether this machine takes the stack at all (the Order Reader only takes slips). */
    protected boolean accepts(ItemStack stack) {
        return true;
    }

    /** What leaves for this stack: the stack itself, or a changed copy. Must not change anything (it also runs as a simulation). */
    protected ItemStack process(ItemStack stack) {
        return stack;
    }

    /** Called once per stack that really went through, with the stack that came in and the one that left. */
    protected void passed(ItemStack in, ItemStack out) {}

    /** Offers the (processed) stack to the front; what comes back is what the neighbour refused. */
    private ItemStack route(ItemStack stack, boolean simulate) {
        if (level == null || level.isClientSide || stack.isEmpty() || depth >= MAX_DEPTH || !accepts(stack))
            return stack;
        Direction front = front();
        IItemHandler target = level.getCapability(Capabilities.ItemHandler.BLOCK, worldPosition.relative(front), front.getOpposite());
        if (target == null)
            return stack;
        depth++;
        try {
            ItemStack out = process(stack);
            ItemStack rest = ItemHandlerHelper.insertItemStacked(target, out, simulate);
            int moved = out.getCount() - rest.getCount();
            if (moved <= 0)
                return stack;
            if (!simulate)
                passed(stack, out);
            // What is left is counted in the units that came in (a processed stack keeps its size).
            return moved >= stack.getCount() ? ItemStack.EMPTY : stack.copyWithCount(stack.getCount() - moved);
        } finally {
            depth--;
        }
    }

    private final class Intake implements IItemHandler {

        @Override
        public int getSlots() {
            return 1;
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return ItemStack.EMPTY;
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return route(stack, simulate);
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return ItemStack.EMPTY;
        }

        @Override
        public int getSlotLimit(int slot) {
            return 64;
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return accepts(stack);
        }
    }
}
