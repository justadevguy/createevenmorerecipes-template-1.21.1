package com.more_recipes.even_more_recipes.deepfreeze;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.fluids.cold.ColdPlateBlockEntity;
import com.more_recipes.even_more_recipes.fluids.cold.ColdPlates;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.api.registry.CreateRegistries;
import com.simibubi.create.content.processing.sequenced.SequencedAssemblyItem;

import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Deep Freeze: more cryo machines, items and blocks around the cold system, gated by three new mechanisms that sit
 * between the Thermal Mechanism and the Cryo Mechanism ({@code Cryosteel.CRYO_MECHANISM} stays at the top, unchanged).
 * The ladder is Chilled &lt; Frozen &lt; Ice: each is a sequenced assembly on the one before (Chilled on a Thermal
 * Mechanism), so everything made from them inherits the Thermal gate. Recipes, textures, advancements and lang come
 * from {@code tools/deepfreeze/gen_deepfreeze.py}; the gate is {@code gates.json} {@code cold} +
 * {@code tools/check_gates.py} gate-cold; see {@code guide/systems/deep-freeze.md}.
 */
public final class DeepFreeze {
    /** CHILLED-level gate item (Ice Chest, Frost Sensor, Cold Manifold, Flash Freezer, Cryo Grenade, ...). */
    public static final DeferredItem<Item> CHILLED_MECHANISM = item("chilled_mechanism");
    public static final DeferredItem<SequencedAssemblyItem> INCOMPLETE_CHILLED_MECHANISM = incomplete("incomplete_chilled_mechanism");
    /** FROZEN-level gate item (Crystallizer, Deposition Chamber, Frozen Foods, Frost Armor, ...). */
    public static final DeferredItem<Item> FROZEN_MECHANISM = item("frozen_mechanism");
    public static final DeferredItem<SequencedAssemblyItem> INCOMPLETE_FROZEN_MECHANISM = incomplete("incomplete_frozen_mechanism");
    /** Cryogenic-level and top gate item (Cryo Launcher, Superconducting Magnet, Foundry and Hall controllers, ...). */
    public static final DeferredItem<Item> ICE_MECHANISM = item("ice_mechanism");
    public static final DeferredItem<SequencedAssemblyItem> INCOMPLETE_ICE_MECHANISM = incomplete("incomplete_ice_mechanism");

    // ---- Cold network (chat 2) ---------------------------------------------------------------------------------------

    private static BlockBehaviour.Properties metal(MapColor color) {
        return BlockBehaviour.Properties.of().mapColor(color).strength(4f, 8f).sound(SoundType.NETHERITE_BLOCK)
            .requiresCorrectToolForDrops();
    }

