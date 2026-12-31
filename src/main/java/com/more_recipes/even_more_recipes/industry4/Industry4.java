package com.more_recipes.even_more_recipes.industry4;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.ore_processing.OreProcessing;
import com.more_recipes.even_more_recipes.workshop.Workshop;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType;
import com.simibubi.create.api.behaviour.display.DisplaySource;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Industry IV: Carbon Steel (the metal between Titanium and Blazesteel; its part set is {@code UtilityMetal.CARBON_STEEL})
 * and the {@link Industry4Kind} machines, each as a base and a Compressed block with one recipe type per kind. The chain:
 * Steel Ingot -> Degassed Steel Billet (Vacuum Arc Remelter, Titanium) -> Blister Steel Bar (Cementation Furnace) ->
 * Carbon Steel Ingot (Quench & Temper Line), one for one. Assets, recipes, advancements and lang come from
 * {@code tools/industry4/gen_industry4.py}; see {@code guide/systems/industry4.md}.
 */
public final class Industry4 {

    private static final Map<Industry4Kind, WorkshopRecipeType> RECIPE_TYPES = new EnumMap<>(Industry4Kind.class);
    private static final Map<Industry4Kind, Machine<Industry4MachineBlock, Industry4MachineBlockEntity>> MACHINES =
        new EnumMap<>(Industry4Kind.class);
    private static final Map<Industry4Kind, Machine<Industry4MachineBlock, Industry4MachineBlockEntity>> COMPRESSED =
        new EnumMap<>(Industry4Kind.class);

    /** A Steel Ingot remelted under vacuum (Vacuum Arc Remelter): the Titanium gate of Carbon Steel. */
    public static final DeferredItem<Item> DEGASSED_STEEL_BILLET = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("degassed_steel_billet");
    /** A carburized billet (Cementation Furnace), hardened into a Carbon Steel Ingot by the Quench & Temper Line. */
    public static final DeferredItem<Item> BLISTER_STEEL_BAR = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("blister_steel_bar");

    // ---- Chat 2: the parts of the Carbon Steel II machines (each also goes, 2 at a time, into its machine's Compressed twin)
    /** Rebar Mill: 4 per Steel Ingot; reinforces a Formwork like a Steel Rod (item tag {@code createevenmorerecipes:rebar}). */
    public static final DeferredItem<Item> REBAR = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("rebar");
    /** Spring Coiler: 2 Carbon Steel Rods around a Carbon Steel Spring. */
    public static final DeferredItem<Item> HEAVY_COIL_SPRING = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("heavy_coil_spring");
    /** Edge Grinder: 2 per Carbon Steel Sheet. */
    public static final DeferredItem<Item> CARBON_STEEL_BLADE = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("carbon_steel_blade");
    /** Edge Grinder: a sheet and a gear, toothed. */
    public static final DeferredItem<Item> CARBON_STEEL_SAW_BLADE = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("carbon_steel_saw_blade");
    /** Wire Rope Walk: 6 Carbon Steel Wires laid into 2, lubricated. */
    public static final DeferredItem<Item> WIRE_ROPE = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("wire_rope");
    /** Case-Hardening Bath: a Carbon Steel Gear with a hard skin. */
    public static final DeferredItem<Item> CASE_HARDENED_GEAR = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("case_hardened_gear");
    /** Case-Hardening Bath: a Carbon Steel Bushing with a hard skin. */
    public static final DeferredItem<Item> CASE_HARDENED_BEARING_RACE =
        CreateEvenMoreRecipes.ITEMS.registerSimpleItem("case_hardened_bearing_race");

    // ---- Chat 3: the Cast Iron foundry line (each housing stage also goes, 2 at a time, into the Compressed twins)
    /** Core Oven: Casting Sand and a binder, baked. Used up with a pattern by the Casting Conveyor's housings. */
    public static final DeferredItem<Item> SAND_CORE = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("sand_core");
    /** Casting Conveyor leftover; the Sand Reclaimer washes 3 into 2 Casting Sand. */
    public static final DeferredItem<Item> SPENT_FOUNDRY_SAND = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("spent_foundry_sand");
    /** Pattern Shop Bench: cut from planks or a log, used up by the Casting Conveyor's housings. */
    public static final DeferredItem<Item> HOUSING_PATTERN = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("housing_pattern");
    /** Casting Conveyor: a hollow casting from 270 mB of molten Cast Iron, a pattern and a core. */
    public static final DeferredItem<Item> CAST_IRON_HOUSING = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("cast_iron_housing");
    /** Belt Grinder: a housing with its fins and flash ground off. */
    public static final DeferredItem<Item> GROUND_CAST_IRON_HOUSING =
        CreateEvenMoreRecipes.ITEMS.registerSimpleItem("ground_cast_iron_housing");
    /** Drill Press: a ground housing, bored: the shell of every Compressed Cast Iron machine of Industry IV. */
    public static final DeferredItem<Item> MACHINED_CAST_IRON_HOUSING =
        CreateEvenMoreRecipes.ITEMS.registerSimpleItem("machined_cast_iron_housing");

