package com.more_recipes.even_more_recipes.traps;

import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.BLOCKS;
import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES;
import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.ITEMS;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.traps.blocks.BarbedWireBlock;
import com.more_recipes.even_more_recipes.traps.blocks.BearTrapBlock;
import com.more_recipes.even_more_recipes.traps.blocks.CatapultPadBlock;
import com.more_recipes.even_more_recipes.traps.blocks.ChemicalLandmineBlock;
import com.more_recipes.even_more_recipes.traps.blocks.ChemicalLandmineBlockEntity;
import com.more_recipes.even_more_recipes.traps.blocks.ClaymoreBlock;
import com.more_recipes.even_more_recipes.traps.blocks.ConcertinaWireBlock;
import com.more_recipes.even_more_recipes.traps.blocks.CzechHedgehogBlock;
import com.more_recipes.even_more_recipes.traps.blocks.EmbrasureBlock;
import com.more_recipes.even_more_recipes.traps.blocks.FluidSprayerTrapBlock;
import com.more_recipes.even_more_recipes.traps.blocks.FluidSprayerTrapBlockEntity;
import com.more_recipes.even_more_recipes.traps.blocks.FortificationBarrierBlock;
import com.more_recipes.even_more_recipes.traps.blocks.LandmineBlock;
import com.more_recipes.even_more_recipes.traps.blocks.MineSweeperBlock;
import com.more_recipes.even_more_recipes.traps.blocks.MineSweeperMovementBehaviour;
import com.more_recipes.even_more_recipes.traps.blocks.PitfallTrapdoorBlock;
import com.more_recipes.even_more_recipes.traps.blocks.RetractableSpikeBlock;
import com.more_recipes.even_more_recipes.traps.blocks.SpikeBlock;
import com.more_recipes.even_more_recipes.traps.blocks.SpinningGrinderBlock;
import com.more_recipes.even_more_recipes.traps.blocks.TrapKineticBlockEntity;
import com.more_recipes.even_more_recipes.traps.blocks.TripwirePostBlock;
import com.more_recipes.even_more_recipes.traps.tools.ExecutionerModuleItem;
import com.more_recipes.even_more_recipes.traps.tools.MineDetectorItem;
import com.more_recipes.even_more_recipes.traps.tools.WireCuttersItem;
import com.simibubi.create.api.behaviour.movement.MovementBehaviour;
import com.simibubi.create.api.stress.BlockStressValues;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Central registry holder for the Traps & Fortifications update.
 */
public final class Traps {

    private Traps() {}

    public static final List<DeferredItem<Item>> TAB_ITEMS = new ArrayList<>();
    public static final List<DeferredBlock<? extends Block>> OWNER_BLOCKS = new ArrayList<>();
    public static final List<DeferredBlock<? extends Block>> KINETIC_BLOCKS = new ArrayList<>();
    public static final List<DeferredBlock<? extends Block>> CHEMICAL_MINE_BLOCKS = new ArrayList<>();
    public static final List<DeferredBlock<? extends Block>> SPRAYER_BLOCKS = new ArrayList<>();

    public static final Map<TrapTier, DeferredBlock<SpikeBlock>> SPIKES = new EnumMap<>(TrapTier.class);
    public static final Map<TrapTier, DeferredBlock<SpikeBlock>> COMPRESSED_SPIKES = new EnumMap<>(TrapTier.class);
    public static final Map<TrapTier, DeferredBlock<RetractableSpikeBlock>> RETRACTABLE_SPIKES = new EnumMap<>(TrapTier.class);
    public static final Map<TrapTier, DeferredBlock<LandmineBlock>> LANDMINES = new EnumMap<>(TrapTier.class);
    public static final Map<TrapTier, DeferredBlock<BarbedWireBlock>> BARBED_WIRE = new EnumMap<>(TrapTier.class);
    public static final Map<TrapTier, DeferredBlock<ConcertinaWireBlock>> CONCERTINA_WIRE = new EnumMap<>(TrapTier.class);
    public static final Map<TrapTier, DeferredBlock<BearTrapBlock>> BEAR_TRAPS = new EnumMap<>(TrapTier.class);
    public static final Map<TrapTier, DeferredBlock<PitfallTrapdoorBlock>> PITFALL_TRAPDOORS = new EnumMap<>(TrapTier.class);

