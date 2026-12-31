package com.more_recipes.even_more_recipes.logext.vault;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * Saves vault inventories whose stacks went past 99 (a Vault Stack holds up to 8x a stack): Minecraft's item codec only
 * writes counts 1 to 99, so such a stack is saved with count 99 plus a {@code BigCount} int that {@link #fixCounts} puts back
 * after loading. Handlers without an overfull stack use the normal NeoForge save, byte for byte.
 */
public final class VaultInvIO {

    public static final String BIG_COUNT = "BigCount";
    private static final int CODEC_MAX = 99;

    private VaultInvIO() {}

    public static boolean hasOverfull(ItemStackHandler handler) {
        for (int slot = 0; slot < handler.getSlots(); slot++)
            if (handler.getStackInSlot(slot).getCount() > CODEC_MAX)
                return true;
        return false;
    }

    /** Same format as {@code ItemStackHandler.serializeNBT}, with BigCount on the stacks that need it. */
    public static CompoundTag save(ItemStackHandler handler, HolderLookup.Provider registries) {
        ListTag items = new ListTag();
        for (int slot = 0; slot < handler.getSlots(); slot++) {
            ItemStack stack = handler.getStackInSlot(slot);
            if (stack.isEmpty())
                continue;
            CompoundTag tag = new CompoundTag();
            tag.putInt("Slot", slot);
            int count = stack.getCount();
            CompoundTag saved = (CompoundTag) (count > CODEC_MAX ? stack.copyWithCount(CODEC_MAX) : stack).save(registries, tag);
            if (count > CODEC_MAX)
                saved.putInt(BIG_COUNT, count);
            items.add(saved);
        }
        CompoundTag nbt = new CompoundTag();
        nbt.put("Items", items);
        nbt.putInt("Size", handler.getSlots());
        return nbt;
    }

    /** After {@code deserializeNBT}: restore the counts that were saved as BigCount. */
    public static void fixCounts(ItemStackHandler handler, CompoundTag nbt) {
        ListTag items = nbt.getList("Items", Tag.TAG_COMPOUND);
        for (int i = 0; i < items.size(); i++) {
            CompoundTag tag = items.getCompound(i);
            if (!tag.contains(BIG_COUNT))
                continue;
            int slot = tag.getInt("Slot");
            if (slot >= 0 && slot < handler.getSlots() && !handler.getStackInSlot(slot).isEmpty())
                handler.getStackInSlot(slot).setCount(tag.getInt(BIG_COUNT));
        }
    }
}
