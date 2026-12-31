package com.more_recipes.even_more_recipes.travel.rope;

import net.minecraft.world.item.Item;

/** A carrier waiting to be hung on a Ropeway Drive Station. */
public class CarrierItem extends Item {

    public final CarrierTier tier;

    public CarrierItem(Properties properties, CarrierTier tier) {
        super(properties);
        this.tier = tier;
    }
}