    public static final Map<TrapTier, DeferredBlock<ChemicalLandmineBlock>> CHEMICAL_MINES = new EnumMap<>(TrapTier.class);
    public static final Map<TrapTier, DeferredBlock<LandmineBlock>> CLUSTER_MINES = new EnumMap<>(TrapTier.class);
    public static final Map<TrapTier, DeferredBlock<BarbedWireBlock>> ELECTRIFIED_WIRE = new EnumMap<>(TrapTier.class);
    public static final Map<TrapTier, DeferredBlock<CatapultPadBlock>> CATAPULT_PADS = new EnumMap<>(TrapTier.class);
    public static final Map<TrapTier, DeferredBlock<SpinningGrinderBlock>> SPINNING_GRINDERS = new EnumMap<>(TrapTier.class);
    public static final Map<TrapTier, DeferredBlock<ClaymoreBlock>> CLAYMORES = new EnumMap<>(TrapTier.class);
    public static final Map<TrapTier, DeferredBlock<TripwirePostBlock>> TRIPWIRE_POSTS = new EnumMap<>(TrapTier.class);
    public static final Map<TrapTier, DeferredBlock<FluidSprayerTrapBlock>> FLUID_SPRAYERS = new EnumMap<>(TrapTier.class);
    public static final Map<TrapTier, DeferredBlock<CzechHedgehogBlock>> CZECH_HEDGEHOGS = new EnumMap<>(TrapTier.class);
    public static final Map<TrapTier, DeferredBlock<EmbrasureBlock>> EMBRASURES = new EnumMap<>(TrapTier.class);

    public static final DeferredBlock<FortificationBarrierBlock> SANDBAG_BARRIER;
    public static final DeferredBlock<FortificationBarrierBlock> GALVANIZED_HESCO_BARRIER;
    public static final DeferredBlock<FortificationBarrierBlock> STEEL_HESCO_BARRIER;
    public static final DeferredBlock<MineSweeperBlock> MINE_SWEEPER;

    public static final DeferredItem<Item> EXECUTIONER_MODULE;
    public static final DeferredItem<Item> IRON_WIRE_CUTTERS;
    public static final DeferredItem<Item> STEEL_WIRE_CUTTERS;
    public static final DeferredItem<Item> TITANIUM_WIRE_CUTTERS;
    public static final DeferredItem<Item> BRONZE_MINE_DETECTOR;
    public static final DeferredItem<Item> STEEL_MINE_DETECTOR;

    public static final Supplier<BlockEntityType<TrapOwnerBlockEntity>> TRAP_OWNER_BE;
    public static final Supplier<BlockEntityType<ChemicalLandmineBlockEntity>> CHEMICAL_LANDMINE_BE;
    public static final Supplier<BlockEntityType<FluidSprayerTrapBlockEntity>> FLUID_SPRAYER_BE;
    public static final Supplier<BlockEntityType<TrapKineticBlockEntity>> TRAP_KINETIC_BE;