    /** Carries the best plate's cold along a line of up to 8 hops ({@link ColdManifoldBlock}). */
    public static final DeferredBlock<ColdManifoldBlock> COLD_MANIFOLD = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "cold_manifold", ColdManifoldBlock::new, metal(MapColor.COLOR_LIGHT_BLUE));
    public static final DeferredItem<BlockItem> COLD_MANIFOLD_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(COLD_MANIFOLD);

    /** A Cold Plate with 16,000 mB tanks, its own block entity type (Frozen Mechanism). */
    public static final DeferredBlock<CompressedColdPlateBlock> COMPRESSED_COLD_PLATE = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "compressed_cold_plate", CompressedColdPlateBlock::new, metal(MapColor.COLOR_LIGHT_BLUE));
    public static final DeferredItem<BlockItem> COMPRESSED_COLD_PLATE_ITEM =
        CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(COMPRESSED_COLD_PLATE);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ColdPlateBlockEntity>> COMPRESSED_COLD_PLATE_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("compressed_cold_plate", () -> BlockEntityType.Builder.of(
            (pos, state) -> new ColdPlateBlockEntity(DeepFreeze.COMPRESSED_COLD_PLATE_BE.get(), pos, state,
                CompressedColdPlateBlock.CAPACITY), COMPRESSED_COLD_PLATE.get()).build(null));

    /** Redstone and comparator output by the cold next to it ({@link FrostSensorBlock}). */
    public static final DeferredBlock<FrostSensorBlock> FROST_SENSOR = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "frost_sensor", FrostSensorBlock::new, metal(MapColor.COLOR_LIGHT_BLUE));
    public static final DeferredItem<BlockItem> FROST_SENSOR_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(FROST_SENSOR);

    /** Item-fed cold source ({@link IceChestBlock}). */
    public static final DeferredBlock<IceChestBlock> ICE_CHEST = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "ice_chest", IceChestBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.ICE).strength(3f, 6f)
            .sound(SoundType.GLASS).requiresCorrectToolForDrops());
    public static final DeferredItem<BlockItem> ICE_CHEST_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(ICE_CHEST);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<IceChestBlockEntity>> ICE_CHEST_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("ice_chest", () -> BlockEntityType.Builder.of(
            (pos, state) -> new IceChestBlockEntity(DeepFreeze.ICE_CHEST_BE.get(), pos, state), ICE_CHEST.get()).build(null));

    private static final DeferredRegister<DisplaySource> DISPLAY_SOURCES =
        DeferredRegister.create(CreateRegistries.DISPLAY_SOURCE, CreateEvenMoreRecipes.MODID);
    public static final DeferredHolder<DisplaySource, ColdReadoutDisplaySource> MANIFOLD_DISPLAY_SOURCE =
        DISPLAY_SOURCES.register("cold_manifold", () -> new ColdReadoutDisplaySource(ColdReadoutDisplaySource.Kind.MANIFOLD));
    public static final DeferredHolder<DisplaySource, ColdReadoutDisplaySource> SENSOR_DISPLAY_SOURCE =
        DISPLAY_SOURCES.register("frost_sensor", () -> new ColdReadoutDisplaySource(ColdReadoutDisplaySource.Kind.SENSOR));
    public static final DeferredHolder<DisplaySource, ColdReadoutDisplaySource> CHEST_DISPLAY_SOURCE =
        DISPLAY_SOURCES.register("ice_chest", () -> new ColdReadoutDisplaySource(ColdReadoutDisplaySource.Kind.CHEST));

    // ---- Cryo Works II (chat 3) ---------------------------------------------------------------------------------------

    /** Grown in the Cryo Crystallizer from Rime Dust and Chilled Brine; goes into Insulated Glass. */
    public static final DeferredItem<Item> RIME_CRYSTAL = item("rime_crystal");

    private static DeferredItem<Item> food(String id, int nutrition, float saturation) {
        return CreateEvenMoreRecipes.ITEMS.registerSimpleItem(id, new Item.Properties()
            .food(new FoodProperties.Builder().nutrition(nutrition).saturationModifier(saturation).build()));
    }

    /** The six Frozen Foods of the Flash Freezer: ready to eat, no cooking (Frozen Dough bakes to Bread). */
    public static final DeferredItem<Item> FROZEN_BERRIES = food("frozen_berries", 3, 0.5f);
    public static final DeferredItem<Item> FROZEN_FISH_FILLET = food("frozen_fish_fillet", 6, 0.7f);
    public static final DeferredItem<Item> FROZEN_MEAT_CUT = food("frozen_meat_cut", 8, 0.8f);
    public static final DeferredItem<Item> FROZEN_VEGETABLES = food("frozen_vegetables", 5, 0.7f);
    public static final DeferredItem<Item> FROZEN_DOUGH = item("frozen_dough");
    public static final DeferredItem<Item> FROZEN_TREAT = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("frozen_treat", new Item.Properties()
        .food(new FoodProperties.Builder().nutrition(4).saturationModifier(0.4f).fast().build()));

    private static BlockBehaviour.Properties glass(MapColor color) {
        return BlockBehaviour.Properties.of().mapColor(color).strength(0.6f).sound(SoundType.GLASS).noOcclusion()
            .isValidSpawn((s, l, p, e) -> false).isRedstoneConductor((s, l, p) -> false).isSuffocating((s, l, p) -> false)
            .isViewBlocking((s, l, p) -> false);
    }

    /** Glass coated with metal vapour in the Vacuum Deposition Chamber. */
    public static final DeferredBlock<TransparentBlock> MIRROR_GLASS = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "mirror_glass", TransparentBlock::new, glass(MapColor.COLOR_LIGHT_GRAY));
    public static final DeferredItem<BlockItem> MIRROR_GLASS_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(MIRROR_GLASS);
    /** Double glazing with a vacuum gap, sealed in the Vacuum Deposition Chamber. */
    public static final DeferredBlock<TransparentBlock> INSULATED_GLASS = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "insulated_glass", TransparentBlock::new, glass(MapColor.ICE));
    public static final DeferredItem<BlockItem> INSULATED_GLASS_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(INSULATED_GLASS);

    /** A magnet block of Cryosteel sheets and Superconducting Coils (Ice + Cryo Mechanism); a component for later chats. */
    public static final DeferredBlock<Block> SUPERCONDUCTING_MAGNET = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "superconducting_magnet", Block::new, metal(MapColor.COLOR_LIGHT_BLUE));
    public static final DeferredItem<BlockItem> SUPERCONDUCTING_MAGNET_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(SUPERCONDUCTING_MAGNET);
    public static final DeferredItem<SequencedAssemblyItem> INCOMPLETE_SUPERCONDUCTING_MAGNET = incomplete("incomplete_superconducting_magnet");

    /** Freeze-burst radii (blocks): Cryo Grenade 5, Cryo Rocket 6 (copied into lang, JEI and the guide). */
    public static final double CRYO_GRENADE_RADIUS = 5.0, CRYO_ROCKET_RADIUS = 6.0;

    // --- Chat 4: arsenal and gear ---
    /** Filled with Liquid Nitrogen at the Ordnance Filling Station; a freeze burst ({@link FreezeBurst}). */
    public static final DeferredItem<Item> CRYO_GRENADE = CreateEvenMoreRecipes.ITEMS.registerItem("cryo_grenade",
        p -> new com.more_recipes.even_more_recipes.tacz.arsenal.GrenadeItem(
            com.more_recipes.even_more_recipes.tacz.arsenal.GrenadeItem.GrenadeKind.CRYO, p));
    public static final DeferredItem<Item> CRYOSTEEL_SABER = CreateEvenMoreRecipes.ITEMS.registerItem("cryosteel_saber", CryosteelSaberItem::new);

    // --- Chat 5: the Magnetic Collector (the Boil-Off Turbine lives in BoilOff) ---
    /** Drags dropped items within 8 blocks to itself and into an inventory touching it ({@link MagneticCollectorBlock}). */
    public static final DeferredBlock<MagneticCollectorBlock> MAGNETIC_COLLECTOR = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "magnetic_collector", MagneticCollectorBlock::new, metal(MapColor.COLOR_LIGHT_BLUE));
    public static final DeferredItem<BlockItem> MAGNETIC_COLLECTOR_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(MAGNETIC_COLLECTOR);

    private DeepFreeze() {}

    private static DeferredItem<Item> item(String id) {
        return CreateEvenMoreRecipes.ITEMS.registerSimpleItem(id, new Item.Properties());
    }

    private static DeferredItem<SequencedAssemblyItem> incomplete(String id) {
        return CreateEvenMoreRecipes.ITEMS.registerItem(id, SequencedAssemblyItem::new, new Item.Properties().stacksTo(1));
    }

    /** Called from the mod constructor: loading the class adds the items to our register. */
    public static void init() {
        FrostArmor.init();
        BoilOff.init();
        DeepFreezeDecor.init();
    }

    /** Called from the mod constructor, after {@link #init()}. */
    public static void register(IEventBus modEventBus) {
        DISPLAY_SOURCES.register(modEventBus);
        FrostArmor.register(modEventBus);
    }

    /** In {@code commonSetup}'s {@code enqueueWork}. */
    public static void commonSetup() {
        DisplaySource.BY_BLOCK.add(COLD_MANIFOLD.get(), MANIFOLD_DISPLAY_SOURCE.get());
        DisplaySource.BY_BLOCK.add(FROST_SENSOR.get(), SENSOR_DISPLAY_SOURCE.get());
        DisplaySource.BY_BLOCK.add(ICE_CHEST.get(), CHEST_DISPLAY_SOURCE.get());
        DisplaySource.BY_BLOCK.add(COMPRESSED_COLD_PLATE.get(), ColdPlates.DISPLAY_SOURCE.get());
        BoilOff.commonSetup();
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, COMPRESSED_COLD_PLATE_BE.get(), (be, side) -> be.fluidHandler());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ICE_CHEST_BE.get(), (be, side) -> be.itemHandler());
        BoilOff.registerCapabilities(event);
    }

    /** The update's items for the mod's creative tab. */
    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new java.util.ArrayList<>(baseTabItems());
        items.add(CRYO_GRENADE.toStack());
        items.add(CRYOSTEEL_SABER.toStack());
        FrostArmor.pieces().forEach(p -> items.add(p.toStack()));
        items.addAll(BoilOff.tabItems());
        items.add(MAGNETIC_COLLECTOR_ITEM.toStack());
        items.addAll(DeepFreezeDecor.tabItems());
        return items;
    }

    private static List<ItemStack> baseTabItems() {
        return List.of(CHILLED_MECHANISM.toStack(), FROZEN_MECHANISM.toStack(), ICE_MECHANISM.toStack(),
            COLD_MANIFOLD_ITEM.toStack(), COMPRESSED_COLD_PLATE_ITEM.toStack(), FROST_SENSOR_ITEM.toStack(), ICE_CHEST_ITEM.toStack(),
            RIME_CRYSTAL.toStack(), FROZEN_BERRIES.toStack(), FROZEN_FISH_FILLET.toStack(), FROZEN_MEAT_CUT.toStack(),
            FROZEN_VEGETABLES.toStack(), FROZEN_DOUGH.toStack(), FROZEN_TREAT.toStack(), MIRROR_GLASS_ITEM.toStack(),
            INSULATED_GLASS_ITEM.toStack(), SUPERCONDUCTING_MAGNET_ITEM.toStack());
    }
}