    // ---- Chat 4: the Steel line and the Isothermal Forge (each kind's part also goes, 2 at a time, into its Compressed twin)
    /** Wire Drawing Bench: 2 per Steel Wire, drawn under lubricant. */
    public static final DeferredItem<Item> FINE_STEEL_WIRE = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("fine_steel_wire");
    /** Shot Peening Cabinet: a Steel Gear blasted with shot. */
    public static final DeferredItem<Item> PEENED_STEEL_GEAR = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("peened_steel_gear");
    /** Shot Peening Cabinet: a Steel Spring blasted with shot. */
    public static final DeferredItem<Item> PEENED_STEEL_SPRING = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("peened_steel_spring");
    /** Tube Mill: a Steel Sheet rolled and seam-welded, or 2 pierced from an ingot. */
    public static final DeferredItem<Item> STEEL_TUBE = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("steel_tube");
    /** Tube Mill: a Titanium Sheet rolled and seam-welded. */
    public static final DeferredItem<Item> TITANIUM_TUBE = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("titanium_tube");
    /** Isothermal Forge: a Titanium Ingot forged under Argon. */
    public static final DeferredItem<Item> TITANIUM_FORGING = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("titanium_forging");
    /** Ultrasonic Flaw Detector: a Steel Tube that passed the scan. */
    public static final DeferredItem<Item> CERTIFIED_STEEL_TUBE = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("certified_steel_tube");
    /** Ultrasonic Flaw Detector: a Machined Cast Iron Housing that passed the scan. */
    public static final DeferredItem<Item> CERTIFIED_CAST_IRON_HOUSING =
        CreateEvenMoreRecipes.ITEMS.registerSimpleItem("certified_cast_iron_housing");
    /** Ultrasonic Flaw Detector: a Titanium Forging that passed the scan. */
    public static final DeferredItem<Item> CERTIFIED_TITANIUM_FORGING =
        CreateEvenMoreRecipes.ITEMS.registerSimpleItem("certified_titanium_forging");

    // ---- Chat 5: Titanium (Anodizing Bath, Plate Heat Exchanger, EDM) and Blazesteel (Radiant Heat Wall, Soaking Pit)
    /** Anodizing Bath: a Titanium Sheet with a hard oxide skin. */
    public static final DeferredItem<Item> ANODIZED_TITANIUM_SHEET = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("anodized_titanium_sheet");
    /** Anodizing Bath: a Titanium Tube with a hard oxide skin. */
    public static final DeferredItem<Item> ANODIZED_TITANIUM_TUBE = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("anodized_titanium_tube");
    /** Plate Heat Exchanger: Anodized Sheets, gaskets, a port tube and a clamp spring, pressure-tested. */
    public static final DeferredItem<Item> STACKED_PLATE_PACK = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("stacked_plate_pack");
    /** Radiant Heat Wall: a Stacked Plate Pack brazed solid. */
    public static final DeferredItem<Item> BRAZED_PLATE_PACK = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("brazed_plate_pack");
    /** EDM: a Certified Titanium Forging eroded into a hardened die insert. */
    public static final DeferredItem<Item> FORGING_DIE_INSERT = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("forging_die_insert");
    /** EDM: a Titanium Carbide Bushing eroded into a nozzle too hard to cut. */
    public static final DeferredItem<Item> SPARK_CUT_NOZZLE = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("spark_cut_nozzle");
    /** Soaking Pit: a Steel Ingot heated through evenly. */
    public static final DeferredItem<Item> SOAKED_STEEL_BILLET = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("soaked_steel_billet");
    /** Soaking Pit: a Carbon Steel Ingot heated through evenly. */
    public static final DeferredItem<Item> SOAKED_CARBON_STEEL_BILLET =
        CreateEvenMoreRecipes.ITEMS.registerSimpleItem("soaked_carbon_steel_billet");

