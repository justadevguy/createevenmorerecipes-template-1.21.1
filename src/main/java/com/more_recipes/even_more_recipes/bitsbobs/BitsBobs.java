package com.more_recipes.even_more_recipes.bitsbobs;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.mojang.serialization.Codec;
import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.fluids.mechanics.CorrosionData;
import com.more_recipes.even_more_recipes.fluids.mechanics.FluidDecay;
import com.more_recipes.even_more_recipes.bitsbobs.storage.BitsStorage;
import com.more_recipes.even_more_recipes.fabrication.FabricationDisplaySources;
import com.more_recipes.even_more_recipes.hardware.upgrade.MachineUpgradeItem;
import com.more_recipes.even_more_recipes.hardware.upgrade.MachineUpgradeItem.Kind;
import com.more_recipes.even_more_recipes.workshop.machine.MachineLayout;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType;
import com.simibubi.create.api.behaviour.display.DisplaySource;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * The Bits & Bobs update: small parts (washers, screws, studs, staples, ...) in nine metals that ONLY new machines make.
 * This holder (hooked into {@code Fabrication}, one line per method) registers the ten machines (four of chat 1,
 * Gear Shaper, Ring Roller and Bearing Assembler of chat 2, Micro Moulder, Kitting Bench and Plating Barrel of chat 3),
 * their recipe types, the 22 forms x 9 metals = 198 part items, the four soft parts, the eight packs, the `plated`
 * data component, the three Machine Upgrades and (through {@link SprocketDrives} and {@link BitsStorage}) the Sprocket
 * Chain Drives, the Parts Hopper, the Parts Cabinet and the 48 kegs. Ids, tags, textures and recipes are generated from
 * {@code tools/smallparts/forms.py}; keep {@link #METAL_IDS}, {@link #FORMS} and the machine table in step with it.
 * See {@code guide/systems/bitsbobs.md}.
 */
public final class BitsBobs {

    /** Metals with a part of every form (the plan leaves a hook for the alloys: add the id here and in forms.py). */
    public static final List<String> METAL_IDS = List.of("iron", "brass", "bronze", "cast_iron", "steel", "stainless_steel",
        "titanium", "carbon_steel", "cryosteel");

    /** A form: item-id suffix and the machine that makes it. */
    public record Form(String id, String machine) {}

    public static final List<Form> FORMS = List.of(
        new Form("washer", "washer_punch"), new Form("lock_washer", "washer_punch"),
        new Form("shim", "washer_punch"), new Form("circlip", "washer_punch"),
        new Form("screw", "cold_header"), new Form("hex_nut", "cold_header"),
        new Form("blind_rivet", "cold_header"), new Form("ferrule", "cold_header"),
        new Form("stud", "thread_roller"), new Form("threaded_rod", "thread_roller"),
        new Form("staple", "wire_former"), new Form("cotter_pin", "wire_former"),
        new Form("hook_and_eye", "wire_former"),
        new Form("bevel_gear", "gear_shaper"), new Form("worm_gear", "gear_shaper"),
        new Form("helical_gear", "gear_shaper"), new Form("rack", "gear_shaper"), new Form("sprocket", "gear_shaper"),
        new Form("piston_ring", "ring_roller"), new Form("collar", "ring_roller"),
        new Form("roller_bearing", "bearing_assembler"), new Form("thrust_bearing", "bearing_assembler"));

    /** The soft parts of the Micro Moulder (no metal, no metal prefix in the id). */
    public static final List<String> SOFT_IDS = List.of("o_ring", "grommet", "nylon_washer", "cable_tie");

    /** The eight Kitting Bench packs: standard (iron-class parts) and heavy (steel / titanium) of four kinds. */
    public static final List<String> PACK_IDS = List.of("fastener_pack", "heavy_fastener_pack", "bearing_pack", "heavy_bearing_pack",
        "seal_pack", "heavy_seal_pack", "drive_pack", "heavy_drive_pack");

    /** The `plated` data component (Plating Barrel): corrosion-resistant fasteners; see {@link #onRightClickBlock}. */
    public static final DeferredRegister.DataComponents COMPONENTS =
        DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, CreateEvenMoreRecipes.MODID);
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Boolean>> PLATED =
        COMPONENTS.registerComponentType("plated", b -> b.persistent(Codec.BOOL).networkSynchronized(ByteBufCodecs.BOOL));

    public static final TagKey<Item> FERRULES = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", "ferrules"));
    public static final TagKey<Item> COLLARS = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", "collars"));

    /** Every part made by the Bits & Bobs machines (all chats add their forms to this tag by generator). */
    public static final TagKey<Item> PARTS_TAG = TagKey.create(Registries.ITEM,
        ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "bits_bobs_parts"));

    public static final WorkshopRecipeType PUNCHING = WorkshopRecipeType.create("punching",
        params -> new BitsRecipe(BitsBobs.PUNCHING, params));
    public static final WorkshopRecipeType COLD_HEADING = WorkshopRecipeType.create("cold_heading",
        params -> new BitsRecipe(BitsBobs.COLD_HEADING, params));
    public static final WorkshopRecipeType THREAD_ROLLING = WorkshopRecipeType.create("thread_rolling",
        params -> new BitsRecipe(BitsBobs.THREAD_ROLLING, params));
    public static final WorkshopRecipeType WIRE_FORMING = WorkshopRecipeType.create("wire_forming",
        params -> new BitsRecipe(BitsBobs.WIRE_FORMING, params));

    public static final WorkshopRecipeType GEAR_SHAPING = WorkshopRecipeType.create("gear_shaping",
        params -> new BitsRecipe(BitsBobs.GEAR_SHAPING, params));
    public static final WorkshopRecipeType RING_ROLLING = WorkshopRecipeType.create("ring_rolling",
        params -> new BitsRecipe(BitsBobs.RING_ROLLING, params));
    public static final WorkshopRecipeType BEARING_ASSEMBLY = WorkshopRecipeType.create("bearing_assembly",
        params -> new BitsRecipe(BitsBobs.BEARING_ASSEMBLY, params));

    public static final WorkshopRecipeType MICRO_MOULDING = WorkshopRecipeType.create("micro_moulding",
        params -> new BitsRecipe(BitsBobs.MICRO_MOULDING, params));
    public static final WorkshopRecipeType KITTING = WorkshopRecipeType.create("kitting",
        params -> new BitsRecipe(BitsBobs.KITTING, params));
    public static final WorkshopRecipeType PLATING = WorkshopRecipeType.create("plating",
        params -> new BitsRecipe(BitsBobs.PLATING, params));
    public static final WorkshopRecipeType RIVETING = WorkshopRecipeType.create("riveting",
        params -> new BitsRecipe(BitsBobs.RIVETING, params));

    /** Machine id -> machine, in tab order. */
    public static final Map<String, Machine<BitsMachineBlock, BitsMachineBlockEntity>> MACHINES = new LinkedHashMap<>();
    private static final Map<String, WorkshopRecipeType> TYPES = new LinkedHashMap<>();
    private static final Map<String, Double> STRESS = new LinkedHashMap<>();
    /** Ids of the Compressed twins (`compressed_<machine>`): 8x the stress, 2x the speed, batches of 16, 12 output slots. */
    private static final java.util.Set<String> COMPRESSED_IDS = new java.util.LinkedHashSet<>();
    /** The form machines that have a Compressed twin (all seven: the twins are built by {@link #compressedTwin}). */
    public static final List<String> TWIN_BASES = List.of("washer_punch", "cold_header", "thread_roller", "wire_former",
        "gear_shaper", "ring_roller", "bearing_assembler");

    /** Roller Bearing Kit (Bearing kind): stress x0.60, between the Fortified Steel (0.62) and Titanium (0.55) kits. */
    public static final DeferredItem<MachineUpgradeItem> ROLLER_BEARING_KIT = upgrade("roller_bearing_kit", Kind.BEARING, 1, 0.60f);
    /** Worm Gearset (Gearset kind): speed x1.75 at only +5% stress, the efficient gearset. */
    public static final DeferredItem<MachineUpgradeItem> WORM_GEARSET = upgrade("worm_gearset", Kind.GEARSET, 1.75f, 1.05f);
    /** Seal Kit (Seal kind): the machine draws no stress while it has nothing to do (see {@code KineticNetworkSealMixin}). */
    public static final DeferredItem<MachineUpgradeItem> SEAL_KIT = upgrade("seal_kit", Kind.SEAL, 1, 1);

    /** Part id (`steel_washer`, soft parts `o_ring`...) -> item, in tab order (by form, then metal, then the soft parts). */
    public static final Map<String, DeferredItem<Item>> PARTS = new LinkedHashMap<>();
    /** Pack id -> item (Kitting Bench output). */
    public static final Map<String, DeferredItem<Item>> PACKS = new LinkedHashMap<>();
    /** The two Riveting Station products (components, not small parts: they are in no hardware tag). */
    public static final List<String> RIVETED_IDS = List.of("riveted_tank_plate", "reinforced_frame");
    public static final Map<String, DeferredItem<Item>> RIVETED = new LinkedHashMap<>();

    static {
        machine("washer_punch", PUNCHING, 4, MapColor.COLOR_GRAY);
        machine("cold_header", COLD_HEADING, 8, MapColor.COLOR_YELLOW);
        machine("thread_roller", THREAD_ROLLING, 8, MapColor.COLOR_ORANGE);
        machine("wire_former", WIRE_FORMING, 6, MapColor.COLOR_ORANGE);
        machine("gear_shaper", GEAR_SHAPING, 12, MapColor.COLOR_LIGHT_GRAY);
        machine("ring_roller", RING_ROLLING, 10, MapColor.COLOR_BLACK);
        machine("bearing_assembler", BEARING_ASSEMBLY, 12, MapColor.COLOR_LIGHT_BLUE);
        machine("micro_moulder", MICRO_MOULDING, 6, MapColor.COLOR_LIGHT_GRAY);
        machine("kitting_bench", KITTING, 4, MapColor.COLOR_YELLOW);
        machine("plating_barrel", PLATING, 6, MapColor.COLOR_CYAN);
        machine("riveting_station", RIVETING, 8, MapColor.COLOR_GRAY);
        for (String base : TWIN_BASES)
            compressedTwin(base);
        for (Form form : FORMS)
            for (String metal : METAL_IDS) {
                String id = metal + "_" + form.id();
                PARTS.put(id, CreateEvenMoreRecipes.ITEMS.registerItem(id, props -> new BitsPartItem(props, form.machine())));
            }
        for (String id : SOFT_IDS)
            PARTS.put(id, CreateEvenMoreRecipes.ITEMS.registerItem(id, props -> new BitsPartItem(props, "micro_moulder")));
        for (String id : PACK_IDS)
            PACKS.put(id, CreateEvenMoreRecipes.ITEMS.registerItem(id, props -> new BitsPartItem(props.stacksTo(16), "kitting_bench")));
        for (String id : RIVETED_IDS)
            RIVETED.put(id, CreateEvenMoreRecipes.ITEMS.registerItem(id, props -> new BitsPartItem(props, "riveting_station")));
    }

    private BitsBobs() {}

    private static DeferredItem<MachineUpgradeItem> upgrade(String id, Kind kind, float speed, float stress) {
        return CreateEvenMoreRecipes.ITEMS.registerItem(id,
            props -> new MachineUpgradeItem(props.stacksTo(16), kind, speed, stress, 0, false));
    }

    private static void machine(String id, WorkshopRecipeType type, double stress, MapColor colour) {
        register(id, type, stress, colour, false);
    }

    /** The Compressed twin of a form machine: same recipes, `compressed_<id>`; see {@link BitsMachineBlockEntity}. */
    private static void compressedTwin(String base) {
        register("compressed_" + base, TYPES.get(base), STRESS.get(base), MapColor.COLOR_LIGHT_BLUE, true);
    }

    private static void register(String id, WorkshopRecipeType type, double stress, MapColor colour, boolean compressed) {
        MACHINES.put(id, WorkshopMachines.register(id,
            props -> new BitsMachineBlock(props, id),
            (blockEntityType, pos, state) -> new BitsMachineBlockEntity(blockEntityType, pos, state, type, layoutOf(id), compressed),
            WorkshopMachines.properties(colour)));
        TYPES.put(id, type);
        STRESS.put(id, stress);
        if (compressed)
            COMPRESSED_IDS.add(id);
        WorkshopMachines.armPoint(id, MACHINES.get(id).block());
    }

    /** The Kitting Bench and Riveting Station have four input slots (they take up to four different parts), the others two. */
    public static MachineLayout layoutOf(String machineId) {
        if (machineId.equals("kitting_bench") || machineId.equals("riveting_station"))
            return MachineLayout.items(4, 2);
        return COMPRESSED_IDS.contains(machineId) ? BitsMachineBlockEntity.LAYOUT.compressed() : BitsMachineBlockEntity.LAYOUT;
    }

    /** Whether this machine id is a Compressed twin. */
    public static boolean isCompressedTwin(String machineId) {
        return COMPRESSED_IDS.contains(machineId);
    }

    public static WorkshopRecipeType recipeTypeOf(String machineId) {
        return TYPES.get(machineId);
    }

    /** Stress per RPM of a machine (4 Washer Punch, 8 Cold Header, 8 Thread Roller, 6 Wire Former, 12 Gear Shaper, 10 Ring Roller, 12 Bearing Assembler). */
    public static double stressOf(String machineId) {
        return STRESS.get(machineId);
    }

    /** Called from {@code Fabrication.init()}: loading the class registers everything above. */
    public static void init() {
        SprocketDrives.init();
        BitsStorage.init();
        BitsDrives.init();
    }

    /** Called from {@code Fabrication.register}: the data component and the storage menus. */
    public static void register(IEventBus modEventBus) {
        COMPONENTS.register(modEventBus);
        BitsStorage.register(modEventBus);
    }

    /** In {@code commonSetup}'s {@code enqueueWork}: stress values and Display Links. */
    public static void commonSetup() {
        MACHINES.forEach((id, machine) -> {
            WorkshopMachines.stress(machine.block(), stressOf(id), COMPRESSED_IDS.contains(id));
            DisplaySource.BY_BLOCK.add(machine.block().get(), FabricationDisplaySources.MACHINE.get());
        });
        SprocketDrives.commonSetup();
        BitsDrives.commonSetup();
        NeoForge.EVENT_BUS.addListener(BitsBobs::onRightClickBlock);
    }

    /**
     * A plated Ferrule or Collar on a pipe, pump, valve or tank armours that block against corrosion for good (until it
     * breaks): the corrosion stage is cleared and {@code FluidDecay} never advances it again.
     */
    private static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        ItemStack stack = event.getItemStack();
        if (!stack.getOrDefault(PLATED.get(), false) || !(stack.is(FERRULES) || stack.is(COLLARS)))
            return;
        BlockPos pos = event.getPos();
        if (!FluidDecay.handles(event.getLevel().getBlockState(pos).getBlock()))
            return;
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.sidedSuccess(event.getLevel().isClientSide));
        if (!(event.getLevel() instanceof ServerLevel level))
            return;
        Player player = event.getEntity();
        CorrosionData data = CorrosionData.get(level);
        if (data.isPlated(pos)) {
            player.displayClientMessage(Component.translatable("createevenmorerecipes.bitsbobs.armour.already"), true);
            return;
        }
        data.plate(pos);
        if (!player.getAbilities().instabuild)
            stack.shrink(1);
        level.playSound(null, pos, SoundEvents.ANVIL_USE, SoundSource.BLOCKS, 0.4f, 1.8f);
        level.sendParticles(ParticleTypes.WAX_ON, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 8, 0.4, 0.4, 0.4, 0);
        player.displayClientMessage(Component.translatable("createevenmorerecipes.bitsbobs.armour.done"), true);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        MACHINES.values().forEach(machine -> WorkshopMachineBlockEntity.registerCapabilities(event, machine.type().get()));
        BitsStorage.registerCapabilities(event);
        BitsDrives.registerCapabilities(event);
    }

    /** The three Bits & Bobs Machine Upgrades (fitted like every other upgrade; tab and JEI list them here). */
    public static List<ItemStack> upgradeStacks() {
        return List.of(ROLLER_BEARING_KIT.toStack(), WORM_GEARSET.toStack(), SEAL_KIT.toStack());
    }

    /** The machines, the Sprocket Chain Drives, the upgrades, the Parts Hopper / Cabinet and kegs, the packs, then every part by form and metal. */
    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        MACHINES.values().forEach(machine -> items.add(machine.stack()));
        SprocketDrives.tabItems(items);
        BitsDrives.tabItems(items);
        items.addAll(upgradeStacks());
        BitsStorage.tabItems(items);
        PACKS.values().forEach(pack -> items.add(pack.toStack()));
        RIVETED.values().forEach(item -> items.add(item.toStack()));
        PARTS.values().forEach(part -> items.add(part.toStack()));
        return items;
    }
}
