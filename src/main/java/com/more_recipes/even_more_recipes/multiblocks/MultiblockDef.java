package com.more_recipes.even_more_recipes.multiblocks;

import com.more_recipes.even_more_recipes.fluids.cold.ColdLevel;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

/**
 * All 37 Grand Multiblocks across Frontier, Cast Iron, Steel, Titanium, Carbon Steel and Blazesteel.
 * Each definition gives its distinct 3D silhouette dimensions, passive wall block id, minimum wall count,
 * and processing/storage/generator role.
 */
public enum MultiblockDef {
    // Tier 1 — Frontier / Early Industrial (Pre-Bronze)
    CHARCOAL_PIT_MOUND("charcoal_pit_mound", "Charcoal Pit Mound", GrandTier.FRONTIER,
        3, 3, 3, "kiln_brick_wall", 14, 240, 0, false, false, false, false,
        "Hollow dirt/brick mound that slowly turns logs into Charcoal, Wood Ash, and Creosote without fuel."),
    BRICK_LIME_KILN("brick_lime_kiln", "Brick Lime Kiln", GrandTier.FRONTIER,
        3, 4, 3, "kiln_brick_wall", 18, 180, 0, true, false, false, false,
        "Arched brick chimney for bulk calcining limestone, calcite, and shells into Lime."),
    TIMBER_DRY_KILN("timber_dry_kiln", "Timber Dry-Kiln Shed", GrandTier.FRONTIER,
        3, 3, 5, "slatted_timber_wall", 20, 160, 0, false, false, false, false,
        "Slatted timber shed for bulk drying logs, clay, mud bricks, kelp, and plant bundles."),
    SALT_PAN_FLATS("salt_pan_flats", "Salt Pan Flats", GrandTier.FRONTIER,
        5, 2, 5, "salt_pan_wall", 30, 1200, 0, false, false, false, false,
        "Shallow open pans that bake Seawater and Brine into Salt under the sun, in bulk and without any fuel."),
    RENDERING_SHED("rendering_shed", "Rendering Shed", GrandTier.FRONTIER,
        3, 3, 5, "tannery_wall", 20, 200, 0, true, false, false, false,
        "Heated tannery shed rendering bones, meat and rotten flesh into Tallow, Bone Meal and Leather in bulk."),
    PITCH_KILN("pitch_kiln", "Pitch Kiln", GrandTier.FRONTIER,
        3, 5, 3, "kiln_brick_wall", 22, 220, 0, true, false, false, false,
        "Tall brick retort that cooks logs into Charcoal and Tar; spruce gives the most pitch."),

    // Tier 2 — Cast Iron & Brass (Mid Industrial)
    ROTARY_DRUM_KILN("rotary_drum_kiln", "Rotary Drum Kiln", GrandTier.CAST_IRON,
        3, 3, 7, "refractory_drum_casing", 26, 160, 16, true, true, false, false,
        "Inclined rotating cylinder for continuous cement clinker, calcination, and refractory brick firing."),
    CUPOLA_MELT_TOWER("cupola_melt_tower", "Cupola Melt Tower", GrandTier.CAST_IRON,
        3, 5, 3, "refractory_drum_casing", 22, 140, 0, true, false, false, false,
        "Tall Cast Iron shaft furnace for 1:1 early-metal scrap remelting and slag tapping."),
    SAWMILL_HALL("sawmill_hall", "Sawmill Hall", GrandTier.CAST_IRON,
        3, 4, 7, "sawmill_hall_casing", 36, 100, 16, false, true, false, false,
        "Shaft-driven hall that saws logs into planks and sawdust by the stack."),
    BOILER_HOUSE("boiler_house", "Boiler House", GrandTier.CAST_IRON,
        3, 4, 5, "refractory_drum_casing", 28, 120, 0, true, false, false, false,
        "Fired boiler hall turning Water or Boiler Feedwater into Steam for the Turbine Hall; some is always lost."),
    FOUNDRY_CASTING_FLOOR("foundry_casting_floor", "Foundry Casting Floor", GrandTier.CAST_IRON,
        7, 2, 5, "foundry_floor_casing", 40, 160, 0, false, false, false, false,
        "Sand floor pouring Molten Cast Iron into Casting Sand in bulk, at exactly the Sand Caster's ratios."),
    HYPERBOLIC_COOLING_TOWER("hyperbolic_cooling_tower", "Hyperbolic Cooling Tower", GrandTier.CAST_IRON,
        5, 6, 5, "cooling_concrete_shell", 38, 100, 0, false, false, false, false,
        "Tapered concrete condenser tower turning Hot Water and Exhaust Steam back into Water and Brine."),
    BULK_SILO_COMPLEX("bulk_silo_complex", "Bulk Silo Complex", GrandTier.CAST_IRON,
        3, 6, 3, "silo_plate_wall", 24, 0, 0, false, false, true, false,
        "High-capacity dry-bulk storage tower with bottom auger unloading and Comparator fill readout."),

