package com.more_recipes.even_more_recipes.trolley;

import java.util.List;

import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.CenteredSideValueBoxTransform;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringBehaviour;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/**
 * The Batch Station: a Load station that sends exact batches. It takes an empty trolley only once a whole batch of
 * matching items waits in its inventory, loads exactly that many and leaves (earlier only when the trolley is full).
 * A trolley that started a batch waits for the rest of it.
 */
public class BatchStationBlockEntity extends LoadingStationBlockEntity {

    /** The batch sizes an empty-hand click steps through. */
    public static final int[] SIZES = {8, 16, 32, 64, 128, 256, 576};

    private FilteringBehaviour filtering;
    private int sizeIndex = 3;

    public BatchStationBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        filtering = new FilteringBehaviour(this, new CenteredSideValueBoxTransform(
            (state, side) -> side == AddressedStationBlockEntity.filterSide(state))).withCallback(stack -> invalidateNetwork());
        behaviours.add(filtering);
    }

    public int size() {
        return SIZES[sizeIndex];
    }

    int stepSize() {
        sizeIndex = (sizeIndex + 1) % SIZES.length;
        setChanged();
        sendData();
        return size();
    }

    @Override
    protected boolean cargoAllowed(ItemStack stack) {
        return filtering == null || filtering.test(stack);
    }

    /** Matching items in the inventory, counted no further than {@code limit}. */
    private int waiting(IItemHandler inventory, int limit) {
        int found = 0;
        for (int slot = 0; slot < inventory.getSlots() && found < limit; slot++) {
            ItemStack stack = inventory.getStackInSlot(slot);
            if (!stack.isEmpty() && cargoAllowed(stack))
                found += stack.getCount();
        }
        return found;
    }

    @Override
    protected int acceptedCount(ItemStack stack) {
        IItemHandler inventory = inventory();
        if (routeCheck(stack) == 0 && (inventory == null || waiting(inventory, size()) < size()))
            return 0;
        return super.acceptedCount(stack);
    }

    @Override
    protected boolean passThrough() {
        return true;
    }

    @Override
    protected boolean returnsWhenIdle() {
        return false;
    }

    @Override
    protected void work() {
        IItemHandler inventory = inventory();
        if (inventory == null)
            return;
        int loaded = TrolleyItem.count(held);
        if (loaded >= size() || TrolleyItem.isFull(held)) {
            dispatch();
            return;
        }
        int missing = size() - loaded;
        if (loaded == 0 && waiting(inventory, missing) < missing)
            return;
        for (int slot = 0; slot < inventory.getSlots(); slot++) {
            ItemStack probe = inventory.extractItem(slot, Math.min(64, missing), true);
            if (probe.isEmpty() || !cargoAllowed(probe) || !TrolleyItem.mayCarry(level, held, probe))
                continue;
            int fits = probe.getCount() - TrolleyItem.insert(held, probe, true).getCount();
            if (fits <= 0)
                continue;
            ItemStack taken = inventory.extractItem(slot, fits, false);
            if (taken.isEmpty())
                continue;
            ItemStack rest = TrolleyItem.insert(held, taken, false);
            if (!rest.isEmpty())
                ItemHandlerHelper.insertItem(inventory, rest, false);
            moved++;
            notifyChange();
            return;
        }
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Batch", sizeIndex);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        sizeIndex = tag.contains("Batch") ? Math.floorMod(tag.getInt("Batch"), SIZES.length) : 3;
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.trolley.batch.size", size()))
            .withStyle(ChatFormatting.GRAY));
        return true;
    }
}
