package com.more_recipes.even_more_recipes.quartz;

import java.util.Locale;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.material.MapColor;

/**
 * The ten quartz types of the Quartz update and plain Nether Quartz (budding only). Every type climbs the same
 * ladder: infused -> polished -> tube (gates its blocks) -> grown (Growth Chamber) -> flawless (Ultra Growth Chamber)
 * -> budding block, which regrows the infused quartz. The ids come from the table in {@code guide/systems/quartz.md}.
 * <p>
 * Rose's infused / polished / tube are Create's items and Ember's infused quartz is {@code Blazesteel.EMBER_QUARTZ};
 * those are not registered again (see {@link #registersInfused()}, {@link #registersPolished()},
 * {@link #registersTube()}).
 */
public enum QuartzType {
    ROSE("create:rose_quartz", "create:polished_rose_quartz", "create:electron_tube", "grown_rose_quartz",
        "flawless_rose_quartz", "budding_rose_quartz", "rose_quartz", 0xE07A95, MapColor.COLOR_PINK),
    SMOKY("smoky_quartz", "polished_smoky_quartz", "smoky_tube", "grown_smoky_quartz", "flawless_smoky_quartz",
        "budding_smoky_quartz", "smoky_quartz", 0x5E524B, MapColor.COLOR_GRAY),
    FROST("frost_quartz", "polished_frost_quartz", "frost_tube", "grown_frost_quartz", "flawless_frost_quartz",
        "budding_frost_quartz", "frost_quartz", 0x9FDDF0, MapColor.COLOR_LIGHT_BLUE),
    CITRINE("citrine", "polished_citrine", "citrine_tube", "grown_citrine", "flawless_citrine", "budding_citrine",
        "citrine", 0xF0B83C, MapColor.COLOR_YELLOW),
    STORM("storm_quartz", "polished_storm_quartz", "storm_tube", "grown_storm_quartz", "flawless_storm_quartz",
        "budding_storm_quartz", "storm_quartz", 0x6C8FE0, MapColor.COLOR_BLUE),
    ENDER("ender_quartz", "polished_ender_quartz", "ender_tube", "grown_ender_quartz", "flawless_ender_quartz",
        "budding_ender_quartz", "ender_quartz", 0x2A9D86, MapColor.COLOR_CYAN),
    VERDANT("verdant_quartz", "polished_verdant_quartz", "verdant_tube", "grown_verdant_quartz",
        "flawless_verdant_quartz", "budding_verdant_quartz", "verdant_quartz", 0x6DBE45, MapColor.COLOR_LIGHT_GREEN),
    EMBER("ember_quartz", "polished_ember_quartz", "ember_tube", "grown_ember_quartz", "flawless_ember_quartz",
        "budding_ember_quartz", "ember_quartz", 0xE2622B, MapColor.COLOR_ORANGE),
    ONYX("black_onyx", "polished_black_onyx", "onyx_tube", "grown_black_onyx", "flawless_black_onyx",
        "budding_black_onyx", "black_onyx", 0x2A2530, MapColor.COLOR_BLACK),
    /** Rainbow: its textures cycle hue; the block tint is a soft white. */
    PRISMATIC("prismatic_quartz", "polished_prismatic_quartz", "prismatic_tube", "grown_prismatic_quartz",
        "flawless_prismatic_quartz", "budding_prismatic_quartz", "prismatic_quartz", 0xE8E0F0, MapColor.SNOW),
    /**
     * Plain Nether Quartz: only a budding block (drops {@code minecraft:quartz}). It has no ladder, so its
     * "polished" is Nether Quartz itself and its "flawless" is the gem line's Flawless Rough Quartz (the budding
     * recipe's ingredients); it has no tube, grown quartz or decor.
     */
    NETHER("minecraft:quartz", "minecraft:quartz", null, null, "flawless_rough_quartz", "budding_nether_quartz",
        "nether_quartz", 0xE4DCCB, MapColor.QUARTZ);

    private final ResourceLocation infused;
    private final ResourceLocation polished;
    private final ResourceLocation tube;
    private final ResourceLocation grown;
    private final ResourceLocation flawless;
    private final ResourceLocation budding;
    private final String prefix;
    private final int colour;
    private final MapColor mapColor;

    QuartzType(String infused, String polished, String tube, String grown, String flawless, String budding,
               String prefix, int colour, MapColor mapColor) {
        this.infused = id(infused);
        this.polished = id(polished);
        this.tube = id(tube);
        this.grown = id(grown);
        this.flawless = id(flawless);
        this.budding = id(budding);
        this.prefix = prefix;
        this.colour = colour;
        this.mapColor = mapColor;
    }

    private static ResourceLocation id(String s) {
        if (s == null)
            return null;
        return s.contains(":") ? ResourceLocation.parse(s)
            : ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, s);
    }

    /** Lower-case enum name, e.g. {@code smoky}. */
    public String key() {
        return name().toLowerCase(Locale.ROOT);
    }

    /** True for the ten real types; false for {@link #NETHER}, which only has a budding block. */
    public boolean hasLadder() {
        return this != NETHER;
    }

    /** Infused quartz item id (for NETHER: {@code minecraft:quartz}). */
    public ResourceLocation infusedId() {
        return infused;
    }

    /** Polished quartz item id (for NETHER: {@code minecraft:quartz}). */
    public ResourceLocation polishedId() {
        return polished;
    }

    /** Tube item id; null for NETHER. */
    public ResourceLocation tubeId() {
        return tube;
    }

    /** Grown quartz item id; null for NETHER. */
    public ResourceLocation grownId() {
        return grown;
    }

    /** Flawless quartz item id (for NETHER: {@code flawless_rough_quartz}, which the gem line registers). */
    public ResourceLocation flawlessId() {
        return flawless;
    }

    /** Budding block id. */
    public ResourceLocation buddingId() {
        return budding;
    }

    /** The bud / cluster id prefix {@code <p>}: {@code small_<p>_bud}, ..., {@code <p>_cluster}. */
    public String prefix() {
        return prefix;
    }

    /** The type's colour (RGB). */
    public int colour() {
        return colour;
    }

    /** The type's colour as opaque ARGB. */
    public int argb() {
        return 0xFF000000 | colour;
    }

    public MapColor mapColor() {
        return mapColor;
    }

    /** True if this mod registers the infused quartz here (not Rose's, Ember's or Nether's, which already exist). */
    public boolean registersInfused() {
        return hasLadder() && this != ROSE && this != EMBER;
    }

    /** True if this mod registers the polished quartz here (every ladder type but Rose). */
    public boolean registersPolished() {
        return hasLadder() && this != ROSE;
    }

    /** True if this mod registers the tube here (every ladder type but Rose, whose tube is Create's Electron Tube). */
    public boolean registersTube() {
        return hasLadder() && this != ROSE;
    }
}
