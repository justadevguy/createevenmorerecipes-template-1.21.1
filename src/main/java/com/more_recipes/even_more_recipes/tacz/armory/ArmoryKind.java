package com.more_recipes.even_more_recipes.tacz.armory;

import net.minecraft.world.level.material.MapColor;

/**
 * The six Armory machines (each has a base and a Compressed block). One table drives the block entity, the recipe type,
 * the layout and the JEI category, so the numbers live here ({@code guide/systems/tacz.md}).
 */
public enum ArmoryKind {
    /** Rifles barrel blanks with a Rifling Die (the die wears 1 per run). */
    RIFLING_BENCH("rifling_bench", "rifling", 3, 4, 0, 10, "rifling_dies", false, MapColor.METAL),
    /** Mills receivers and bolt groups with an End Mill (wears 1 per run). */
    RECEIVER_MILL("receiver_mill", "receiver_milling", 4, 4, 0, 12, "mill_cutters", false, MapColor.COLOR_GRAY),
    /** Presses wood and polymer furniture; takes Varnish or Latex. */
    FURNITURE_PRESS("furniture_press", "furniture_pressing", 3, 4, 1000, 6, null, false, MapColor.WOOD),
    /** Grinds lenses (Molten Glass) and assembles scopes. */
    OPTICS_BENCH("optics_bench", "optics_grinding", 3, 4, 1000, 5, null, false, MapColor.COLOR_LIGHT_BLUE),
    /** Fills shells and casings with a fluid. */
    FILLING_STATION("ordnance_filling_station", "ordnance_filling", 2, 4, 4000, 4, null, false, MapColor.COLOR_ORANGE),
    /** Folds and forges blades; needs a Heated block below. */
    FORGE_FOLD_ANVIL("forge_fold_anvil", "forge_folding", 3, 4, 0, 14, null, true, MapColor.COLOR_BLACK);

    public final String id;
    public final String recipeName;
    /** Input slots that take materials (a tool slot comes after them). */
    public final int materialSlots;
    public final int outputSlots;
    /** Input tank in mB (0 = no tank). */
    public final int tankMb;
    /** Stress per RPM (x8 compressed). */
    public final double stress;
    /** Item tag (path in this mod's namespace) of the tool that fits the extra slot, or null. */
    public final String toolTag;
    public final boolean needsHeat;
    public final MapColor colour;

    ArmoryKind(String id, String recipeName, int materialSlots, int outputSlots, int tankMb, double stress,
               String toolTag, boolean needsHeat, MapColor colour) {
        this.id = id;
        this.recipeName = recipeName;
        this.materialSlots = materialSlots;
        this.outputSlots = outputSlots;
        this.tankMb = tankMb;
        this.stress = stress;
        this.toolTag = toolTag;
        this.needsHeat = needsHeat;
        this.colour = colour;
    }

    public boolean hasTool() {
        return toolTag != null;
    }

    public String compressedId() {
        return "compressed_" + id;
    }

    /** Wearing cutters: these machines also take Maintenance's Cutting Fluid. */
    public boolean cuts() {
        return this == RIFLING_BENCH || this == RECEIVER_MILL;
    }
}