    // ---- Chat 6: Blazesteel (Drop Forge, Plasma Arc Furnace, Casting Pit, Mass Driver)
    /** Drop Forge: a Soaked Steel Billet struck into a dense blank. */
    public static final DeferredItem<Item> DROP_FORGED_STEEL_BLANK = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("drop_forged_steel_blank");
    /** Drop Forge: a Soaked Carbon Steel Billet struck into a dense blank. */
    public static final DeferredItem<Item> DROP_FORGED_CARBON_STEEL_BLANK =
        CreateEvenMoreRecipes.ITEMS.registerSimpleItem("drop_forged_carbon_steel_blank");
    /** Plasma Arc Furnace: a Drop-Forged Steel Blank with a nitrided skin. */
    public static final DeferredItem<Item> NITRIDED_STEEL_BLANK = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("nitrided_steel_blank");
    /** Plasma Arc Furnace: a Drop-Forged Carbon Steel Blank with a nitrided skin. */
    public static final DeferredItem<Item> NITRIDED_CARBON_STEEL_BLANK =
        CreateEvenMoreRecipes.ITEMS.registerSimpleItem("nitrided_carbon_steel_blank");
    /** Casting Pit: a huge Molten Carbon Steel casting. */
    public static final DeferredItem<Item> HEAVY_CARBON_STEEL_CASTING =
        CreateEvenMoreRecipes.ITEMS.registerSimpleItem("heavy_carbon_steel_casting");
    /** Mass Driver: a Nitrided Blank impact-bonded to a Brazed Plate Pack and a Blazesteel facing. */
    public static final DeferredItem<Item> IMPACT_BONDED_ARMOR_PLATE =
        CreateEvenMoreRecipes.ITEMS.registerSimpleItem("impact_bonded_armor_plate");

    // ---- Cryosteel chat 4: the Cryo Works (Cryogenic Treater, Superconductor Winder, Freeze Dryer, Cryo Shatter Mill)
    /** Cryogenic Treater: a Case-Hardened Gear soaked in Liquid Nitrogen or Helium. */
    public static final DeferredItem<Item> CRYO_TREATED_GEAR = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("cryo_treated_gear");
    /** Cryogenic Treater: a Case-Hardened Bearing Race, cold-stabilised; the core of a Superconducting Coil. */
    public static final DeferredItem<Item> CRYO_TREATED_BEARING_RACE = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("cryo_treated_bearing_race");
    /** Cryogenic Treater: a Carbon Steel Saw Blade, cold-stabilised. */
    public static final DeferredItem<Item> CRYO_TREATED_SAW_BLADE = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("cryo_treated_saw_blade");
    /** Cryogenic Treater: a Heavy Coil Spring, cold-stabilised. */
    public static final DeferredItem<Item> CRYO_TREATED_SPRING = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("cryo_treated_spring");
    /** Freeze Dryer: freeze-dried slime foam that insulates a superconductor. */
    public static final DeferredItem<Item> CRYO_INSULATION_PANEL = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("cryo_insulation_panel");
    /** Superconductor Winder: Cryosteel Wire wound on a Cryo-Treated Race, cooled by Liquid Helium. */
    public static final DeferredItem<Item> SUPERCONDUCTING_COIL = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("superconducting_coil");

    /** Molten Carbon Steel (90 mB = 1 ingot): remelts from ingots, casts in the Slag Molds. */
    public static final OreProcessing.Slurry MOLTEN_CARBON_STEEL = OreProcessing.molten("molten_carbon_steel", 0xFF5A6E96);

    static {
        for (Industry4Kind kind : Industry4Kind.values()) {
            RECIPE_TYPES.put(kind, WorkshopRecipeType.create(kind.recipeName, p -> new Industry4Recipe(kind, p)));
            MACHINES.put(kind, machine(kind, false));
            COMPRESSED.put(kind, machine(kind, true));
        }
    }

    private Industry4() {}

    private static Machine<Industry4MachineBlock, Industry4MachineBlockEntity> machine(Industry4Kind kind, boolean compressed) {
        String id = compressed ? kind.compressedId() : kind.id;
        Machine<Industry4MachineBlock, Industry4MachineBlockEntity> machine = WorkshopMachines.register(id,
            props -> new Industry4MachineBlock(props, kind, compressed),
            (type, pos, state) -> new Industry4MachineBlockEntity(type, pos, state, compressed),
            WorkshopMachines.properties(kind.colour));
        WorkshopMachines.armPoint(id, machine.block());
        return machine;
    }

    public static WorkshopRecipeType recipeType(Industry4Kind kind) {
        return RECIPE_TYPES.get(kind);
    }

    public static Machine<Industry4MachineBlock, Industry4MachineBlockEntity> machine(Industry4Kind kind) {
        return MACHINES.get(kind);
    }

    public static Machine<Industry4MachineBlock, Industry4MachineBlockEntity> compressedMachine(Industry4Kind kind) {
        return COMPRESSED.get(kind);
    }

    /** Called from {@code CreateEvenMoreRecipes} after {@code Workshop.register}: loading the class registers everything above. */
    public static void init() {
        com.more_recipes.even_more_recipes.industry4.decor.CarbonSteelDecor.init();
    }

