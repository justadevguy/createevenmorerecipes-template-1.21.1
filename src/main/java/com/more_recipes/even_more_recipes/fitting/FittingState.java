package com.more_recipes.even_more_recipes.fitting;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import com.simibubi.create.foundation.utility.CreateLang;
import net.minecraft.ChatFormatting;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;

/** The fittings of one machine; its block entity saves them, ticks nothing and asks for the factors. */
public final class FittingState {

    private static final String TAG = "Fittings";

    private final BlockEntity owner;
    private final List<ItemStack> parts = new ArrayList<>();
    private String machine;

    public FittingState(BlockEntity owner) {
        this.owner = owner;
    }

    private String machine() {
        if (machine == null)
            machine = Fittings.machineId(owner.getBlockState().getBlock());
        return machine;
    }

    public boolean isEmpty() {
        return parts.isEmpty();
    }

    public float speedFactor() {
        float factor = 1;
        for (ItemStack part : parts)
            factor *= ((FittingItem) part.getItem()).speedFactor();
        return factor;
    }

    public float yieldFactor() {
        float factor = 1;
        for (ItemStack part : parts)
            factor *= ((FittingItem) part.getItem()).yieldFactor();
        return factor;
    }

    private boolean has(String slot) {
        for (ItemStack part : parts)
            if (((FittingItem) part.getItem()).slot().equals(slot))
                return true;
        return false;
    }

    /** The first slot this machine cannot work without and has nothing in, or null. */
    public String missing() {
        if (Fittings.REQUIRED.isEmpty())
            return null;
        for (String slot : Fittings.REQUIRED.getOrDefault(machine(), Set.of()))
            if (!has(slot))
                return slot;
        return null;
    }

    boolean fits(FittingItem item) {
        return item.fits(owner.getBlockState().getBlock());
    }

    /** Puts one of {@code stack} in; false if its slot is taken. */
    public boolean fit(ItemStack stack) {
        if (has(((FittingItem) stack.getItem()).slot()))
            return false;
        parts.add(stack.copyWithCount(1));
        changed();
        return true;
    }

    public ItemStack removeLast() {
        if (parts.isEmpty())
            return ItemStack.EMPTY;
        ItemStack part = parts.removeLast();
        changed();
        return part;
    }

    /** {@code runs} finished runs of wear; a worn-out part breaks. */
    public void used(int runs) {
        if (parts.isEmpty())
            return;
        boolean broke = parts.removeIf(part -> {
            if (!part.isDamageableItem())
                return false;
            part.setDamageValue(part.getDamageValue() + runs);
            return part.getDamageValue() >= part.getMaxDamage();
        });
        if (broke && owner.getLevel() != null)
            owner.getLevel().playSound(null, owner.getBlockPos(), SoundEvents.ITEM_BREAK, SoundSource.BLOCKS, 0.8f, 1f);
        owner.setChanged();
        if (broke)
            changed();
    }

    private void changed() {
        owner.setChanged();
        if (owner.getLevel() != null && !owner.getLevel().isClientSide)
            owner.getLevel().sendBlockUpdated(owner.getBlockPos(), owner.getBlockState(), owner.getBlockState(), 2);
    }

    public void drop() {
        for (ItemStack part : parts)
            Containers.dropItemStack(owner.getLevel(), owner.getBlockPos().getX() + 0.5, owner.getBlockPos().getY() + 0.5,
                owner.getBlockPos().getZ() + 0.5, part);
        parts.clear();
    }

    public void write(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag list = new ListTag();
        for (ItemStack part : parts)
            list.add(part.save(registries));
        tag.put(TAG, list);
    }

    public void read(CompoundTag tag, HolderLookup.Provider registries) {
        parts.clear();
        for (Tag entry : tag.getList(TAG, Tag.TAG_COMPOUND))
            ItemStack.parse(registries, entry).filter(stack -> stack.getItem() instanceof FittingItem).ifPresent(parts::add);
    }

    /** One goggle line per part, with what is left of it, and one for a missing part. */
    public void goggles(List<Component> tooltip) {
        for (ItemStack part : parts) {
            Component left = part.isDamageableItem()
                ? Component.translatable(Fittings.KEY + "left", part.getHoverName(), part.getMaxDamage() - part.getDamageValue())
                : part.getHoverName();
            CreateLang.builder().add(left.copy().withStyle(ChatFormatting.GRAY)).forGoggles(tooltip, 1);
        }
        String slot = missing();
        if (slot != null)
            CreateLang.builder().add(Fittings.needs(slot).withStyle(ChatFormatting.RED)).forGoggles(tooltip, 1);
    }
}
