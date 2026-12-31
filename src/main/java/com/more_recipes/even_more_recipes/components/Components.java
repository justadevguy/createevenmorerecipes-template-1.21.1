package com.more_recipes.even_more_recipes.components;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.bitsbobs.BitsMachineBlockEntity;
import com.more_recipes.even_more_recipes.bitsbobs.BitsRecipe;
import com.more_recipes.even_more_recipes.fabrication.FabricationDisplaySources;
import com.more_recipes.even_more_recipes.workshop.machine.MachineLayout;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType;
import com.simibubi.create.api.behaviour.display.DisplaySource;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * The Small Items update: small component items (resistors, diodes, ...) that ONLY the component machines make, and the
 * machines themselves. Chat 1 builds the Component Assembler (passive parts) and the Precision Assembler (active parts).
 * A machine is a Bits &amp; Bobs machine (the same block entity, {@link BitsRecipe} and filter), so this holder only has the
 * table: ids, parts and recipe types are written by {@code tools/components/comp_table.py}; keep {@link #MACHINE_IDS} and
 * {@link #PARTS} in step with it. See {@code guide/systems/components.md}.
 */
public final class Components {

    /** A component: item id, its kind (`passive`, `active`, `mechanical`, `drive`, `fluid`, `optical`, `sensor`, `industrial`, `precision`) and the machine that makes it. */
    public record Part(String id, String kind, String machine) {}

    public static final List<String> MACHINE_IDS = List.of("component_assembler", "precision_assembler", "vacuum_sealer", "photonics_bench");

    public static final List<Part> PARTS = List.of(
        new Part("resistor", "passive", "component_assembler"), new Part("capacitor", "passive", "component_assembler"),
        new Part("inductor_coil", "passive", "component_assembler"), new Part("ferrite_magnet", "passive", "component_assembler"),
        new Part("fuse", "passive", "component_assembler"), new Part("bare_pcb", "passive", "component_assembler"),
        new Part("diode", "active", "precision_assembler"), new Part("transistor", "active", "precision_assembler"),
        new Part("led", "active", "precision_assembler"), new Part("piezo_element", "active", "precision_assembler"),
        new Part("relay", "active", "precision_assembler"), new Part("circuit_board", "active", "precision_assembler"),
        // chat 2: mechanical (Component Assembler), drive (Precision Assembler), fluid and heat (Vacuum Sealer)
        new Part("escapement", "mechanical", "component_assembler"), new Part("cam", "mechanical", "component_assembler"),
        new Part("ratchet", "mechanical", "component_assembler"), new Part("governor_weight", "mechanical", "component_assembler"),
        new Part("clutch_plate", "mechanical", "component_assembler"),
        new Part("planetary_gear_set", "drive", "precision_assembler"), new Part("servo_motor", "drive", "precision_assembler"),
        new Part("stepper_motor", "drive", "precision_assembler"),
        new Part("check_valve", "fluid", "vacuum_sealer"), new Part("diaphragm", "fluid", "vacuum_sealer"),
        new Part("nozzle_tip", "fluid", "vacuum_sealer"), new Part("impeller", "fluid", "vacuum_sealer"),
        new Part("filter_element", "fluid", "vacuum_sealer"), new Part("heating_element", "fluid", "vacuum_sealer"),
        new Part("pressure_sensor", "fluid", "vacuum_sealer"),
        // chat 3: optical (Photonics Bench), sensors (Precision Assembler), industrial grade (Precision Assembler), precision grade (Photonics Bench)
        new Part("mirror", "optical", "photonics_bench"), new Part("photodiode", "optical", "photonics_bench"),
        new Part("laser_diode", "optical", "photonics_bench"), new Part("beam_splitter", "optical", "photonics_bench"),
        new Part("fibre_optic_strand", "optical", "photonics_bench"),
        new Part("hall_sensor", "sensor", "precision_assembler"), new Part("radio_antenna", "sensor", "precision_assembler"),
        new Part("accelerometer", "sensor", "precision_assembler"), new Part("thermopile", "sensor", "precision_assembler"),
        new Part("crystal_resonator", "sensor", "precision_assembler"), new Part("gyroscope", "sensor", "precision_assembler"),
        new Part("industrial_resistor", "industrial", "precision_assembler"),
        new Part("industrial_capacitor", "industrial", "precision_assembler"),
        new Part("industrial_inductor", "industrial", "precision_assembler"),
        new Part("industrial_servo", "industrial", "precision_assembler"),
        new Part("precision_resistor", "precision", "photonics_bench"), new Part("precision_capacitor", "precision", "photonics_bench"),
        new Part("precision_inductor", "precision", "photonics_bench"), new Part("precision_servo", "precision", "photonics_bench"));

    /** Every component (all chats add their kinds to this tag by generator). */
    public static final TagKey<Item> PARTS_TAG = TagKey.create(Registries.ITEM,
        ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "components"));

    public static final WorkshopRecipeType COMPONENT_ASSEMBLY = WorkshopRecipeType.create("component_assembly",
        params -> new BitsRecipe(Components.COMPONENT_ASSEMBLY, params));
    public static final WorkshopRecipeType PRECISION_ASSEMBLY = WorkshopRecipeType.create("precision_assembly",
        params -> new BitsRecipe(Components.PRECISION_ASSEMBLY, params));

    public static final WorkshopRecipeType VACUUM_SEALING = WorkshopRecipeType.create("vacuum_sealing",
        params -> new BitsRecipe(Components.VACUUM_SEALING, params));

    public static final WorkshopRecipeType PHOTONIC_ASSEMBLY = WorkshopRecipeType.create("photonic_assembly",
        params -> new BitsRecipe(Components.PHOTONIC_ASSEMBLY, params));

    /** Four input slots (a recipe takes up to four different inputs) and four output slots. */
    public static final MachineLayout LAYOUT = MachineLayout.items(4, 4);

    /** Machine id -> machine, in tab order. */
    public static final Map<String, Machine<ComponentMachineBlock, BitsMachineBlockEntity>> MACHINES = new LinkedHashMap<>();
    private static final Map<String, WorkshopRecipeType> TYPES = new LinkedHashMap<>();
    private static final Map<String, Double> STRESS = new LinkedHashMap<>();
    private static final java.util.Set<String> COMPRESSED = new java.util.LinkedHashSet<>();
    /** Part id -> item, in tab order. */
    public static final Map<String, DeferredItem<Item>> ITEMS = new LinkedHashMap<>();

    static {
        machine("component_assembler", COMPONENT_ASSEMBLY, 6, MapColor.COLOR_ORANGE);
        machine("precision_assembler", PRECISION_ASSEMBLY, 10, MapColor.COLOR_LIGHT_BLUE);
        machine("vacuum_sealer", VACUUM_SEALING, 8, MapColor.COLOR_GRAY);
        machine("photonics_bench", PHOTONIC_ASSEMBLY, 12, MapColor.COLOR_CYAN);
        // chat 5: the Compressed twins (2x speed, 16 runs per cycle, 12 outputs, 8x stress), same recipes
        for (String base : MACHINE_IDS)
            twin(base);
        for (Part part : PARTS)
            ITEMS.put(part.id(), CreateEvenMoreRecipes.ITEMS.registerItem(part.id(), props -> new ComponentPartItem(props, part.machine())));
    }

    private Components() {}

    private static void machine(String id, WorkshopRecipeType type, double stress, MapColor colour) {
        register(id, type, stress, colour, false);
    }

    /** The Compressed twin of a base machine: `compressed_<id>`, same recipe type. */
    private static void twin(String base) {
        register("compressed_" + base, TYPES.get(base), STRESS.get(base), MapColor.COLOR_LIGHT_BLUE, true);
    }

    private static void register(String id, WorkshopRecipeType type, double stress, MapColor colour, boolean compressed) {
        MachineLayout layout = compressed ? LAYOUT.compressed() : LAYOUT;
        MACHINES.put(id, WorkshopMachines.register(id,
            props -> new ComponentMachineBlock(props, id),
            (blockEntityType, pos, state) -> new BitsMachineBlockEntity(blockEntityType, pos, state, type, layout, compressed),
            WorkshopMachines.properties(colour)));
        TYPES.put(id, type);
        STRESS.put(id, stress);
        if (compressed)
            COMPRESSED.add(id);
        WorkshopMachines.armPoint(id, MACHINES.get(id).block());
    }

    /** Whether this machine id is a Compressed twin. */
    public static boolean isCompressedTwin(String machineId) {
        return COMPRESSED.contains(machineId);
    }

    public static WorkshopRecipeType recipeTypeOf(String machineId) {
        return TYPES.get(machineId);
    }

    /** Stress per RPM of a machine (6 Component Assembler, 10 Precision Assembler, 8 Vacuum Sealer, 12 Photonics Bench). */
    public static double stressOf(String machineId) {
        return STRESS.get(machineId);
    }

    /** Called from {@code Fabrication.init()}: loading the class registers everything above. */
    public static void init() {
        com.more_recipes.even_more_recipes.components.gadgets.ComponentGadgets.init(); // chat 4: gadgets, valve, light pipe
        com.more_recipes.even_more_recipes.components.decor.ComponentDecor.init(); // chat 5: Circuit Panel set, Fibre Lamp
    }

    /** In {@code commonSetup}'s {@code enqueueWork}: stress values and Display Links. */
    public static void commonSetup() {
        MACHINES.forEach((id, machine) -> {
            WorkshopMachines.stress(machine.block(), stressOf(id), COMPRESSED.contains(id));
            DisplaySource.BY_BLOCK.add(machine.block().get(), FabricationDisplaySources.MACHINE.get());
        });
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        MACHINES.values().forEach(machine -> WorkshopMachineBlockEntity.registerCapabilities(event, machine.type().get()));
        com.more_recipes.even_more_recipes.components.gadgets.ComponentGadgets.registerCapabilities(event);
    }

    /** The machines, then every part by kind. */
    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        MACHINES.values().forEach(machine -> items.add(machine.stack()));
        ITEMS.values().forEach(part -> items.add(part.toStack()));
        items.addAll(com.more_recipes.even_more_recipes.components.gadgets.ComponentGadgets.tabItems());
        items.addAll(com.more_recipes.even_more_recipes.components.decor.ComponentDecor.tabItems());
        return items;
    }
}