    static {
        for (TrapTier tier : TrapTier.values()) {
            SPIKES.put(tier, registerOwnerBlock(tier.id + "_spikes",
                    () -> new SpikeBlock(tier, false, metalProps(tier, false))));
            COMPRESSED_SPIKES.put(tier, registerOwnerBlock("compressed_" + tier.id + "_spikes",
                    () -> new SpikeBlock(tier, true, metalProps(tier, false))));
            RETRACTABLE_SPIKES.put(tier, registerOwnerBlock(tier.id + "_retractable_spikes",
                    () -> new RetractableSpikeBlock(tier, metalProps(tier, true))));
            LANDMINES.put(tier, registerOwnerBlock(tier.id + "_landmine",
                    () -> new LandmineBlock(tier, false, metalProps(tier, false))));
            BARBED_WIRE.put(tier, registerOwnerBlock(tier.id + "_barbed_wire",
                    () -> new BarbedWireBlock(tier, false, metalProps(tier, false))));
            CONCERTINA_WIRE.put(tier, registerOwnerBlock(tier.id + "_concertina_wire",
                    () -> new ConcertinaWireBlock(tier, metalProps(tier, false))));
            BEAR_TRAPS.put(tier, registerOwnerBlock(tier.id + "_bear_trap",
                    () -> new BearTrapBlock(tier, metalProps(tier, false))));
            PITFALL_TRAPDOORS.put(tier, registerOwnerBlock(tier.id + "_pitfall_trapdoor",
                    () -> new PitfallTrapdoorBlock(tier, metalProps(tier, false))));
        }

        for (TrapTier tier : new TrapTier[] {
                TrapTier.BRONZE, TrapTier.CAST_IRON, TrapTier.STEEL, TrapTier.TITANIUM, TrapTier.BLAZESTEEL,
                TrapTier.CRYOSTEEL }) {
            DeferredBlock<ChemicalLandmineBlock> b = registerBlock(tier.id + "_chemical_landmine",
                    () -> new ChemicalLandmineBlock(tier, metalProps(tier, false)));
            CHEMICAL_MINES.put(tier, b);
            CHEMICAL_MINE_BLOCKS.add(b);
        }

        for (TrapTier tier : new TrapTier[] { TrapTier.STEEL, TrapTier.TITANIUM, TrapTier.BLAZESTEEL, TrapTier.CRYOSTEEL }) {
            CLUSTER_MINES.put(tier, registerOwnerBlock("compressed_" + tier.id + "_cluster_mine",
                    () -> new LandmineBlock(tier, true, metalProps(tier, false))));
            CLAYMORES.put(tier, registerOwnerBlock(tier.id + "_claymore_mine",
                    () -> new ClaymoreBlock(tier, metalProps(tier, false))));
        }

        for (TrapTier tier : new TrapTier[] { TrapTier.BRONZE, TrapTier.STEEL, TrapTier.TITANIUM, TrapTier.BLAZESTEEL, TrapTier.CRYOSTEEL }) {
            ELECTRIFIED_WIRE.put(tier, registerOwnerBlock(tier.id + "_electrified_wire",
                    () -> new BarbedWireBlock(tier, true, metalProps(tier, false))));
        }

        for (TrapTier tier : new TrapTier[] { TrapTier.IRON, TrapTier.BRONZE, TrapTier.STEEL }) {
            DeferredBlock<CatapultPadBlock> cat = registerBlock(tier.id + "_catapult_pad",
                    () -> new CatapultPadBlock(tier, metalProps(tier, true)));
            CATAPULT_PADS.put(tier, cat);
            KINETIC_BLOCKS.add(cat);
        }

        for (TrapTier tier : new TrapTier[] { TrapTier.IRON, TrapTier.BRONZE, TrapTier.STEEL, TrapTier.BLAZESTEEL, TrapTier.CRYOSTEEL }) {
            DeferredBlock<SpinningGrinderBlock> grin = registerBlock(tier.id + "_spinning_grinder",
                    () -> new SpinningGrinderBlock(tier, metalProps(tier, true)));
            SPINNING_GRINDERS.put(tier, grin);
            KINETIC_BLOCKS.add(grin);
        }

        for (TrapTier tier : new TrapTier[] { TrapTier.IRON, TrapTier.STEEL }) {
            TRIPWIRE_POSTS.put(tier, registerOwnerBlock(tier.id + "_tripwire_post",
                    () -> new TripwirePostBlock(tier, metalProps(tier, false))));
        }

        for (TrapTier tier : new TrapTier[] { TrapTier.BRONZE, TrapTier.STEEL, TrapTier.TITANIUM }) {
            DeferredBlock<FluidSprayerTrapBlock> spray = registerBlock(tier.id + "_fluid_sprayer_trap",
                    () -> new FluidSprayerTrapBlock(tier, metalProps(tier, true)));
            FLUID_SPRAYERS.put(tier, spray);
            SPRAYER_BLOCKS.add(spray);
        }

        for (TrapTier tier : new TrapTier[] { TrapTier.CAST_IRON, TrapTier.STEEL, TrapTier.TITANIUM }) {
            CZECH_HEDGEHOGS.put(tier, registerBlock(tier.id + "_czech_hedgehog",
                    () -> new CzechHedgehogBlock(tier, metalProps(tier, false))));
            EMBRASURES.put(tier, registerBlock(tier.id + "_embrasure",
                    () -> new EmbrasureBlock(metalProps(tier, true))));
        }

        SANDBAG_BARRIER = registerBlock("sandbag_barrier",
                () -> new FortificationBarrierBlock(false, BlockBehaviour.Properties.of()
                        .mapColor(MapColor.SAND).strength(2.0f, 18.0f).sound(SoundType.SAND).noOcclusion()));
        GALVANIZED_HESCO_BARRIER = registerBlock("galvanized_hesco_barrier",
                () -> new FortificationBarrierBlock(true, metalProps(TrapTier.GALVANIZED_IRON, true)));
        STEEL_HESCO_BARRIER = registerBlock("steel_hesco_barrier",
                () -> new FortificationBarrierBlock(true, metalProps(TrapTier.STEEL, true)));
        MINE_SWEEPER = registerBlock("mine_sweeper",
                () -> new MineSweeperBlock(metalProps(TrapTier.STEEL, false)));

        EXECUTIONER_MODULE = registerItem("executioner_module",
                () -> new ExecutionerModuleItem(new Item.Properties().stacksTo(16)));
        IRON_WIRE_CUTTERS = registerItem("iron_wire_cutters",
                () -> new WireCuttersItem(TrapTier.IRON, new Item.Properties().durability(250)));
        STEEL_WIRE_CUTTERS = registerItem("steel_wire_cutters",
                () -> new WireCuttersItem(TrapTier.STEEL, new Item.Properties().durability(900)));
        TITANIUM_WIRE_CUTTERS = registerItem("titanium_wire_cutters",
                () -> new WireCuttersItem(TrapTier.TITANIUM, new Item.Properties().durability(2000)));
        BRONZE_MINE_DETECTOR = registerItem("bronze_mine_detector",
                () -> new MineDetectorItem(TrapTier.BRONZE, 10, new Item.Properties().stacksTo(1)));
        STEEL_MINE_DETECTOR = registerItem("steel_mine_detector",
                () -> new MineDetectorItem(TrapTier.STEEL, 16, new Item.Properties().stacksTo(1)));

        TRAP_OWNER_BE = BLOCK_ENTITY_TYPES.register("trap_owner", () -> BlockEntityType.Builder.of(
                TrapOwnerBlockEntity::new,
                OWNER_BLOCKS.stream().map(DeferredBlock::get).toArray(Block[]::new)).build(null));
        CHEMICAL_LANDMINE_BE = BLOCK_ENTITY_TYPES.register("chemical_landmine", () -> BlockEntityType.Builder.of(
                ChemicalLandmineBlockEntity::new,
                CHEMICAL_MINE_BLOCKS.stream().map(DeferredBlock::get).toArray(Block[]::new)).build(null));
        FLUID_SPRAYER_BE = BLOCK_ENTITY_TYPES.register("fluid_sprayer_trap", () -> BlockEntityType.Builder.of(
                FluidSprayerTrapBlockEntity::new,
                SPRAYER_BLOCKS.stream().map(DeferredBlock::get).toArray(Block[]::new)).build(null));
        TRAP_KINETIC_BE = BLOCK_ENTITY_TYPES.register("trap_kinetic", () -> BlockEntityType.Builder.of(
                TrapKineticBlockEntity::new,
                KINETIC_BLOCKS.stream().map(DeferredBlock::get).toArray(Block[]::new)).build(null));
    }

