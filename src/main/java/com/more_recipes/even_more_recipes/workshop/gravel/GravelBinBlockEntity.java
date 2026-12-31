package com.more_recipes.even_more_recipes.workshop.gravel;

import java.util.List;

import com.more_recipes.even_more_recipes.workshop.sifter.SifterBlockEntity;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;

/** A Gravel Bin: {@value #SLOTS} stacks of one material, and a stack at a time into a Sifter directly below. */
public class GravelBinBlockEntity extends SmartBlockEntity {

    public static final int SLOTS = 32;

    public final ItemStackHandler inventory = new ItemStackHandler(SLOTS) {
        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            if (!stack.is(GravelSupply.BIN_CONTENTS))
                return false;
            ItemStack held = held();
            return held.isEmpty() || ItemStack.isSameItemSameComponents(held, stack);
        }

        @Override
        protected void onContentsChanged(int slot) {
            if (level != null && !level.isClientSide) {
                setChanged();
                level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
            }
        }
    };

    public GravelBinBlockEntity(BlockPos pos, BlockState state) {
        super(GravelSupply.BIN_BE.get(), pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        setLazyTickRate(8);
    }

    /** The first stored stack, or empty. */
    public ItemStack held() {
        for (int slot = 0; slot < SLOTS; slot++)
            if (!inventory.getStackInSlot(slot).isEmpty())
                return inventory.getStackInSlot(slot);
        return ItemStack.EMPTY;
    }

    public int count() {
        int count = 0;
        for (int slot = 0; slot < SLOTS; slot++)
            count += inventory.getStackInSlot(slot).getCount();
        return count;
    }

    @Override
    public void lazyTick() {
        super.lazyTick();
        if (level == null || level.isClientSide || !(level.getBlockEntity(worldPosition.below()) instanceof SifterBlockEntity))
            return;
        IItemHandler sifter = level.getCapability(Capabilities.ItemHandler.BLOCK, worldPosition.below(), Direction.UP);
        if (sifter == null)
            return;
        for (int slot = SLOTS - 1; slot >= 0; slot--) {
            ItemStack stack = inventory.getStackInSlot(slot);
            if (stack.isEmpty())
                continue;
            int moved = stack.getCount() - ItemHandlerHelper.insertItem(sifter, stack.copy(), true).getCount();
            if (moved > 0)
                ItemHandlerHelper.insertItem(sifter, inventory.extractItem(slot, moved, false), false);
            return;
        }
    }

    /** Puts as much of the held stack in as fits. */
    public void deposit(ItemStack stack) {
        ItemStack left = ItemHandlerHelper.insertItem(inventory, stack.copy(), false);
        stack.shrink(stack.getCount() - left.getCount());
    }

    /** Gives the player one stack back. */
    public void take(Player player) {
        for (int slot = SLOTS - 1; slot >= 0; slot--) {
            if (inventory.getStackInSlot(slot).isEmpty())
                continue;
            player.getInventory().placeItemBackInInventory(inventory.extractItem(slot, 64, false));
            return;
        }
    }

    @Override
    public void destroy() {
        super.destroy();
        for (int slot = 0; slot < SLOTS; slot++)
            Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(),
                inventory.getStackInSlot(slot));
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        if (!clientPacket)
            tag.put("Items", inventory.serializeNBT(registries));
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        if (!clientPacket)
            inventory.deserializeNBT(registries, tag.getCompound("Items"));
    }
}
