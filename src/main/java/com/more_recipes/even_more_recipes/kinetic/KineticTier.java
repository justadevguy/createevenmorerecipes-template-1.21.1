package com.more_recipes.even_more_recipes.kinetic;

import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.BLOCKS;
import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES;
import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.ITEMS;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.ore_processing.OreProcessing;
import com.simibubi.create.content.decoration.encasing.CasingBlock;
import com.simibubi.create.content.decoration.encasing.EncasingRegistry;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.simpleRelays.SimpleKineticBlockEntity;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.processing.sequenced.SequencedAssemblyItem;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * The Kinetic tier: a steel-grey, power-grid-themed tier made with the Kinetic Mechanism (sequenced assembly on a
 * Parallel Mechanism), beside the Network tier. Later stages add generators, stress storage, transmission, tools and
 * pistons here; this holder owns the foundations: the Kinetic Mechanism, Gear Oil, the Steel Casing and the
 * steel-encased shaft and cogwheels. Loading this class adds its entries to the shared registers.
 */
public final class KineticTier {

    // Kinetic Mechanism (recipe/sequenced_assembly/kinetic_mechanism.json).
    public static final DeferredItem<Item> KINETIC_MECHANISM = ITEMS.registerSimpleItem("kinetic_mechanism");
    public static final DeferredItem<SequencedAssemblyItem> INCOMPLETE_KINETIC_MECHANISM = ITEMS.registerItem(
        "incomplete_kinetic_mechanism", SequencedAssemblyItem::new, new Item.Properties().stacksTo(1));

    /** Gear Oil's tint over the shared slurry textures: an amber brown. Bucketless and blockless, like Molten Blaze. */
    public static final int GEAR_OIL_TINT = 0xFFB8862B;
    public static final OreProcessing.Slurry GEAR_OIL = OreProcessing.slurry("gear_oil", GEAR_OIL_TINT, false);

    // Steel Casing: Create's casing blocks, connected textures and all (see client/KineticClient).
    public static final DeferredBlock<CasingBlock> STEEL_CASING = BLOCKS.registerBlock(
        "steel_casing",
        CasingBlock::new,
        BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).mapColor(MapColor.COLOR_GRAY));
    public static final DeferredItem<BlockItem> STEEL_CASING_ITEM = ITEMS.registerSimpleBlockItem(STEEL_CASING);

    // Steel-encased Shaft, Cogwheel and Large Cogwheel: Create's encased blocks with their own block entity types.
    // Click a Shaft or Cogwheel with a Steel Casing to encase it; a wrench takes the casing off (they drop the
    // plain Shaft or Cogwheel, as Create's do).
    private static BlockBehaviour.Properties encased() {
        return BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).mapColor(MapColor.COLOR_GRAY).noOcclusion();
    }

    public static final DeferredBlock<SteelEncasedShaftBlock> STEEL_ENCASED_SHAFT = BLOCKS.registerBlock(
        "steel_encased_shaft", SteelEncasedShaftBlock::new, encased());
    public static final DeferredItem<BlockItem> STEEL_ENCASED_SHAFT_ITEM = ITEMS.registerSimpleBlockItem(STEEL_ENCASED_SHAFT);

    public static final DeferredBlock<SteelEncasedCogwheelBlock> STEEL_ENCASED_COGWHEEL = BLOCKS.registerBlock(
        "steel_encased_cogwheel", p -> new SteelEncasedCogwheelBlock(p, false), encased());
    public static final DeferredItem<BlockItem> STEEL_ENCASED_COGWHEEL_ITEM = ITEMS.registerSimpleBlockItem(STEEL_ENCASED_COGWHEEL);

    public static final DeferredBlock<SteelEncasedCogwheelBlock> STEEL_ENCASED_LARGE_COGWHEEL = BLOCKS.registerBlock(
        "steel_encased_large_cogwheel", p -> new SteelEncasedCogwheelBlock(p, true), encased());
    public static final DeferredItem<BlockItem> STEEL_ENCASED_LARGE_COGWHEEL_ITEM =
        ITEMS.registerSimpleBlockItem(STEEL_ENCASED_LARGE_COGWHEEL);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<KineticBlockEntity>> STEEL_ENCASED_SHAFT_BE =
        BLOCK_ENTITY_TYPES.register("steel_encased_shaft",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new KineticBlockEntity(KineticTier.STEEL_ENCASED_SHAFT_BE.get(), pos, state),
                STEEL_ENCASED_SHAFT.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SimpleKineticBlockEntity>> STEEL_ENCASED_COGWHEEL_BE =
        BLOCK_ENTITY_TYPES.register("steel_encased_cogwheel",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new SimpleKineticBlockEntity(KineticTier.STEEL_ENCASED_COGWHEEL_BE.get(), pos, state),
                STEEL_ENCASED_COGWHEEL.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SimpleKineticBlockEntity>> STEEL_ENCASED_LARGE_COGWHEEL_BE =
        BLOCK_ENTITY_TYPES.register("steel_encased_large_cogwheel",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new SimpleKineticBlockEntity(KineticTier.STEEL_ENCASED_LARGE_COGWHEEL_BE.get(), pos, state),
                STEEL_ENCASED_LARGE_COGWHEEL.get()).build(null));

    private KineticTier() {}

    /** Called from the mod constructor: loading the class adds the tier's entries to our registers. */
    public static void register(IEventBus modEventBus) {}

    /**
     * Called inside commonSetup's enqueueWork. Create's encased blocks have no stress impact of their own
     * (Registrate registers 0 for them, which is also what an unregistered block reports), so the only hook is
     * the encasing variants.
     */
    public static void commonSetup() {
        EncasingRegistry.addVariant(AllBlocks.SHAFT.get(), STEEL_ENCASED_SHAFT.get());
        EncasingRegistry.addVariant(AllBlocks.COGWHEEL.get(), STEEL_ENCASED_COGWHEEL.get());
        EncasingRegistry.addVariant(AllBlocks.LARGE_COGWHEEL.get(), STEEL_ENCASED_LARGE_COGWHEEL.get());
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {}

    public static List<DeferredItem<? extends Item>> tabItems() {
        List<DeferredItem<? extends Item>> items = new ArrayList<>();
        items.add(KINETIC_MECHANISM);
        items.add(STEEL_CASING_ITEM);
        items.add(STEEL_ENCASED_SHAFT_ITEM);
        items.add(STEEL_ENCASED_COGWHEEL_ITEM);
        items.add(STEEL_ENCASED_LARGE_COGWHEEL_ITEM);
        return items;
    }
}