    private static BlockBehaviour.Properties metalProps(TrapTier tier, boolean solid) {
        BlockBehaviour.Properties props = BlockBehaviour.Properties.of()
                .mapColor(tier.mapColor)
                .strength(2.5f + tier.grade * 0.5f, tier.blastResistance)
                .sound(SoundType.METAL)
                .requiresCorrectToolForDrops();
        if (!solid) {
            props = props.noOcclusion();
        }
        return props;
    }

    private static <T extends Block> DeferredBlock<T> registerOwnerBlock(String name, Supplier<T> sup) {
        DeferredBlock<T> block = registerBlock(name, sup);
        OWNER_BLOCKS.add(block);
        return block;
    }

    private static <T extends Block> DeferredBlock<T> registerBlock(String name, Supplier<T> sup) {
        DeferredBlock<T> block = BLOCKS.register(name, sup);
        DeferredItem<Item> item = ITEMS.register(name, () -> new BlockItem(block.get(), new Item.Properties()));
        TAB_ITEMS.add(item);
        return block;
    }

    private static DeferredItem<Item> registerItem(String name, Supplier<Item> sup) {
        DeferredItem<Item> item = ITEMS.register(name, sup);
        TAB_ITEMS.add(item);
        return item;
    }

    public static void init() {
        // Static block initializes all DeferredBlocks, DeferredItems, and BlockEntityTypes
    }

    public static void commonSetup() {
        MovementBehaviour.REGISTRY.register(MINE_SWEEPER.get(), new MineSweeperMovementBehaviour());
        for (DeferredBlock<? extends Block> b : KINETIC_BLOCKS) {
            BlockStressValues.IMPACTS.register(b.get(), () -> 4.0);
        }
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, CHEMICAL_LANDMINE_BE.get(),
                (be, side) -> be.tank);
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, FLUID_SPRAYER_BE.get(),
                (be, side) -> be.tank);
    }

    public static List<ItemStack> tabItems() {
        List<ItemStack> out = new ArrayList<>(TAB_ITEMS.size());
        for (DeferredItem<Item> item : TAB_ITEMS) {
            out.add(new ItemStack(item.get()));
        }
        return out;
    }
}
