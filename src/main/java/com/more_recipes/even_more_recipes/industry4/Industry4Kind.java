package com.more_recipes.even_more_recipes.industry4;

import com.more_recipes.even_more_recipes.fluids.cold.ColdLevel;

import net.minecraft.world.level.material.MapColor;

/**
 * The Industry IV machines (each a base and a Compressed block on the Workshop machine base). One table drives the
 * block, block entity, recipe type, layout and JEI category, so the numbers live here ({@code guide/systems/industry4.md}).
 * Later Industry IV chats add their machines as new rows; the generator {@code tools/industry4/gen_industry4.py} keeps
 * its own copy of the ids and must match.
 */
public enum Industry4Kind {
    /** Titanium: degasses Steel and consolidates Titanium Sponge under vacuum, with Argon; needs a running Vacuum Pump beside it. */
    VACUUM_ARC_REMELTER("vacuum_arc_remelter", "vacuum_arc_remelting", 2, 2, 4000, 1, 12, false, true, false, MapColor.COLOR_LIGHT_GRAY),
    /** Carbon Steel: packs Degassed Steel Billets in carbon and bakes them into Blister Steel; heater below, 4 bars a cycle. */
    CEMENTATION_FURNACE("cementation_furnace", "cementation", 2, 4, 0, 4, 8, true, false, false, MapColor.TERRACOTTA_BROWN),
    /** Carbon Steel: quenches Blister Steel in Water, Brine, Base Oil or Coolant and tempers it into Carbon Steel; heater below. */
    QUENCH_TEMPER_LINE("quench_temper_line", "quench_tempering", 1, 2, 4000, 1, 10, true, false, false, MapColor.COLOR_BLUE),
    /** Carbon Steel: rolls rails, train track, girders and Carbon Steel stock; a filter picks the product. */
    RAIL_MILL("rail_mill", "rail_rolling", 3, 4, 0, 1, 16, false, false, true, MapColor.COLOR_GRAY),
    // ---- Chat 2: Carbon Steel II ----
    /** Carbon Steel: rolls Steel into Rebar and any utility metal (and Carbon Steel) into rods at 3 per ingot. */
    REBAR_MILL("rebar_mill", "rebar_rolling", 2, 4, 0, 2, 14, false, false, false, MapColor.COLOR_GRAY),
    /** Carbon Steel: coils one rod into one spring for every utility metal, and makes Heavy Coil Springs; a filter picks the product. */
    SPRING_COILER("spring_coiler", "spring_coiling", 2, 2, 0, 4, 8, false, false, true, MapColor.COLOR_LIGHT_GRAY),
    /** Carbon Steel: grinds Carbon Steel Blades and Saw Blades with flint under water or soluble oil; a filter picks the product. */
    EDGE_GRINDER("edge_grinder", "edge_grinding", 2, 2, 2000, 2, 10, false, false, true, MapColor.COLOR_LIGHT_GRAY),
    /** Carbon Steel: lays Carbon Steel wire into lubricated Wire Rope, and string into rope. */
    WIRE_ROPE_WALK("wire_rope_walk", "rope_laying", 2, 2, 2000, 2, 12, false, false, false, MapColor.COLOR_BROWN),
    /** Carbon Steel: case-hardens Carbon Steel gears and bushings in Ammonia, Carbon Monoxide or Molten Salt; heater below. */
    CASE_HARDENING_BATH("case_hardening_bath", "case_hardening", 2, 2, 4000, 4, 10, true, false, false, MapColor.COLOR_ORANGE),
    /** Carbon Steel: deep-hole drills Carbon Steel rods into gun barrels and gas tubes with cutting oil; a filter picks the product. */
    GUN_BARREL_DRILL("gun_barrel_drill", "barrel_drilling", 2, 2, 4000, 1, 16, false, false, true, MapColor.COLOR_BLACK),
    // ---- Chat 3: Cast Iron foundry line ----
    /** Cast Iron: bakes Casting Sand and a binder into Sand Cores; heater below, 4 runs a cycle. */
    CORE_OVEN("core_oven", "core_baking", 2, 2, 2000, 4, 8, true, false, false, MapColor.COLOR_ORANGE),
    /** Cast Iron: washes Spent Foundry Sand back into Casting Sand. */
    SAND_RECLAIMER("sand_reclaimer", "sand_reclaiming", 2, 2, 2000, 4, 8, false, false, false, MapColor.SAND),
    /** Cast Iron: cuts Housing Patterns from planks and logs. */
    PATTERN_SHOP_BENCH("pattern_shop_bench", "pattern_making", 2, 2, 0, 2, 6, false, false, false, MapColor.WOOD),
    /** Cast Iron: casts molten Cast Iron into ingots, nuggets and sheets with the Slag Molds, and into hollow housings with a pattern and a core. */
    CASTING_CONVEYOR("casting_conveyor", "conveyor_casting", 3, 4, 4000, 4, 14, false, false, false, MapColor.COLOR_GRAY),
    /** Cast Iron: belt-grinds rough housings and polishes Rose Quartz. */
    BELT_GRINDER("belt_grinder", "belt_grinding", 2, 2, 0, 2, 12, false, false, false, MapColor.COLOR_LIGHT_GRAY),
    /** Cast Iron: bores ground housings under cutting oil. */
    DRILL_PRESS("drill_press", "press_drilling", 2, 2, 2000, 2, 12, false, false, false, MapColor.COLOR_BLUE),
    // ---- Chat 4: Steel line + the Isothermal Forge ----
    /** Steel: draws Steel Wire through a die under lubricant into Fine Steel Wire, 1 into 2. */
    WIRE_DRAWING_BENCH("wire_drawing_bench", "wire_drawing", 2, 2, 2000, 4, 10, false, false, false, MapColor.COLOR_LIGHT_GRAY),
    /** Steel: blasts Steel Gears and Springs with iron shot or grit into Peened parts; a filter picks the product. */
    SHOT_PEENING_CABINET("shot_peening_cabinet", "shot_peening", 2, 2, 0, 4, 10, false, false, true, MapColor.COLOR_GRAY),
    /** Steel: rolls Steel and Titanium sheet into tubes, or pierces an ingot into 2 seamless Steel Tubes; a filter picks the product. */
    TUBE_MILL("tube_mill", "tube_rolling", 2, 2, 2000, 2, 14, false, false, true, MapColor.COLOR_LIGHT_GRAY),
    /** Steel: scans Machined Housings, Steel Tubes and Titanium Forgings under a couplant into Certified parts; a filter picks the product. */
    ULTRASONIC_FLAW_DETECTOR("ultrasonic_flaw_detector", "flaw_detection", 2, 2, 2000, 4, 6, false, false, true, MapColor.COLOR_LIGHT_BLUE),
    /** Titanium: forges a Titanium Ingot under Argon (or Molten Salt) into a Titanium Forging; Superheated heater below. */
    ISOTHERMAL_FORGE("isothermal_forge", "isothermal_forging", 2, 2, 2000, 1, 16, true, false, false, MapColor.COLOR_RED),
    // ---- Chat 5: Titanium (Anodizing Bath, Plate Heat Exchanger, EDM) and Blazesteel (Radiant Heat Wall, Soaking Pit) ----
    /** Titanium: anodizes Titanium Sheets and Tubes in an acid electrolyte into Anodized parts; a filter picks the product. */
    ANODIZING_BATH("anodizing_bath", "anodizing", 2, 2, 2000, 2, 10, false, false, true, MapColor.COLOR_PURPLE),
    /** Titanium: stacks Anodized Titanium Sheets, gaskets and a Titanium Tube into a Stacked Plate Pack under a pressure test. */
    PLATE_HEAT_EXCHANGER("plate_heat_exchanger", "plate_stacking", 3, 2, 2000, 1, 12, false, false, false, MapColor.COLOR_LIGHT_BLUE),
    /** Titanium: spark-erodes a Certified Titanium Forging into a Forging Die Insert, or a Titanium Carbide Bushing into a Spark-Cut Nozzle; a filter picks the product. */
    ELECTRICAL_DISCHARGE_MACHINE("electrical_discharge_machine", "spark_erosion", 2, 2, 2000, 2, 16, false, false, true, MapColor.COLOR_CYAN),
    /** Blazesteel: a Superheated radiant wall that brazes Stacked Plate Packs into Brazed Plate Packs; heater below. */
    RADIANT_HEAT_WALL("radiant_heat_wall", "radiant_heating", 2, 4, 0, 4, 12, true, false, false, MapColor.COLOR_ORANGE),
    /** Blazesteel: a Superheated pit that soaks Steel and Carbon Steel Ingots into evenly hot Soaked Billets; heater below. */
    SOAKING_PIT("soaking_pit", "soaking", 2, 4, 0, 4, 10, true, false, false, MapColor.COLOR_BLACK),
    // ---- Chat 6: Blazesteel (Drop Forge, Plasma Arc Furnace, Casting Pit, Mass Driver) ----
    /** Blazesteel: drops a heavy hammer on Soaked Billets in a Forging Die Insert, making Drop-Forged Blanks. */
    DROP_FORGE("drop_forge", "drop_forging", 2, 2, 0, 2, 20, false, false, false, MapColor.COLOR_RED),
    /** Blazesteel: a Superheated plasma furnace that nitrides Drop-Forged Blanks under Nitrogen (or Ammonia); heater below. */
    PLASMA_ARC_FURNACE("plasma_arc_furnace", "plasma_nitriding", 2, 2, 4000, 1, 24, true, false, false, MapColor.COLOR_MAGENTA),
    /** Blazesteel: pours Molten Carbon Steel into a sand mould, making a Heavy Carbon Steel Casting. */
    CASTING_PIT("casting_pit", "pit_casting", 2, 2, 4000, 1, 14, false, false, false, MapColor.COLOR_GRAY),
    /** Blazesteel: fires a Nitrided Blank at a Brazed Plate Pack in a vacuum tube, impact-bonding an Armor Plate; needs a Vacuum Pump. */
    MASS_DRIVER("mass_driver", "mass_driving", 3, 2, 0, 1, 32, false, true, false, MapColor.COLOR_LIGHT_BLUE),
    // ---- Cryosteel chat 4: the Cryo Works (Cryogenic Treater, Superconductor Winder, Freeze Dryer, Cryo Shatter Mill) ----
    /** Cryosteel: soaks case-hardened parts in Liquid Nitrogen or Helium into Cryo-Treated parts; a Cryogenic Cold Plate beside it; a filter picks the product. */
    CRYOGENIC_TREATER("cryogenic_treater", "cryo_treating", 2, 2, 2000, 2, 14, false, false, true, MapColor.ICE, ColdLevel.CRYOGENIC),
    /** Cryosteel: winds Cryosteel Wire round a Cryo-Treated Bearing Race into a Superconducting Coil, cooled by Liquid Helium. */
    SUPERCONDUCTOR_WINDER("superconductor_winder", "superconductor_winding", 3, 2, 4000, 1, 18, false, false, false, MapColor.COLOR_LIGHT_BLUE),
    /** Cryosteel: sublimates the water out of frozen things under vacuum; a Frozen Cold Plate and a running Vacuum Pump; a filter picks the product. */
    FREEZE_DRYER("freeze_dryer", "freeze_drying", 2, 2, 0, 4, 12, false, true, true, MapColor.SNOW, ColdLevel.FROZEN),
    /** Cryosteel: chills brittle non-metal items to Cryogenic cold and shatters them; a filter picks the product. */
    CRYO_SHATTER_MILL("cryo_shatter_mill", "cryo_shattering", 2, 4, 0, 4, 16, false, false, true, MapColor.COLOR_CYAN, ColdLevel.CRYOGENIC),
    // ---- Deep Freeze chat 3: Cryo Works II (Flash Freezer, Cryo Crystallizer, Vacuum Deposition Chamber) ----
    /** Deep Freeze: chills raw food in a blast of cold air into Frozen Foods; a Chilled Cold Plate beside it; a filter picks the product. */
    FLASH_FREEZER("flash_freezer", "flash_freezing", 2, 4, 0, 4, 12, false, false, true, MapColor.ICE, ColdLevel.CHILLED),
    /** Deep Freeze: grows Rime Crystals out of Rime Dust in cold brine; a Frozen Cold Plate beside it; a filter picks the product. */
    CRYO_CRYSTALLIZER("cryo_crystallizer", "crystallizing", 2, 2, 2000, 2, 10, false, false, true, MapColor.COLOR_LIGHT_BLUE, ColdLevel.FROZEN),
    /** Deep Freeze: coats glass with metal vapour or seals a vacuum gap in it; an Absolute Cold Plate and a running Vacuum Pump; a filter picks the product. */
    VACUUM_DEPOSITION_CHAMBER("vacuum_deposition_chamber", "vacuum_deposition", 2, 2, 0, 1, 22, false, true, true, MapColor.COLOR_CYAN, ColdLevel.ABSOLUTE),
    // ---- Fluid and Industry chat 2: the Bronze foundry ----
    /** Bronze: makes lost-wax moulds from honeycomb and clay, then pours Molten Bronze into them; a filter picks the product. */
    LOST_WAX_BENCH("lost_wax_bench", "lost_wax_casting", 2, 2, 4000, 2, 6, false, false, true, MapColor.COLOR_ORANGE),
    /** Bronze: casts a Tuned Alarm Bell in a sunken mould. */
    BELL_CASTING_PIT("bell_casting_pit", "bell_casting", 3, 2, 4000, 1, 8, false, false, false, MapColor.COLOR_ORANGE),
    /** Bronze: spins Molten Bronze into rings and sleeves; a filter picks the product. */
    CENTRIFUGAL_CASTER("centrifugal_caster", "centrifugal_casting", 1, 2, 4000, 4, 10, false, false, true, MapColor.COLOR_ORANGE);

