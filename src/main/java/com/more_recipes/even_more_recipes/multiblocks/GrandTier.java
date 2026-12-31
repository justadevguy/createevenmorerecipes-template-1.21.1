package com.more_recipes.even_more_recipes.multiblocks;

import net.minecraft.ChatFormatting;

/**
 * Progression tiers for the Grand Multiblocks (Carbon Steel sits between Titanium and Blazesteel). Keeps {@code industry3/frame/} completely untouched.
 */
public enum GrandTier {
    FRONTIER("frontier", "Frontier", 1, 1, 1, 0xFF9C7A54, ChatFormatting.GOLD),
    CAST_IRON("cast_iron", "Cast Iron", 2, 2, 1, 0xFF565B63, ChatFormatting.GRAY),
    STEEL("steel", "Steel", 4, 4, 2, 0xFF6B7785, ChatFormatting.AQUA),
    TITANIUM("titanium", "Titanium", 8, 8, 4, 0xFF9DB0B8, ChatFormatting.WHITE),
    CARBON_STEEL("carbon_steel", "Carbon Steel", 12, 12, 6, 0xFF3C4C6C, ChatFormatting.BLUE),
    BLAZESTEEL("blazesteel", "Blazesteel", 16, 16, 8, 0xFFD96432, ChatFormatting.LIGHT_PURPLE),
    // Cryosteel chat 2: appended after Blazesteel so ordinals don't move.
    CRYOSTEEL("cryosteel", "Cryosteel", 20, 20, 10, 0xFFA8DCF0, ChatFormatting.AQUA);

    public final String id;
    public final String displayName;
    public final int batchFactor;
    public final int tankFactor;
    public final int speedFactor;
    public final int colour;
    public final ChatFormatting formatting;

    GrandTier(String id, String displayName, int batchFactor, int tankFactor, int speedFactor, int colour,
            ChatFormatting formatting) {
        this.id = id;
        this.displayName = displayName;
        this.batchFactor = batchFactor;
        this.tankFactor = tankFactor;
        this.speedFactor = speedFactor;
        this.colour = colour;
        this.formatting = formatting;
    }
}
