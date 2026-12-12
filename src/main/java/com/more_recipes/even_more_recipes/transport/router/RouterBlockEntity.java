package com.more_recipes.even_more_recipes.transport.router;

import java.util.List;

import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;

public class RouterBlockEntity extends SmartBlockEntity {

    public final RouterKind kind;
    private final ItemStackHandler buffer;
    private int cooldown;
    private int next;

    public RouterBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, RouterKind kind) {
        super(type, pos, state);
        this.kind = kind;
        this.buffer = new ItemStackHandler(kind.slots) {
            @Override
            protected void onContentsChanged(int slot) {
                setChanged();
            }
        };
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    private Direction facing() {
        return getBlockState().getValue(RouterBlock.FACING);
    }

    /** What other blocks see through {@code side}: null when items may not be pushed through that face. */
    public IItemHandler handlerFor(Direction side) {
        if (side != null && !kind.acceptsFrom(side, facing()))
            return null;
        return new IItemHandler() {
            @Override public int getSlots() { return buffer.getSlots(); }
            @Override public ItemStack getStackInSlot(int slot) { return buffer.getStackInSlot(slot); }
            @Override public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) { return buffer.insertItem(slot, stack, simulate); }
            @Override public ItemStack extractItem(int slot, int amount, boolean simulate) { return ItemStack.EMPTY; }
            @Override public int getSlotLimit(int slot) { return buffer.getSlotLimit(slot); }
            @Override public boolean isItemValid(int slot, ItemStack stack) { return buffer.isItemValid(slot, stack); }
        };
    }

    public int comparatorSignal() {
        float fill = 0;
        boolean any = false;
        for (int slot = 0; slot < buffer.getSlots(); slot++) {
            ItemStack stack = buffer.getStackInSlot(slot);
            if (stack.isEmpty())
                continue;
            any = true;
            fill += (float) stack.getCount() / stack.getMaxStackSize();
        }
        return (int) (fill / buffer.getSlots() * 14) + (any ? 1 : 0);
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide || --cooldown > 0)
            return;
        cooldown = kind.period;
        Direction facing = facing();
        if (kind == RouterKind.OVERFLOW)
            pull(facing);
        Direction[] outs = kind.outputs(facing);
        int left = kind.perTransfer;
        for (int slot = 0; slot < buffer.getSlots() && left > 0; slot++) {
            ItemStack stack = buffer.getStackInSlot(slot);
            if (stack.isEmpty())
                continue;
            for (int tries = 0; tries < outs.length && left > 0; tries++) {
                Direction out = outs[next % outs.length];
                next = (next + 1) % outs.length;
                IItemHandler target = level.getCapability(Capabilities.ItemHandler.BLOCK, worldPosition.relative(out), out.getOpposite());
                if (target == null)
                    continue;
                ItemStack offer = buffer.extractItem(slot, Math.min(left, kind == RouterKind.BUFFER ? 8 : left), true);
                if (offer.isEmpty())
                    break;
                ItemStack rest = ItemHandlerHelper.insertItem(target, offer.copy(), false);
                int moved = offer.getCount() - rest.getCount();
                if (moved > 0) {
                    buffer.extractItem(slot, moved, false);
                    left -= moved;
                    break;
                }
            }
        }
    }

    /** The Overflow Funnel: draws from the inventory behind it while that one is 75% full or more. */
    private void pull(Direction facing) {
        if (buffer.getStackInSlot(0).getCount() >= 1)
            return;
        IItemHandler from = level.getCapability(Capabilities.ItemHandler.BLOCK, worldPosition.relative(facing.getOpposite()), facing);
        if (from == null || from.getSlots() == 0)
            return;
        float fill = 0;
        for (int slot = 0; slot < from.getSlots(); slot++) {
            ItemStack stack = from.getStackInSlot(slot);
            if (!stack.isEmpty())
                fill += (float) stack.getCount() / Math.min(from.getSlotLimit(slot), stack.getMaxStackSize());
        }
        if (fill / from.getSlots() < 0.75f)
            return;
        for (int slot = from.getSlots() - 1; slot >= 0; slot--) {
            ItemStack taken = from.extractItem(slot, kind.perTransfer, false);
            if (taken.isEmpty())
                continue;
            ItemStack rest = buffer.insertItem(0, taken, false);
            if (!rest.isEmpty())
                ItemHandlerHelper.insertItem(from, rest, false);
            return;
        }
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.put("Buffer", buffer.serializeNBT(registries));
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        buffer.deserializeNBT(registries, tag.getCompound("Buffer"));
    }

    public ItemStackHandler buffer() {
        return buffer;
    }
}
