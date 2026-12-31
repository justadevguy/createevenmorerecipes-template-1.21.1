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
 * A Demand Station. It only takes a trolley while it {@link #wants() wants} one, so it never steals one from the line.
 * Load mode wants an empty trolley once its inventory holds at least the amount of matching items; Unload mode wants a
 * loaded trolley with matching cargo while the inventory holds less than the amount. Redstone pauses both.
 */
public class DemandStationBlockEntity extends LoadingStationBlockEntity {

    /** The amounts an empty-hand click steps through. */
    public static final int[] AMOUNTS = {1, 8, 16, 32, 64, 128, 256, 576};

    private FilteringBehaviour filtering;
    private int amountIndex = 2;
    private int priority;
    /** Game time it first asked (0 = not asking); the Dispatch Controller serves the longest wait first. */
    private long wantingSince;

    public DemandStationBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        filtering = new FilteringBehaviour(this, new CenteredSideValueBoxTransform(
            (state, side) -> side == AddressedStationBlockEntity.filterSide(state))).withCallback(stack -> invalidateNetwork());
        behaviours.add(filtering);
    }

    public int amount() {
        return AMOUNTS[amountIndex];
    }

    public int priority() {
        return priority;
    }

    int stepThreshold() {
        amountIndex = (amountIndex + 1) % AMOUNTS.length;
        setChanged();
        sendData();
        return amount();
    }

    /** Sets the priority; the level it already has clears it. Returns the new one. */
    int setPriority(int level) {
        priority = priority == level ? 0 : level;
        setChanged();
        sendData();
        return priority;
    }

    /** Whether it is asking for a trolley right now. */
    public boolean wants() {
        if (holdsTrolley() || isReserved() || level.hasNeighborSignal(worldPosition))
            return false;
        IItemHandler inventory = inventory();
        if (inventory == null)
            return false;
        int found = 0;
        for (int slot = 0; slot < inventory.getSlots() && found < amount(); slot++) {
            ItemStack stack = inventory.getStackInSlot(slot);
            if (!stack.isEmpty() && cargoAllowed(stack))
                found += stack.getCount();
        }
        return mode() == StationMode.LOAD ? found >= amount() : found < amount();
    }

    /** Whether this trolley would satisfy the request (a routed trolley has other business). */
    public boolean wantsTrolley(ItemStack trolley) {
        if (TankerTrolleyItem.is(trolley) || Routes.routed(trolley))
            return false;
        IItemHandler inventory = inventory();
        if (inventory == null)
            return false;
        if (mode() == StationMode.LOAD) {
            if (!TrolleyItem.isEmpty(trolley))
                return false;
            for (int slot = 0; slot < inventory.getSlots(); slot++) {
                ItemStack probe = inventory.extractItem(slot, 1, true);
                if (!probe.isEmpty() && cargoAllowed(probe) && TrolleyItem.mayCarry(level, trolley, probe))
                    return true;
            }
            return false;
        }
        for (ItemStack cargo : TrolleyItem.cargo(trolley))
            if (!cargo.isEmpty() && unloadAllowed(trolley, cargo))
                return ItemHandlerHelper.insertItem(inventory, cargo.copyWithCount(1), true).isEmpty();
        return false;
    }

    /** Remembers when the request began; returns that game time. */
    long wantingSince() {
        if (wantingSince == 0)
            wantingSince = level.getGameTime();
        return wantingSince;
    }

    void stopWanting() {
        wantingSince = 0;
    }

    /** A trolley that was not sent here is only taken while it is asking. */
    @Override
    protected int acceptedCount(ItemStack stack) {
        if (routeCheck(stack) == 0 && !wants())
            return 0;
        return super.acceptedCount(stack);
    }

    @Override
    protected boolean passThrough() {
        return true;
    }

    @Override
    protected boolean cargoAllowed(ItemStack stack) {
        return filtering == null || filtering.test(stack);
    }

    @Override
    protected boolean unloadsHere(ItemStack trolley, ItemStack cargo) {
        return cargoAllowed(cargo);
    }

    @Override
    protected boolean addressAccepted(ItemStack trolley) {
        return true;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Amount", amountIndex);
        tag.putInt("Priority", priority);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        amountIndex = tag.contains("Amount") ? Math.floorMod(tag.getInt("Amount"), AMOUNTS.length) : 2;
        priority = tag.getInt("Priority");
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.trolley.demand."
            + (mode() == StationMode.LOAD ? "load" : "unload"), amount())).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.literal("    ").append(PriorityTagItem.describe(priority)));
        return true;
    }
}
