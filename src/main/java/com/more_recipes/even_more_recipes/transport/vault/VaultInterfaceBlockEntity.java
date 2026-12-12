package com.more_recipes.even_more_recipes.transport.vault;

import java.util.List;

import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.CenteredSideValueBoxTransform;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringBehaviour;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;

public class VaultInterfaceBlockEntity extends SmartBlockEntity {

    private FilteringBehaviour filtering;

    public VaultInterfaceBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        filtering = new FilteringBehaviour(this, new CenteredSideValueBoxTransform(
            (state, side) -> state.hasProperty(VaultInterfaceBlock.FACING) && side == state.getValue(VaultInterfaceBlock.FACING).getOpposite()));
        behaviours.add(filtering);
    }

    public Direction facing() {
        return getBlockState().getValue(VaultInterfaceBlock.FACING);
    }

    /** The inventory behind the interface, or null. */
    public IItemHandler target() {
        if (level == null)
            return null;
        Direction facing = facing();
        return level.getCapability(Capabilities.ItemHandler.BLOCK, worldPosition.relative(facing), facing.getOpposite());
    }

    public boolean accepts(ItemStack stack) {
        return filtering == null || filtering.getFilter().isEmpty() || filtering.test(stack);
    }

    /** The target inventory as seen through the filter. */
    public IItemHandler filtered() {
        IItemHandler inner = target();
        if (inner == null)
            return null;
        return new IItemHandler() {
            @Override public int getSlots() { return inner.getSlots(); }
            @Override public ItemStack getStackInSlot(int slot) { return inner.getStackInSlot(slot); }
            @Override public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
                return accepts(stack) ? inner.insertItem(slot, stack, simulate) : stack;
            }
            @Override public ItemStack extractItem(int slot, int amount, boolean simulate) {
                return accepts(inner.getStackInSlot(slot)) ? inner.extractItem(slot, amount, simulate) : ItemStack.EMPTY;
            }
            @Override public int getSlotLimit(int slot) { return inner.getSlotLimit(slot); }
            @Override public boolean isItemValid(int slot, ItemStack stack) { return accepts(stack) && inner.isItemValid(slot, stack); }
        };
    }

    /** 0 to 15: with a filter, how full the inventory is of that item; without one, how full it is. */
    public int comparatorSignal() {
        IItemHandler inner = target();
        if (inner == null || inner.getSlots() == 0)
            return 0;
        boolean any = false;
        float fill = 0;
        for (int slot = 0; slot < inner.getSlots(); slot++) {
            ItemStack stack = inner.getStackInSlot(slot);
            if (stack.isEmpty() || !accepts(stack))
                continue;
            any = true;
            fill += (float) stack.getCount() / Math.min(inner.getSlotLimit(slot), stack.getMaxStackSize());
        }
        return (int) (fill / inner.getSlots() * 14) + (any ? 1 : 0);
    }
}
