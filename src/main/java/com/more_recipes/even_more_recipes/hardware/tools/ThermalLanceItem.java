package com.more_recipes.even_more_recipes.hardware.tools;

import com.more_recipes.even_more_recipes.industry.Industry;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.Tiers;

/**
 * High-tier Blazesteel thermal cutting lance: mines fast and auto-smelts smeltable block drops.
 * Repaired with Blazesteel Rods.
 */
public class ThermalLanceItem extends PickaxeItem {

    public ThermalLanceItem(Properties properties) {
        super(Tiers.NETHERITE, properties);
    }

    @Override
    public boolean isValidRepairItem(ItemStack toRepair, ItemStack repair) {
        return repair.is(Industry.BLAZESTEEL_ROD.get()) || super.isValidRepairItem(toRepair, repair);
    }
}
