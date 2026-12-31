package com.more_recipes.even_more_recipes.travel.zip;

import com.more_recipes.even_more_recipes.homestead.traversal.ZiplinePulleyItem;
import com.simibubi.create.content.equipment.armor.BacktankUtil;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** A pulley with a motor: climbs any cable. A worn Copper Backtank pays for the ride instead of its durability. */
public class PoweredPulleyItem extends ZiplinePulleyItem {

    public static final int RIDES_PER_BACKTANK = 100;

    public PoweredPulleyItem(Properties properties) {
        super(properties);
    }

    @Override
    protected boolean powered() {
        return true;
    }

    @Override
    protected void wear(Player player, ItemStack stack) {
        if (!BacktankUtil.canAbsorbDamage(player, RIDES_PER_BACKTANK))
            super.wear(player, stack);
    }
}
