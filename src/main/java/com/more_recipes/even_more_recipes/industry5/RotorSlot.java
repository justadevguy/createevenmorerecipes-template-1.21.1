package com.more_recipes.even_more_recipes.industry5;

import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

/** The rotor a turbine carries: empty, a balanced RotorItem, or the unbalanced rotor a worn out one became (no bonus). */
public final class RotorSlot {

    /** Vibration reading of a worn out rotor; a sound rotor reads 1 (new) to 14 (nearly worn out). */
    public static final int WORN_VIBRATION = 15;

    private ItemStack stack = ItemStack.EMPTY;

    public ItemStack stack() {
        return stack;
    }

    public boolean isEmpty() {
        return stack.isEmpty();
    }

    public void set(ItemStack rotor) {
        stack = rotor;
    }

    /** Factor on the turbine's stress capacity. */
    public float factor() {
        return stack.getItem() instanceof RotorItem rotor ? 1 + rotor.bonus() : 1;
    }

    public int vibration() {
        if (stack.isEmpty())
            return 0;
        if (!(stack.getItem() instanceof RotorItem))
            return WORN_VIBRATION;
        return 1 + 13 * stack.getDamageValue() / Math.max(1, stack.getMaxDamage());
    }

    /**
     * Call every server tick of a running turbine: one point of wear a second.
     *
     * @return true when the vibration reading changed (sync it), after wearing out also the factor
     */
    public boolean wear(Level level, BlockPos pos) {
        if (!(stack.getItem() instanceof RotorItem rotor) || (level.getGameTime() + pos.hashCode()) % 20 != 0)
            return false;
        int before = vibration();
        int damage = stack.getDamageValue() + 1;
        if (damage >= stack.getMaxDamage())
            stack = new ItemStack(rotor.worn());
        else
            stack.setDamageValue(damage);
        return vibration() != before;
    }

    public void write(CompoundTag tag, HolderLookup.Provider registries) {
        if (!stack.isEmpty())
            tag.put("Rotor", stack.save(registries));
    }

    public void read(CompoundTag tag, HolderLookup.Provider registries) {
        stack = tag.contains("Rotor") ? ItemStack.parseOptional(registries, tag.getCompound("Rotor")) : ItemStack.EMPTY;
    }

    public void addGoggleLine(List<Component> tooltip) {
        if (stack.isEmpty())
            return;
        String key = "createevenmorerecipes.rotor.";
        Component line = stack.getItem() instanceof RotorItem
            ? Component.translatable(key + "fitted", stack.getHoverName(), 100 - 100 * stack.getDamageValue() / Math.max(1, stack.getMaxDamage()))
                .withStyle(ChatFormatting.AQUA)
            : Component.translatable(key + "worn").withStyle(ChatFormatting.RED);
        tooltip.add(Component.literal("    ").append(line));
    }

    /** The turbine was broken: the rotor falls out. */
    public void drop(Level level, BlockPos pos) {
        if (level != null && !level.isClientSide && !stack.isEmpty())
            Block.popResource(level, pos, stack);
        stack = ItemStack.EMPTY;
    }
}
