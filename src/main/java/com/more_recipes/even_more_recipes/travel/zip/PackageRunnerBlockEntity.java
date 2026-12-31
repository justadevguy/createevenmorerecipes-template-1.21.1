package com.more_recipes.even_more_recipes.travel.zip;

import java.util.List;

import com.simibubi.create.content.logistics.box.PackageItem;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;

/** Slot 0 waits to be sent (insert only for hoppers and funnels), slot 1 holds an arrival (extract only). */
public class PackageRunnerBlockEntity extends SmartBlockEntity {

    public static final int INTERVAL = 20;

    private final ItemStackHandler inventory = new ItemStackHandler(2) {
        @Override
        public int getSlotLimit(int slot) {
            return 1;
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return PackageItem.isPackage(stack);
        }

        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };

    private final IItemHandler exposed = new IItemHandler() {
        @Override
        public int getSlots() {
            return inventory.getSlots();
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return inventory.getStackInSlot(slot);
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return slot == 0 ? inventory.insertItem(slot, stack, simulate) : stack;
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return slot == 1 ? inventory.extractItem(slot, amount, simulate) : ItemStack.EMPTY;
        }

        @Override
        public int getSlotLimit(int slot) {
            return inventory.getSlotLimit(slot);
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return slot == 0 && inventory.isItemValid(slot, stack);
        }
    };

    public PackageRunnerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    public IItemHandler exposed() {
        return exposed;
    }

    public ItemStackHandler inventory() {
        return inventory;
    }

    ItemStack takeOutgoing() {
        return inventory.extractItem(0, 1, false);
    }

    /** Puts an arrival away; returns what did not fit. */
    ItemStack receive(ItemStack stack) {
        return inventory.insertItem(1, stack, false);
    }

    static PackageRunnerBlockEntity beside(Level level, BlockPos anchor) {
        for (Direction side : Direction.values())
            if (level.getBlockEntity(anchor.relative(side)) instanceof PackageRunnerBlockEntity runner)
                return runner;
        return null;
    }

    @Override
    public void tick() {
        super.tick();
        if (level.isClientSide || (level.getGameTime() + worldPosition.asLong()) % INTERVAL != 0
                || inventory.getStackInSlot(0).isEmpty() || level.hasNeighborSignal(worldPosition))
            return;
        for (Direction side : Direction.values()) {
            BlockPos anchor = worldPosition.relative(side);
            if (!(level.getBlockEntity(anchor) instanceof CableAnchorBlockEntity cables))
                continue;
            // Every cable is tried as a heading, so the first one that runs away from here is taken.
            for (CableAnchorBlockEntity.Link link : cables.links()) {
                CableRoute route = CableRoute.find(level, anchor, Vec3.atLowerCornerOf(link.offset()), false, true);
                if (route != null) {
                    ZiplineRideEntity.spawn(level, route, takeOutgoing(), null);
                    return;
                }
            }
        }
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.put("Inventory", inventory.serializeNBT(registries));
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        inventory.deserializeNBT(registries, tag.getCompound("Inventory"));
    }
}
