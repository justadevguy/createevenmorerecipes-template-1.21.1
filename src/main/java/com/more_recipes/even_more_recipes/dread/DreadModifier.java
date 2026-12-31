package com.more_recipes.even_more_recipes.dread;

import java.util.Locale;

import net.minecraft.network.chat.Component;

/** The random modifiers of Dread mobs. A mob's set is a bit mask in its persistent data. */
public enum DreadModifier {
    SHIELDED, EXPLOSIVE, SWIFT, VAMPIRIC, SPLITTING, FROST, BLINKING, SUMMONER, THORNED, CHAINING;

    public int bit() {
        return 1 << ordinal();
    }

    public Component label() {
        return Component.translatable("createevenmorerecipes.dread.modifier." + name().toLowerCase(Locale.ROOT));
    }
}