    // Tier 3 — Steel & Chemical (Heavy Industrial)
    VACUUM_DEGASSING_CHAMBER("vacuum_degassing_chamber", "Vacuum Degassing Chamber", GrandTier.STEEL,
        3, 4, 3, "vacuum_vessel_casing", 20, 160, 24, false, true, false, false,
        "Steel vacuum chamber for batch degassing Steel billets and recovering solvents and Noble Gases."),
    FRACTIONATION_COLUMN("fractionation_column", "Multi-Stage Fractionation Column", GrandTier.STEEL,
        3, 8, 3, "fractionation_shell", 32, 140, 0, true, false, false, false,
        "Tall bubble-cap Steel column for heavy crude, coal tar, and biomass multi-draw fractionation."),
    ELECTROLYTIC_TANKHOUSE("electrolytic_tankhouse", "Electrolytic Tankhouse", GrandTier.STEEL,
        5, 3, 7, "electrolytic_cell_block", 36, 120, 32, false, true, false, false,
        "Roofed hall of electrode cells for parallel brine, alumina, copper, and water electrolysis."),
    GREENHOUSE_DOME("greenhouse_dome", "Industrial Greenhouse Dome", GrandTier.STEEL,
        7, 5, 7, "greenhouse_frame_glass", 42, 200, 0, false, false, false, false,
        "Climate-controlled glass arch dome for growing crops, saplings, kelp, and mushrooms on Liquid Fertilizer."),
    WASTEWATER_BASIN("wastewater_basin", "Biological Wastewater Basin", GrandTier.STEEL,
        5, 2, 7, "cooling_concrete_shell", 30, 180, 16, false, true, false, false,
        "Sunken aerated basin converting Sewage, Black Liquor, and Acid Mine Drainage into Water, Sludge, and Biogas."),
    DESALINATION_PLANT("desalination_plant", "Desalination Plant", GrandTier.STEEL,
        5, 3, 5, "desalination_casing", 28, 140, 24, false, true, false, false,
        "Pumped membrane and flash-boil hall splitting Seawater and Brine into Water and Salt, at exactly the Osmosis and Evaporator ratios."),
    POLYMERIZATION_REACTOR("polymerization_reactor", "Polymerization Reactor", GrandTier.STEEL,
        3, 5, 3, "polymer_reactor_casing", 24, 160, 0, true, false, false, false,
        "Tall heated reactor turning Ethylene or Naphtha into Polyethylene Pellets, Plastic Sheet and PVC Resin in bulk."),

