package com.more_recipes.even_more_recipes.measuring.panel;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;

/**
 * One linked source of a panel slot. An empty {@code label} shows the source block's name; with {@code scaled} a dial
 * reading is shown as {@code min..max} in {@code unit} instead of the source's own digits.
 */
public record Link(BlockPos pos, String label, boolean scaled, float min, float max, String unit) {

    public static final int MAX_TEXT = 16;

    public static Link of(BlockPos pos, String label) {
        return new Link(pos, clip(label), false, 0, 100, "");
    }

    public static String clip(String text) {
        return text.length() > MAX_TEXT ? text.substring(0, MAX_TEXT) : text;
    }

    CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putLong("Pos", pos.asLong());
        tag.putString("Label", label);
        tag.putBoolean("Scaled", scaled);
        tag.putFloat("Min", min);
        tag.putFloat("Max", max);
        tag.putString("Unit", unit);
        return tag;
    }

    static Link load(CompoundTag tag) {
        return new Link(BlockPos.of(tag.getLong("Pos")), tag.getString("Label"), tag.getBoolean("Scaled"),
            tag.getFloat("Min"), tag.getFloat("Max"), tag.getString("Unit"));
    }
}
