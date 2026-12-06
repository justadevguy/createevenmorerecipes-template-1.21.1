package com.more_recipes.even_more_recipes.fabrication.stamping;

import com.more_recipes.even_more_recipes.hardware.HardwareRepairs;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * A Stamping Press die: repairable at the Trip Anvil with Iron Offcuts ({@link HardwareRepairs}). A die has a family
 * (plate, frame, shell or rail) and a material (Iron, Cast Iron): a stamping recipe names a die by id, and any die of
 * that die's family does the job ({@link #sameFamily}), so a Cast Iron Plate Die runs every recipe of the Plate Die.
 */
public class DieItem extends Item {

    private final String family;

    public DieItem(Item.Properties properties, String family) {
        super(properties);
        this.family = family;
    }

    /** "plate", "frame", "shell" or "rail". */
    public String family() {
        return family;
    }

    /** True when {@code fitted} is a die of the same family as {@code named} (a recipe's die); any other item never is. */
    public static boolean sameFamily(Item named, Item fitted) {
        if (named == fitted)
            return true;
        return named instanceof DieItem a && fitted instanceof DieItem b && a.family.equals(b.family);
    }

    @Override
    public boolean isValidRepairItem(ItemStack toRepair, ItemStack repair) {
        return HardwareRepairs.isRepairMaterial(toRepair, repair) || super.isValidRepairItem(toRepair, repair);
    }
}