    // Tier 4 — Titanium (High Tech)
    AIR_SEPARATION_PLANT("air_separation_plant", "Cryogenic Air Separation Plant", GrandTier.TITANIUM,
        5, 7, 5, "cryo_coldbox_casing", 44, 160, 48, false, true, false, false,
        "Insulated cold-box tower separating air into Liquid Oxygen, Liquid Nitrogen, Argon, and trace Noble Gases."),
    BENEFICIATION_TROMMEL("beneficiation_trommel", "Rotary Ore Beneficiation Trommel", GrandTier.TITANIUM,
        3, 3, 7, "trommel_drum_casing", 26, 120, 32, false, true, false, false,
        "Sloped Titanium wash drum for high-throughput ore washing and tailings separation within the 10x cap."),
    PRESSURE_AUTOCLAVE_VAT("pressure_autoclave_vat", "Pressure Autoclave Vat", GrandTier.TITANIUM,
        3, 5, 3, "vacuum_vessel_casing", 24, 140, 40, true, false, false, false,
        "Thick-walled Titanium vessel for high-pressure leaching, curing, vulcanizing, and nitriding at scale."),
    AMMONIA_LOOP("ammonia_loop", "Ammonia Loop", GrandTier.TITANIUM,
        3, 6, 3, "synthesis_loop_casing", 28, 200, 0, true, false, false, false,
        "Superheated Haber loop turning Liquid Nitrogen from the Air Separation Plant and Crude Hydrogen into Ammonia."),
    CLEANROOM_FAB("cleanroom_fab", "Cleanroom Fab", GrandTier.TITANIUM,
        5, 4, 5, "cleanroom_panel", 40, 100, 32, false, true, false, false,
        "Sealed assembly hall fabricating Precision, Logistics and Thermal Mechanisms 1:1 from the same parts as the Mechanism Fabricator."),
    PLASMA_VITRIFIER("plasma_vitrifier", "Plasma Vitrifier", GrandTier.TITANIUM,
        3, 4, 3, "plasma_vitrifier_casing", 22, 180, 0, true, false, false, false,
        "Plasma-arc crucible melting Slag and Metallic Sludge into inert Slag Glass and Slag Gravel; returns no metal at all."),

    // Tier 4b — Carbon Steel (More Multiblocks chat 5)
    CEMENTATION_HALL("cementation_hall", "Cementation Hall", GrandTier.CARBON_STEEL,
        3, 3, 7, "cementation_hall_casing", 30, 300, 0, true, false, false, false,
        "Long Superheated hall packing Degassed Steel Billets in Coke or Carbon Black into Blister Steel Bars, one bar per billet."),
    ARGON_ANNEALING_HALL("argon_annealing_hall", "Argon Annealing Hall", GrandTier.CARBON_STEEL,
        5, 4, 7, "annealing_hall_casing", 48, 160, 40, true, true, false, false,
        "Heated shaft-driven hall quenching Blister Steel Bars into Carbon Steel and annealing Spring Steel under Argon, strictly 1:1."),
    HOT_ISOSTATIC_PRESS("hot_isostatic_press", "Hot Isostatic Press", GrandTier.CARBON_STEEL,
        3, 5, 3, "isostatic_press_casing", 24, 220, 56, true, true, false, false,
        "Argon-filled pressure vessel batch-forging Titanium, Hardened Steel Gears and nitrided blanks at Superheated, 1:1 with the single machines."),

    // Tier 5 — Blazesteel & Endgame
    ROTARY_FUSION_KILN("rotary_fusion_kiln", "Rotary Fusion Kiln", GrandTier.BLAZESTEEL,
        5, 4, 9, "fusion_sinter_casing", 52, 160, 64, true, true, false, false,
        "Massive lined furnace for Ultra-heat Bulk Fluxing and high-throughput sintering (Blazesteel gate kept)."),
    STEAM_TURBINE_HALL("steam_turbine_hall", "Large Steam Turbine Hall", GrandTier.BLAZESTEEL,
        3, 4, 9, "turbine_hall_casing", 40, 40, 0, false, false, false, true,
        "Long casing hall converting Steam and Superheated Steam into massive Stress Units."),
    DEEP_CORE_RIG("deep_core_rig", "Deep-Core Material Silo", GrandTier.BLAZESTEEL,
        5, 9, 5, "derrick_steel_frame", 48, 200, 96, false, true, false, false,
        "Steel derrick rig consuming Drill Heads, Coolant, and heavy SU for deep rock, slag, brine, and crude (0 metal mult)."),
    SOLAR_SALT_TOWER("solar_salt_tower", "Solar Salt Tower", GrandTier.BLAZESTEEL,
        5, 8, 5, "heliostat_tower_casing", 44, 200, 0, false, false, false, false,
        "Heliostat tower that only works in open daylight: Water and Molten Salt become Superheated Steam for the Turbine Hall (never Ultra heat)."),

