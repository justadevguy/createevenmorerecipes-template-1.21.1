package com.more_recipes.even_more_recipes.industry5;

import java.util.function.Supplier;

import net.minecraft.world.item.Item;

/** A balanced rotor: fitted to a turbine it raises the stress capacity, and it wears out by the second while the turbine runs. */
public class RotorItem extends Item {

    private final float bonus;
    private final Supplier<? extends Item> worn;

    public RotorItem(Properties properties, float bonus, Supplier<? extends Item> worn) {
        super(properties);
        this.bonus = bonus;
        this.worn = worn;
    }

    public float bonus() {
        return bonus;
    }

    /** The unbalanced rotor this one turns into when worn out. */
    public Item worn() {
        return worn.get();
    }
}