    /** In {@code commonSetup}'s {@code enqueueWork}: stress impacts and the Workshop machine Display Source. */
    public static void commonSetup() {
        com.more_recipes.even_more_recipes.industry4.decor.CarbonSteelDecor.commonSetup();
        for (Industry4Kind kind : Industry4Kind.values()) {
            WorkshopMachines.stress(MACHINES.get(kind).block(), kind.stress, false);
            WorkshopMachines.stress(COMPRESSED.get(kind).block(), kind.stress, true);
            DisplaySource.BY_BLOCK.add(MACHINES.get(kind).block().get(), Workshop.MACHINE_DISPLAY_SOURCE.get());
            DisplaySource.BY_BLOCK.add(COMPRESSED.get(kind).block().get(), Workshop.MACHINE_DISPLAY_SOURCE.get());
        }
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        for (Industry4Kind kind : Industry4Kind.values()) {
            WorkshopMachineBlockEntity.registerCapabilities(event, MACHINES.get(kind).type().get());
            WorkshopMachineBlockEntity.registerCapabilities(event, COMPRESSED.get(kind).type().get());
        }
    }

    /** The chat 2 machine parts, in tab order (also the JEI info page's items). */
    public static List<DeferredItem<Item>> parts() {
        return List.of(REBAR, HEAVY_COIL_SPRING, CARBON_STEEL_BLADE, CARBON_STEEL_SAW_BLADE, WIRE_ROPE, CASE_HARDENED_GEAR,
            CASE_HARDENED_BEARING_RACE);
    }

    /** The chat 3 foundry-line parts, in tab order (also the JEI info page's items). */
    public static List<DeferredItem<Item>> castIronParts() {
        return List.of(SAND_CORE, SPENT_FOUNDRY_SAND, HOUSING_PATTERN, CAST_IRON_HOUSING, GROUND_CAST_IRON_HOUSING,
            MACHINED_CAST_IRON_HOUSING);
    }

    /** The chat 4 parts of the Steel line and the Isothermal Forge, in tab order (also the JEI info page's items). */
    public static List<DeferredItem<Item>> steelLineParts() {
        return List.of(FINE_STEEL_WIRE, PEENED_STEEL_GEAR, PEENED_STEEL_SPRING, STEEL_TUBE, TITANIUM_TUBE, TITANIUM_FORGING,
            CERTIFIED_STEEL_TUBE, CERTIFIED_CAST_IRON_HOUSING, CERTIFIED_TITANIUM_FORGING);
    }

    /** The chat 5 parts of the Titanium and Blazesteel machines, in tab order (also the JEI info page's items). */
    public static List<DeferredItem<Item>> heavyParts() {
        return List.of(ANODIZED_TITANIUM_SHEET, ANODIZED_TITANIUM_TUBE, STACKED_PLATE_PACK, BRAZED_PLATE_PACK, FORGING_DIE_INSERT,
            SPARK_CUT_NOZZLE, SOAKED_STEEL_BILLET, SOAKED_CARBON_STEEL_BILLET);
    }

    /** The chat 6 parts of the Blazesteel forge machines, in tab order (also the JEI info page's items). */
    public static List<DeferredItem<Item>> forgeParts() {
        return List.of(DROP_FORGED_STEEL_BLANK, DROP_FORGED_CARBON_STEEL_BLANK, NITRIDED_STEEL_BLANK, NITRIDED_CARBON_STEEL_BLANK,
            HEAVY_CARBON_STEEL_CASTING, IMPACT_BONDED_ARMOR_PLATE);
    }

    /** The Cryosteel chat 4 parts of the Cryo Works, in tab order (also the JEI info page's items). */
    public static List<DeferredItem<Item>> cryoParts() {
        return List.of(CRYO_TREATED_GEAR, CRYO_TREATED_BEARING_RACE, CRYO_TREATED_SAW_BLADE, CRYO_TREATED_SPRING,
            CRYO_INSULATION_PANEL, SUPERCONDUCTING_COIL);
    }

    /** The chain's intermediates and the machine parts, then the machines (base then Compressed, per kind). */
    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        items.add(DEGASSED_STEEL_BILLET.toStack());
        items.add(BLISTER_STEEL_BAR.toStack());
        for (DeferredItem<Item> part : parts())
            items.add(part.toStack());
        for (DeferredItem<Item> part : castIronParts())
            items.add(part.toStack());
        for (DeferredItem<Item> part : steelLineParts())
            items.add(part.toStack());
        for (DeferredItem<Item> part : heavyParts())
            items.add(part.toStack());
        for (DeferredItem<Item> part : forgeParts())
            items.add(part.toStack());
        for (DeferredItem<Item> part : cryoParts())
            items.add(part.toStack());
        items.addAll(com.more_recipes.even_more_recipes.industry4.decor.CarbonSteelDecor.tabItems());
        for (Industry4Kind kind : Industry4Kind.values()) {
            items.add(MACHINES.get(kind).stack());
            items.add(COMPRESSED.get(kind).stack());
        }
        return items;
    }
}