    // Cryosteel (chat 1): the only machine that may consume a Cryosteel Blend; needs Absolute cold (Liquid Helium Cold Plates)
    CRYO_FORGE("cryo_forge", "Cryo Forge", GrandTier.BLAZESTEEL,
        5, 4, 5, "cryo_forge_casing", 40, 240, 96, false, true, false, false, ColdLevel.ABSOLUTE,
        "Helium-chilled forge: the only machine that turns Cryosteel Blends into Cryosteel, 4 ingots per Blend. Needs Absolute cold from a Cold Plate with Liquid Helium."),

    // Fluid Expansion IV chat 2 (Biorefinery)
    BIOREFINERY_COMPLEX("biorefinery_complex", "Biorefinery Complex", GrandTier.STEEL,
        5, 5, 5, "biorefinery_casing", 36, 180, 28, true, true, false, false,
        "Heated, shaft-driven plant chaining oil pressing, transesterification, fermentation and polycondensation: Plant Oil mix to Biodiesel and Glycerin, Glucose to Lactic Acid and Bioplastic, in bulk."),

    // Fluid Expansion IV chat 3 (Electronics chemistry)
    SEMICONDUCTOR_FAB("semiconductor_fab", "Semiconductor Fab", GrandTier.TITANIUM,
        5, 4, 5, "semiconductor_casing", 40, 120, 40, true, true, false, false,
        "Sealed Titanium fab: lithography, doping and epitaxy in bulk, and the only machine that dices doped wafers into Microchips and Logic Chips."),

    // Fluid Expansion IV chat 4 (Glass, ceramics and fibre)
    FLOAT_GLASS_PLANT("float_glass_plant", "Float Glass Plant", GrandTier.STEEL,
        5, 4, 5, "float_glass_casing", 36, 150, 30, true, true, false, false,
        "Heated, shaft-driven plant that floats Molten Glass into Float Panes and draws it into glass filament by the thousand."),

    // Culinary chat 5: the kitchen in bulk
    FOOD_FACTORY("food_factory", "Food Factory", GrandTier.STEEL,
        5, 4, 5, "food_factory_casing", 36, 120, 24, true, true, false, false,
        "Heated, shaft-driven kitchen hall that bakes, fries, proofs, presses noodles, cooks sweets and steeps drinks in bulk: the same recipes and ratios as the single kitchen machines, up to four times a batch."),

    // Culinary II chat 6: the larder and the pressing / culturing stations in bulk
    DAIRY_CANNERY_PLANT("dairy_cannery_plant", "Dairy & Cannery Plant", GrandTier.STEEL,
        5, 4, 5, "dairy_plant_casing", 36, 120, 24, true, true, false, false,
        "Heated, shaft-driven plant that ages cheese and cured meats, cultures soy foods, pickles, cans and cold-presses oils and juices in bulk: the same recipes and ratios as the single machines, up to four times a batch."),

