package com.more_recipes.even_more_recipes.logistics2.tube;

import net.minecraft.util.StringRepresentable;

/** What a Tube Port does: pull packages out of the inventory it faces and send them, or receive packages into it. */
public enum PortMode implements StringRepresentable {
    SEND("send"),
    RECEIVE("receive");

    private final String name;

    PortMode(String name) {
        this.name = name;
    }

    public PortMode other() {
        return this == SEND ? RECEIVE : SEND;
    }

    @Override
    public String getSerializedName() {
        return name;
    }
}
