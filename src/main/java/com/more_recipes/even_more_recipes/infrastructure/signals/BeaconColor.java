package com.more_recipes.even_more_recipes.infrastructure.signals;

import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

/** The lens colours of a Warning Beacon and the dye that picks each. */
public enum BeaconColor implements StringRepresentable {
    AMBER("amber"), RED("red"), GREEN("green"), BLUE("blue");

    private final String name;

    BeaconColor(String name) {
        this.name = name;
    }

    @Override
    public String getSerializedName() {
        return name;
    }

    /** The colour a dye selects, or null for any other item. */
    public static BeaconColor ofDye(Item item) {
        if (item == Items.ORANGE_DYE) return AMBER;
        if (item == Items.RED_DYE) return RED;
        if (item == Items.LIME_DYE) return GREEN;
        if (item == Items.BLUE_DYE) return BLUE;
        return null;
    }
}
