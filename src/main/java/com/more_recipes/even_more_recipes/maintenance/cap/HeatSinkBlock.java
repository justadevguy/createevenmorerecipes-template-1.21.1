package com.more_recipes.even_more_recipes.maintenance.cap;

import com.more_recipes.even_more_recipes.maintenance.CapRaiser;

import net.minecraft.world.level.block.Block;

/** Heat Sink: raises the speed cap of the machines it touches by {@link #capBonus()} (the best adjacent sink counts). */
public class HeatSinkBlock extends Block implements CapRaiser {

    private final float capBonus;

    public HeatSinkBlock(Properties properties, float capBonus) {
        super(properties);
        this.capBonus = capBonus;
    }

    @Override
    public float capBonus() {
        return capBonus;
    }
}
