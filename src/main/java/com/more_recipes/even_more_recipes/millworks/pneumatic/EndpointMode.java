package com.more_recipes.even_more_recipes.millworks.pneumatic;

import net.minecraft.util.StringRepresentable;

/** What a Pneumatic Tube Endpoint does with the inventory it faces. */
public enum EndpointMode implements StringRepresentable {
    EXTRACT("extract"),
    INSERT("insert");

    private final String name;

    EndpointMode(String name) {
        this.name = name;
    }

    @Override
    public String getSerializedName() {
        return name;
    }

    public EndpointMode other() {
        return this == EXTRACT ? INSERT : EXTRACT;
    }
}