    public final String id;
    public final String recipeName;
    public final int inputSlots;
    public final int outputSlots;
    /** Input tank in mB (0 = no tank). */
    public final int tankMb;
    /** Runs one finished cycle may complete on the base tier (the Compressed tier does 16). */
    public final int maxRuns;
    /** Stress per RPM (x8 Compressed). */
    public final double stress;
    /** A heater sits below, so the shaft comes in from the TOP; each recipe's {@code heat_requirement} applies. */
    public final boolean heated;
    /** Needs a running Vacuum Pump on one of its four sides. */
    public final boolean vacuum;
    /** Has a filter on its side faces that picks the product. */
    public final boolean filter;
    public final MapColor colour;
    /** The Cold Plate level needed beside the machine ({@link ColdLevel#NONE} = none); the shaft then comes in from the top like a heated kind. */
    public final ColdLevel cold;

    Industry4Kind(String id, String recipeName, int inputSlots, int outputSlots, int tankMb, int maxRuns, double stress,
                  boolean heated, boolean vacuum, boolean filter, MapColor colour) {
        this(id, recipeName, inputSlots, outputSlots, tankMb, maxRuns, stress, heated, vacuum, filter, colour, ColdLevel.NONE);
    }

    Industry4Kind(String id, String recipeName, int inputSlots, int outputSlots, int tankMb, int maxRuns, double stress,
                  boolean heated, boolean vacuum, boolean filter, MapColor colour, ColdLevel cold) {
        this.id = id;
        this.recipeName = recipeName;
        this.inputSlots = inputSlots;
        this.outputSlots = outputSlots;
        this.tankMb = tankMb;
        this.maxRuns = maxRuns;
        this.stress = stress;
        this.heated = heated;
        this.vacuum = vacuum;
        this.filter = filter;
        this.colour = colour;
        this.cold = cold;
    }

    /** True if a Cold Plate beside the machine must give {@link #cold}. */
    public boolean needsCold() {
        return cold != ColdLevel.NONE;
    }

    public String compressedId() {
        return "compressed_" + id;
    }
}
