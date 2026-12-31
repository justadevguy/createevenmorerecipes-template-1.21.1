package com.more_recipes.even_more_recipes.supply.control;

import com.simibubi.create.content.logistics.BigItemStack;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/** Stacks with counts past a stack's size, as NBT. */
public final class StackRows {

    private StackRows() {}

    public static CompoundTag row(ItemStack stack, int count, HolderLookup.Provider registries) {
        CompoundTag row = new CompoundTag();
        row.put("Stack", stack.copyWithCount(1).save(registries));
        row.putInt("Count", count);
        return row;
    }

    public static ItemStack stack(CompoundTag row, HolderLookup.Provider registries) {
        return ItemStack.parseOptional(registries, row.getCompound("Stack"));
    }

    public static ListTag write(List<BigItemStack> stacks, HolderLookup.Provider registries) {
        ListTag list = new ListTag();
        for (BigItemStack entry : stacks)
            list.add(row(entry.stack, entry.count, registries));
        return list;
    }

    public static List<BigItemStack> read(ListTag list, HolderLookup.Provider registries) {
        List<BigItemStack> out = new ArrayList<>();
        for (Tag each : list) {
            ItemStack stack = stack((CompoundTag) each, registries);
            if (!stack.isEmpty())
                out.add(new BigItemStack(stack, ((CompoundTag) each).getInt("Count")));
        }
        return out;
    }
}
