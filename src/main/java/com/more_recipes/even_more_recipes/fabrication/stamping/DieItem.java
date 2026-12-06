package com.more_recipes.even_more_recipes.fabrication.stamping;

import com.more_recipes.even_more_recipes.hardware.HardwareRepairs;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** A Stamping Press die: repairable at the Trip Anvil with Iron Offcuts ({@link HardwareRepairs}). */
public class DieItem extends Item {

    public DieItem(Item.Properties properties) {
        super(properties);
    }

    @Override
    public boolean isValidRepairItem(ItemStack toRepair, ItemStack repair) {
        return HardwareRepairs.isRepairMaterial(toRepair, repair) || super.isValidRepairItem(toRepair, repair);
    }
}
