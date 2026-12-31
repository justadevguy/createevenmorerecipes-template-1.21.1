package com.more_recipes.even_more_recipes.trolley;

import net.minecraft.util.StringRepresentable;

/** What a Loading Station does with the trolley it holds: fill it from the inventory it faces, or empty it into it. */
public enum StationMode implements StringRepresentable {
    LOAD("load"),
    UNLOAD("unload");

    private final String name;

    StationMode(String name) {
        this.name = name;
    }

    public StationMode other() {
        return this == LOAD ? UNLOAD : LOAD;
    }

    @Override
    public String getSerializedName() {
        return name;
    }
}
