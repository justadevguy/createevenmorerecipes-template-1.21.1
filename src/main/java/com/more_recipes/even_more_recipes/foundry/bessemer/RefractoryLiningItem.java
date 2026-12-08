package com.more_recipes.even_more_recipes.foundry.bessemer;

import net.minecraft.world.item.Item;

/**
 * A lining for the Bessemer Converter: right-click the converter to set its lining to {@link #blows()} blows. The
 * Refractory Lining gives 8; the Quartz Refractory Lining (Quartz update) gives 32.
 */
public class RefractoryLiningItem extends Item {

    private final int blows;

    public RefractoryLiningItem(Properties properties, int blows) {
        super(properties);
        this.blows = blows;
    }

    /** How many blows this lining lasts. */
    public int blows() {
        return blows;
    }
}
