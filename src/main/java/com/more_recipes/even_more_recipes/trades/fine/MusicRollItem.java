package com.more_recipes.even_more_recipes.trades.fine;

import net.minecraft.world.item.Item;

/** A punched music roll for the Barrel Organ: {@link #tune} indexes {@link OrganTunes#NAMES}. */
public class MusicRollItem extends Item {

    private final int tune;

    public MusicRollItem(Properties properties, int tune) {
        super(properties);
        this.tune = tune;
    }

    public int tune() {
        return tune;
    }
}
