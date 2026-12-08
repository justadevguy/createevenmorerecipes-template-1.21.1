package com.more_recipes.even_more_recipes.quartz.ender;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * The Ender Receptacle (Quartz Q9): nine slots that only ever give items out. Pipes, funnels and arms may take from it
 * ({@link #outputHandler()}); nothing can be put in from outside. The only way in is {@link #receive}, called by a
 * machine fitted with a bound Ender Tuning Crystal (see {@link EnderRouting}).
 */
public class EnderReceptacleBlockEntity extends BlockEntity {

    public static final int SLOTS = 9;

    private final ItemStackHandler inventory = new ItemStackHandler(SLOTS) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };
    private final IItemHandler outputOnly = new OutputOnly();

    public EnderReceptacleBlockEntity(net.minecraft.world.level.block.entity.BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    /** The extract-only view for the item capability. */
    public IItemHandler outputHandler() {
        return outputOnly;
    }

    /** The raw inventory (comparator, dropping, tests). */
    public ItemStackHandler inventory() {
        return inventory;
    }

    /**
     * Puts as much of {@code items} into the slots as fits and returns what is left (new stacks; the arguments are not
     * changed). With {@code simulate} nothing changes, but the stacks still compete for the same slots as they would
     * for real (tried on a copy).
     */
    public List<ItemStack> receive(List<ItemStack> items, boolean simulate) {
        ItemStackHandler target = inventory;
        if (simulate) {
            target = new ItemStackHandler(SLOTS);
            for (int i = 0; i < SLOTS; i++)
                target.setStackInSlot(i, inventory.getStackInSlot(i).copy());
        }
        List<ItemStack> left = new ArrayList<>();
        boolean any = false;
        for (ItemStack stack : items) {
            if (stack.isEmpty())
                continue;
            ItemStack rest = ItemHandlerHelper.insertItemStacked(target, stack.copy(), false);
            if (rest.getCount() < stack.getCount())
                any = true;
            if (!rest.isEmpty())
                left.add(rest);
        }
        if (any && !simulate && level instanceof ServerLevel server)
            server.sendParticles(ParticleTypes.PORTAL, worldPosition.getX() + 0.5, worldPosition.getY() + 1.0,
                worldPosition.getZ() + 0.5, 6, 0.25, 0.1, 0.25, 0.3);
        return left;
    }

    /** An empty-handed click: everything goes to the player. */
    public void giveAll(Player player) {
        for (int slot = 0; slot < SLOTS; slot++) {
            ItemStack stack = inventory.getStackInSlot(slot);
            if (stack.isEmpty())
                continue;
            player.getInventory().placeItemBackInInventory(stack.copy());
            inventory.setStackInSlot(slot, ItemStack.EMPTY);
        }
    }

    public int usedSlots() {
        int used = 0;
        for (int slot = 0; slot < SLOTS; slot++)
            if (!inventory.getStackInSlot(slot).isEmpty())
                used++;
        return used;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Inventory", inventory.serializeNBT(registries));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        inventory.deserializeNBT(registries, tag.getCompound("Inventory"));
    }

    /** The inventory as seen from outside: take only. */
    private class OutputOnly implements IItemHandler {
        @Override
        public int getSlots() {
            return SLOTS;
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return inventory.getStackInSlot(slot);
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return stack;
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return inventory.extractItem(slot, amount, simulate);
        }

        @Override
        public int getSlotLimit(int slot) {
            return inventory.getSlotLimit(slot);
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return false;
        }
    }
}
