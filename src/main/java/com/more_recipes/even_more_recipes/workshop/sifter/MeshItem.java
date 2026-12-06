package com.more_recipes.even_more_recipes.workshop.sifter;

import com.more_recipes.even_more_recipes.hardware.HardwareRepairs;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** A Kinetic Sifter mesh: repairable at the Trip Anvil with its material's part ({@link HardwareRepairs}). */
public class MeshItem extends Item {

    public MeshItem(Item.Properties properties) {
        super(properties);
    }

    @Override
    public boolean isValidRepairItem(ItemStack toRepair, ItemStack repair) {
        return HardwareRepairs.isRepairMaterial(toRepair, repair) || super.isValidRepairItem(toRepair, repair);
    }
}