    // Deep Freeze chat 5: the first Cryosteel-tier structure and a bulk Flash Freezer hall
    SUPERCONDUCTOR_FOUNDRY("superconductor_foundry", "Superconductor Foundry", GrandTier.CRYOSTEEL,
        5, 5, 5, "superconductor_casing", 44, 300, 128, false, true, false, false, ColdLevel.ABSOLUTE,
        "Helium-chilled Cryosteel foundry: winds Superconducting Coils and builds Superconducting Magnets from Cryosteel Sheet Blocks, coils, an Ice Mechanism and a Cryo Mechanism. Needs Absolute cold from a Cold Plate with Liquid Helium."),
    DEEP_FREEZE_HALL("deep_freeze_hall", "Deep Freeze Hall", GrandTier.TITANIUM,
        5, 4, 7, "deep_freeze_casing", 50, 200, 56, false, true, false, false, ColdLevel.CRYOGENIC,
        "Shaft-driven freezer hall: the Flash Freezer's recipes and ratios in bulk, up to eight times a batch at Titanium tier. Needs Cryogenic cold from a Cold Plate with Liquid Nitrogen (or Helium)."),
    // Fluid and Industry chat 2: the Bronze water works (Cast Iron tier: there is no Bronze tier)
    FOUNTAIN_WORKS("fountain_works", "Fountain Works", GrandTier.CAST_IRON,
        5, 3, 5, "fountain_casing", 36, 160, 32, false, true, false, false,
        "Shaft-driven Bronze water works: strains Silt Water and spins Bronze rings and sleeves in bulk."),
    // <table> written by tools/multiblocks/gen_multiblocks.py from multiblocks_table.py
    PETROLEUM_COMPLEX("petroleum_complex", "Petroleum Complex", GrandTier.STEEL,
        5, 6, 5, "petroleum_complex_casing", 56, 200, 32, true, true, false, false,
        "Takes four cuts out of crude oil at once. Blended Crude from a Crude Assay Lab yields more."),
    GRAND_SCREENING_PLANT("grand_screening_plant", "Grand Screening Plant", GrandTier.TITANIUM,
        5, 4, 5, "screening_plant_casing", 40, 160, 32, false, true, false, false,
        "Breaks, screens and washes aggregate eight at a time. No mesh, and no metal."),
    GRAND_ALLOY_WORKS("grand_alloy_works", "Grand Alloy Works", GrandTier.STEEL,
        5, 4, 5, "alloy_works_casing", 40, 240, 32, true, true, false, false,
        "Alloys and anneals the side-grade steels and irons in bulk, at the same ratios."),
    BOILER_SHOP("boiler_shop", "Boiler Shop", GrandTier.STEEL,
        5, 4, 5, "boiler_shop_casing", 40, 160, 24, false, true, false, false,
        "Rolls and rivets boiler work in bulk, and builds Steel Fluid Tanks with one Thermal Mechanism for seven."),
    RESTAURANT_KITCHEN("restaurant_kitchen", "Restaurant Kitchen", GrandTier.CAST_IRON,
        5, 4, 5, "restaurant_kitchen_casing", 40, 200, 16, true, true, false, false,
        "Cooks dishes from the kitchen stations in bulk, at the same ratios."),
    MUNICIPAL_WATERWORKS("municipal_waterworks", "Municipal Waterworks", GrandTier.STEEL,
        5, 4, 7, "waterworks_casing", 54, 200, 24, false, true, false, false,
        "Treats a town's water in bulk: silt water, greywater, sewage and brackish water in, clean water out."),
    COMPOSITE_WORKS("composite_works", "Composite Works", GrandTier.CARBON_STEEL,
        5, 4, 5, "composite_works_casing", 40, 240, 32, true, true, false, false,
        "Spins, bakes, winds and cures carbon composites in bulk, at the same ratios."),
    // </table>
    ;

    public final String id;
    public final String displayName;
    public final GrandTier tier;
    public final int width;
    public final int height;
    public final int depth;
    public final String wallId;
    public final int minWalls;
    public final int baseTime;
    public final int stressImpact;
    public final boolean needsHeat;
    public final boolean needsKinetic;
    public final boolean storageOnly;
    public final boolean generator;
    public final String summary;
    /** The cold the structure needs to run (see {@link #coldRequirement()}); {@link ColdLevel#NONE} for nearly all. */
    public final ColdLevel cold;

    MultiblockDef(String id, String displayName, GrandTier tier, int width, int height, int depth,
            String wallId, int minWalls, int baseTime, int stressImpact,
            boolean needsHeat, boolean needsKinetic, boolean storageOnly, boolean generator, String summary) {
        this(id, displayName, tier, width, height, depth, wallId, minWalls, baseTime, stressImpact, needsHeat, needsKinetic,
            storageOnly, generator, ColdLevel.NONE, summary);
    }

