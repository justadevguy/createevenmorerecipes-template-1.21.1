package com.more_recipes.even_more_recipes.fabrication.hobber;

import com.more_recipes.even_more_recipes.hardware.HardwareRepairs;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** A Gear Hobber hob: repairable at the Trip Anvil with its metal's part ({@link HardwareRepairs}). */
public class HobItem extends Item {

    public HobItem(Item.Properties properties) {
        super(properties);
    }

    @Override
    public boolean isValidRepairItem(ItemStack toRepair, ItemStack repair) {
        return HardwareRepairs.isRepairMaterial(toRepair, repair) || super.isValidRepairItem(toRepair, repair);
    }
}
