package com.more_recipes.even_more_recipes.utility_alloys.materials;

import net.minecraft.world.level.material.MapColor;

/**
 * The 12 small, all-purpose utility metals and alloys added by the Utility Alloys update.
 * Each metal has a full hardware set (ingot, nugget, sheet, rod, gear, bolts, spring, wire, bushing, offcuts)
 * and storage blocks, without its own full fluid/machine tier.
 */
public enum UtilityMetal {
    WROUGHT_IRON("wrought_iron", "Wrought Iron", 0xFF7B7F85, 5.0f, 6.0f, MapColor.METAL),
    PEWTER("pewter", "Pewter", 0xFF9AA3AD, 4.0f, 5.0f, MapColor.COLOR_LIGHT_GRAY),
    BABBITT_METAL("babbitt_metal", "Babbitt Metal", 0xFFC5CCD4, 4.0f, 5.0f, MapColor.COLOR_LIGHT_GRAY),
    BRAZING_ALLOY("brazing_alloy", "Brazing Alloy", 0xFFD99A5B, 4.5f, 5.5f, MapColor.COLOR_ORANGE),
    SILICON_BRONZE("silicon_bronze", "Silicon Bronze", 0xFFB87846, 5.0f, 6.0f, MapColor.COLOR_ORANGE),
    SPRING_STEEL("spring_steel", "Spring Steel", 0xFF5D6B7E, 5.5f, 7.0f, MapColor.COLOR_GRAY),
    TOOL_STEEL("tool_steel", "Tool Steel", 0xFF474E59, 6.0f, 8.0f, MapColor.COLOR_BLACK),
    FERROSILICON("ferrosilicon", "Ferrosilicon", 0xFF6B737D, 5.5f, 6.5f, MapColor.COLOR_GRAY),
    NICHROME("nichrome", "Nichrome", 0xFF9E948C, 5.5f, 7.0f, MapColor.COLOR_LIGHT_GRAY),
    INVAR("invar", "Invar", 0xFF7B857F, 5.5f, 7.0f, MapColor.COLOR_GRAY),
    CONSTANTAN("constantan", "Constantan", 0xFFC98A68, 5.0f, 6.5f, MapColor.COLOR_ORANGE),
    TITANIUM_CARBIDE("titanium_carbide", "Titanium Carbide", 0xFF3E4452, 7.0f, 10.0f, MapColor.COLOR_BLACK),
    DUCTILE_IRON("ductile_iron", "Ductile Iron", 0xFF4A5058, 5.0f, 7.0f, MapColor.COLOR_GRAY),
    GUNMETAL("gunmetal", "Gunmetal", 0xFF7A5C3E, 5.0f, 6.5f, MapColor.COLOR_BROWN),
    STAINLESS_STEEL("stainless_steel", "Stainless Steel", 0xFFD0D8E0, 6.0f, 8.5f, MapColor.METAL);

    public final String id;
    public final String displayName;
    public final int color;
    public final float hardness;
    public final float resistance;
    public final MapColor mapColor;

    UtilityMetal(String id, String displayName, int color, float hardness, float resistance, MapColor mapColor) {
        this.id = id;
        this.displayName = displayName;
        this.color = color;
        this.hardness = hardness;
        this.resistance = resistance;
        this.mapColor = mapColor;
    }
}