    MultiblockDef(String id, String displayName, GrandTier tier, int width, int height, int depth,
            String wallId, int minWalls, int baseTime, int stressImpact,
            boolean needsHeat, boolean needsKinetic, boolean storageOnly, boolean generator, ColdLevel cold, String summary) {
        this.cold = cold;
        this.id = id;
        this.displayName = displayName;
        this.tier = tier;
        this.width = width;
        this.height = height;
        this.depth = depth;
        this.wallId = wallId;
        this.minWalls = minWalls;
        this.baseTime = baseTime;
        this.stressImpact = stressImpact;
        this.needsHeat = needsHeat;
        this.needsKinetic = needsKinetic;
        this.storageOnly = storageOnly;
        this.generator = generator;
        this.summary = summary;
    }

    /** The Solar Salt Tower only runs while the sky is open and it is daytime (checked by the controller once a second). */
    public boolean requiresSun() {
        return this == SOLAR_SALT_TOWER;
    }

    /**
     * The cold the structure needs to run: a constructor field. The Cryo Forge needs {@link ColdLevel#ABSOLUTE} (a Liquid Helium
     * Cold Plate under or in front of the controller, or beside a Heat Input Hatch); every other structure {@link ColdLevel#NONE}.
     */
    public ColdLevel coldRequirement() {
        return cold;
    }

    /** True when a Smokestack column on top of the shell speeds the structure up (the combustion and kiln structures). */
    public boolean flueable() {
        return !storageOnly && !generator && (needsHeat || tier == GrandTier.FRONTIER);
    }

    public String controllerId() {
        return id + "_controller";
    }

    public static MultiblockDef byId(String id) {
        for (MultiblockDef d : values()) {
            if (d.id.equals(id))
                return d;
        }
        return null;
    }

    /**
     * Computes all world-space shell positions behind the controller for the given {@code facing}.
     * The controller sits on the front-bottom-center face; the structure extends {@code depth} blocks
     * in {@code facing.getOpposite()}, centered left-to-right across {@code width}, and up across {@code height}.
     * Hollow interior blocks are excluded so structures look and build cleanly like real multiblocks.
     */
    public List<BlockPos> shellPositions(BlockPos controllerPos, Direction facing) {
        Direction back = facing.getOpposite();
        Direction right = facing.getClockWise();
        int halfW = width / 2;
        List<BlockPos> result = new ArrayList<>();
        for (int dy = 0; dy < height; dy++) {
            for (int dz = 0; dz < depth; dz++) {
                for (int dx = -halfW; dx <= halfW; dx++) {
                    if (dx == 0 && dy == 0 && dz == 0)
                        continue; // controller occupies front-bottom-center
                    boolean isEdge = dy == 0 || dy == height - 1 || dz == 0 || dz == depth - 1
                        || dx == -halfW || dx == halfW;
                    if (!isEdge)
                        continue;
                    BlockPos p = controllerPos.relative(right, dx).relative(back, dz).above(dy);
                    result.add(p);
                }
            }
        }
        return result;
    }

    /** Returns the bounding box corners [min, max] for this multiblock. */
    public BlockPos[] bounds(BlockPos controllerPos, Direction facing) {
        Direction back = facing.getOpposite();
        Direction right = facing.getClockWise();
        int halfW = width / 2;
        BlockPos a = controllerPos.relative(right, -halfW);
        BlockPos b = controllerPos.relative(right, halfW).relative(back, depth - 1).above(height - 1);
        BlockPos min = new BlockPos(Math.min(a.getX(), b.getX()), Math.min(a.getY(), b.getY()), Math.min(a.getZ(), b.getZ()));
        BlockPos max = new BlockPos(Math.max(a.getX(), b.getX()), Math.max(a.getY(), b.getY()), Math.max(a.getZ(), b.getZ()));
        return new BlockPos[]{min, max};
    }

    /** Total shell slots (excluding controller). */
    public int shellSlotCount() {
        return shellPositions(BlockPos.ZERO, Direction.NORTH).size();
    }
}
