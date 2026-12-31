package com.more_recipes.even_more_recipes.fitting;

import java.util.Set;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

/** A part that goes into a machine: one per slot, and it may wear out (its durability counts finished runs). */
public class FittingItem extends Item {

    private final String slot;
    private final float speedFactor;
    private final float yieldFactor;
    private final Set<String> machines;

    public FittingItem(Properties properties, String slot, float speedFactor, float yieldFactor, Set<String> machines) {
        super(properties);
        this.slot = slot;
        this.speedFactor = speedFactor;
        this.yieldFactor = yieldFactor;
        this.machines = machines;
    }

    public String slot() {
        return slot;
    }

    public float speedFactor() {
        return speedFactor;
    }

    public float yieldFactor() {
        return yieldFactor;
    }

    public Set<String> machines() {
        return machines;
    }

    public boolean fits(Block block) {
        return machines.contains(Fittings.machineId(block));
    }

    static String idOf(Block block) {
        return BuiltInRegistries.BLOCK.getKey(block).getPath();
    }
}
