package com.more_recipes.even_more_recipes.utility_alloys.materials;

import net.minecraft.world.level.material.MapColor;

/**
 * The small, all-purpose utility metals and alloys of the Utility Alloys update, plus the main-line metals Industry IV's Carbon Steel, Fortified Steel and Cryosteel (same part set).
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
    STAINLESS_STEEL("stainless_steel", "Stainless Steel", 0xFFD0D8E0, 6.0f, 8.5f, MapColor.METAL),
    /** Industry IV: the main-line metal between Titanium and Blazesteel (Vacuum Arc Remelter, Cementation Furnace, Quench & Temper Line). */
    CARBON_STEEL("carbon_steel", "Carbon Steel", 0xFF3C4C6C, 7.0f, 9.0f, MapColor.COLOR_BLUE),
    /** Fortified Steel: a gas-nitrided Steel Ingot (Tempering Bath, Ammonia), the metal between Steel and Titanium; same part set. */
    FORTIFIED_STEEL("fortified_steel", "Fortified Steel", 0xFF3E7A7A, 6.5f, 8.0f, MapColor.WARPED_STEM),
    /** Cryosteel: the main-line metal above Blazesteel (grade 9), made only by the Cryo Forge from a Cryosteel Blend; same part set. */
    CRYOSTEEL("cryosteel", "Cryosteel", 0xFFA8DCF0, 8.0f, 12.0f, MapColor.ICE),
    /** Steel Variants: side-grades of Steel and Cast Iron, not steps on the tier ladder (guide {@code steel-variants.md}). */
    ELECTRICAL_STEEL("electrical_steel", "Electrical Steel", 0xFF6C7FA8, 5.5f, 7.0f, MapColor.COLOR_LIGHT_BLUE),
    WEATHERING_STEEL("weathering_steel", "Weathering Steel", 0xFFA45A36, 5.5f, 8.0f, MapColor.TERRACOTTA_ORANGE),
    ARMOUR_STEEL("armour_steel", "Armour Steel", 0xFF56604A, 7.0f, 12.0f, MapColor.TERRACOTTA_GREEN),
    WHITE_IRON("white_iron", "White Iron", 0xFFC8CCC8, 6.5f, 7.0f, MapColor.QUARTZ),
    SILAL("silal", "Silal", 0xFF7A5E58, 6.0f, 8.0f, MapColor.TERRACOTTA_BROWN),
    // Appended by tools/tables/gen_metals.py from metals_table.py: never edit between the marks.
    // <table>
    DREADITE("dreadite", "Dreadite", 0xFF9C48D8, 7f, 12f, MapColor.COLOR_PURPLE),
    // </table>
    ;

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
