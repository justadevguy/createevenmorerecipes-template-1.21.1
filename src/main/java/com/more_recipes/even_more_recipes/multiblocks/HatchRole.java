package com.more_recipes.even_more_recipes.multiblocks;

/**
 * Roles for shared Grand Multiblock hatch/port blocks.
 */
public enum HatchRole {
    ITEM_INPUT("gm_item_input_hatch", "Item Input Hatch", false, false),
    ITEM_OUTPUT("gm_item_output_hatch", "Item Output Hatch", false, false),
    FLUID_INPUT("gm_fluid_input_hatch", "Fluid Input Hatch", true, false),
    FLUID_OUTPUT("gm_fluid_output_hatch", "Fluid Output Hatch", true, false),
    MAINTENANCE("gm_maintenance_hatch", "Maintenance Hatch", true, false),
    REDSTONE("gm_redstone_port", "Redstone Control Port", false, true),
    /** Extra parallel runs per cycle, at a small speed cost (see {@code MultiblockControllerBlockEntity}). */
    PARALLEL("gm_parallel_hatch", "Parallel Hatch", false, false),
    /** Vents gas outputs that jam a stalled structure. */
    MUFFLER("gm_muffler_hatch", "Muffler Hatch", false, false),
    /** Takes heat from the block below it (a Heat Pipe, a heater) instead of the one below the controller. */
    HEAT_INPUT("gm_heat_input_hatch", "Heat Input Hatch", false, false),
    /** Right-click with an empty hand to pin the controller to the recipe it is working on. */
    RECIPE_LOCK("gm_recipe_lock_hatch", "Recipe Lock Hatch", false, false),
    /** Paired with another Link Bus (Link Tool): this structure's outputs feed the other structure's inputs. */
    LINK_BUS("gm_link_bus", "Link Bus", false, false),
    /** Waste heat of a heated structure comes out as a little Steam (drain only). */
    ECONOMIZER("gm_economizer_hatch", "Economizer Hatch", true, false),
    /** One slot for a consumable catalyst: a speed bonus while it lasts, never more output. */
    CATALYST("gm_catalyst_basket", "Catalyst Basket", false, false),
    /** Pulls the ingredients of the structure's recipes out of an adjacent chest, barrel or silo hatch. */
    AUTO_FEEDER("gm_auto_feeder_hatch", "Auto-Feeder Hatch", false, false),
    /** Catches a little Wood Ash from the runs of a heated structure (extract only). */
    ASH_TRAP("gm_ash_trap", "Ash Trap", false, false),
    /** Orders the structure's item ingredients from a logistics network. */
    SUPPLY("gm_supply_hatch", "Supply Hatch", false, false),
    /** Packs the outputs into addressed packages. */
    DISPATCH("gm_dispatch_hatch", "Dispatch Hatch", false, false),
    /** Orders the structure's fluid ingredients from a logistics network. */
    FLUID_SUPPLY("gm_fluid_supply_hatch", "Fluid Supply Hatch", true, false),
    /** Orders lubricant and catalyst for the structure. */
    MAINTENANCE_BIN("gm_maintenance_bin", "Maintenance Supply Bin", true, false);

    public final String id;
    public final String displayName;
    public final boolean fluid;
    public final boolean redstone;

    HatchRole(String id, String displayName, boolean fluid, boolean redstone) {
        this.id = id;
        this.displayName = displayName;
        this.fluid = fluid;
        this.redstone = redstone;
    }

    /** True for the hatches that have a job of their own (they get their own JEI info text). */
    public boolean special() {
        return this == PARALLEL || this == MUFFLER || this == HEAT_INPUT || this == RECIPE_LOCK
            || this == LINK_BUS || this == ECONOMIZER || this == CATALYST || this == AUTO_FEEDER || this == ASH_TRAP
            || automated();
    }

    /** Hatches that order or pack through Create's logistics. */
    public boolean automated() {
        return this == DISPATCH || networked();
    }

    /** Hatches tuned to a logistics network with their item. */
    public boolean networked() {
        return this == SUPPLY || this == FLUID_SUPPLY || this == MAINTENANCE_BIN;
    }

    public boolean acceptsItems() {
        return this == ITEM_INPUT || this == ITEM_OUTPUT || this == CATALYST || this == ASH_TRAP
            || this == SUPPLY || this == DISPATCH || this == MAINTENANCE_BIN;
    }

    public boolean acceptsFluids() {
        return fluid;
    }
}
