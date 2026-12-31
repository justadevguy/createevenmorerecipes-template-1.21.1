package com.more_recipes.even_more_recipes.fluids2.molder;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.compressed_kinetics.CompressedMachine;
import com.more_recipes.even_more_recipes.fluids2.brewing.Brewing;
import com.more_recipes.even_more_recipes.fluids2.brewing.KettleBlock;
import com.more_recipes.even_more_recipes.fluids2.brewing.KettleBlockEntity;
import com.more_recipes.even_more_recipes.fluids2.brewing.KettleLaneBlock;
import com.more_recipes.even_more_recipes.fluids2.brewing.ParallelKettleBlock;
import com.more_recipes.even_more_recipes.parallel.ParallelTier;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.api.stress.BlockStressValues;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Holder of the Injection Molder (Fluid Expansion II X2): the {@code injection_molding} recipe type, the Molder, the
 * Compressed Molder and the Parallel / Routed rows (blocks, items, block entity types, lanes), the four moulds and the
 * molded parts. Stress: 16 SU per RPM (Compressed 8x, Parallel 3x, Routed 3x1.5x). See
 * {@code guide/systems/fluid-expansion-2.md} "X2 as built".
 */
public final class Molding {

    public static final WorkshopRecipeType MOLDING =
        WorkshopRecipeType.create("injection_molding", params -> new MoldingRecipe(Molding.MOLDING, params));

    /** Stress per RPM of the Molder. */
    public static final double STRESS_IMPACT = 16;

    public static final TagKey<Item> MOULDS = TagKey.create(Registries.ITEM,
        ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "moulds"));

    // Items.
    public static final DeferredItem<Item> MOULD_GEAR = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("mould_gear");
    public static final DeferredItem<Item> MOULD_CASING = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("mould_casing");
    public static final DeferredItem<Item> MOULD_BUSHING = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("mould_bushing");
    public static final DeferredItem<Item> MOULD_HOUSING = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("mould_housing");
    public static final DeferredItem<Item> NYLON_GEAR = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("nylon_gear");
    public static final DeferredItem<Item> NYLON_BUSHING = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("nylon_bushing");
    public static final DeferredItem<Item> PLASTIC_HOUSING = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("plastic_housing");
    public static final DeferredItem<Item> ACRYLIC_SHEET = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("acrylic_sheet");
    public static final DeferredItem<Item> POLYSTYRENE_PELLETS =
        CreateEvenMoreRecipes.ITEMS.registerSimpleItem("polystyrene_pellets");
    public static final DeferredItem<Item> POLYESTER_CLOTH = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("polyester_cloth");

    // Molder and Compressed Molder.
    public static final DeferredBlock<KettleBlock> MOLDER = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "injection_molder", props -> new KettleBlock(props, false, () -> Molding.MOLDER_BE.get()), properties(MapColor.COLOR_GRAY));
    public static final DeferredItem<BlockItem> MOLDER_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(MOLDER);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MolderBlockEntity>> MOLDER_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("injection_molder", () -> BlockEntityType.Builder.of(
            (pos, state) -> new MolderBlockEntity(Molding.MOLDER_BE.get(), pos, state, false), MOLDER.get()).build(null));

    public static final DeferredBlock<KettleBlock> COMPRESSED_MOLDER = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "compressed_injection_molder", props -> new KettleBlock(props, true, () -> Molding.COMPRESSED_MOLDER_BE.get()),
        properties(MapColor.COLOR_BLUE));
    public static final DeferredItem<BlockItem> COMPRESSED_MOLDER_ITEM =
        CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(COMPRESSED_MOLDER);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MolderBlockEntity>> COMPRESSED_MOLDER_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("compressed_injection_molder", () -> BlockEntityType.Builder.of(
            (pos, state) -> new MolderBlockEntity(Molding.COMPRESSED_MOLDER_BE.get(), pos, state, true),
            COMPRESSED_MOLDER.get()).build(null));

    /** A tier's row: master block, its item, the master's and the lane's block entity types and the lane block. */
    public record Row(DeferredBlock<ParallelKettleBlock> master, DeferredItem<BlockItem> item,
                      DeferredHolder<BlockEntityType<?>, BlockEntityType<ParallelMolderBlockEntity>> masterType,
                      DeferredBlock<KettleLaneBlock> lane,
                      DeferredHolder<BlockEntityType<?>, BlockEntityType<ParallelMolderBlockEntity>> laneType) {}

    public static final Row PARALLEL = row("parallel_injection_molder", ParallelTier.PARALLEL, MapColor.COLOR_RED);
    public static final Row ROUTED = row("routed_injection_molder", ParallelTier.ROUTED, MapColor.COLOR_MAGENTA);

    private Molding() {}

    private static BlockBehaviour.Properties properties(MapColor colour) {
        return BlockBehaviour.Properties.of().mapColor(colour).strength(3.5f, 6f).sound(SoundType.METAL).noOcclusion();
    }

    /** True for a mould item (the {@code createevenmorerecipes:moulds} tag). */
    public static boolean isMould(ItemStack stack) {
        return stack.is(MOULDS);
    }

    @SuppressWarnings("unchecked")
    private static Row row(String id, ParallelTier tier, MapColor colour) {
        DeferredHolder<BlockEntityType<?>, BlockEntityType<ParallelMolderBlockEntity>>[] masterType = new DeferredHolder[1];
        DeferredHolder<BlockEntityType<?>, BlockEntityType<ParallelMolderBlockEntity>>[] laneType = new DeferredHolder[1];
        DeferredBlock<KettleLaneBlock>[] lane = new DeferredBlock[1];
        String laneId = id + "_lane";
        DeferredBlock<ParallelKettleBlock> master = CreateEvenMoreRecipes.BLOCKS.registerBlock(id,
            props -> new ParallelKettleBlock(props, tier, () -> masterType[0].get(), () -> lane[0].get()),
            properties(colour).pushReaction(PushReaction.BLOCK));
        lane[0] = CreateEvenMoreRecipes.BLOCKS.registerBlock(laneId,
            props -> new KettleLaneBlock(props, () -> laneType[0].get()),
            properties(colour).pushReaction(PushReaction.BLOCK).noLootTable());
        masterType[0] = CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register(id, () -> BlockEntityType.Builder.of(
            (pos, state) -> new ParallelMolderBlockEntity(masterType[0].get(), pos, state, tier), master.get()).build(null));
        laneType[0] = CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register(laneId, () -> BlockEntityType.Builder.of(
            (pos, state) -> new ParallelMolderBlockEntity(laneType[0].get(), pos, state, tier), lane[0].get()).build(null));
        return new Row(master, CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(master), masterType[0], lane[0], laneType[0]);
    }

    /** Loading the class registers everything above. */
    public static void init() {}

    /** In {@code commonSetup}'s {@code enqueueWork}: stress and the Kettle's Display Source. */
    public static void commonSetup() {
        BlockStressValues.IMPACTS.register(MOLDER.get(), () -> STRESS_IMPACT);
        double compressed = STRESS_IMPACT * CompressedMachine.STRESS_MULTIPLIER;
        BlockStressValues.IMPACTS.register(COMPRESSED_MOLDER.get(), () -> compressed);
        double parallel = STRESS_IMPACT * ParallelKettleBlock.STRESS_MULTIPLIER;
        BlockStressValues.IMPACTS.register(PARALLEL.master().get(), () -> parallel);
        double routed = parallel * ParallelTier.ROUTED.stressMultiplier;
        BlockStressValues.IMPACTS.register(ROUTED.master().get(), () -> routed);
        for (Block block : new Block[] {MOLDER.get(), COMPRESSED_MOLDER.get(), PARALLEL.master().get(),
            ROUTED.master().get(), PARALLEL.lane().get(), ROUTED.lane().get()})
            DisplaySource.BY_BLOCK.add(block, Brewing.DISPLAY_SOURCE.get());
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        for (BlockEntityType<? extends KettleBlockEntity> type : types())
            Brewing.registerKettle(event, type);
    }

    /** Every block entity type of the Molder family. */
    public static List<BlockEntityType<? extends KettleBlockEntity>> types() {
        return List.of(MOLDER_BE.get(), COMPRESSED_MOLDER_BE.get(), PARALLEL.masterType().get(), PARALLEL.laneType().get(),
            ROUTED.masterType().get(), ROUTED.laneType().get());
    }

    /** The types whose block has a shaft on top (not the lanes). */
    public static List<BlockEntityType<? extends KettleBlockEntity>> shaftTypes() {
        return List.of(MOLDER_BE.get(), COMPRESSED_MOLDER_BE.get(), com.more_recipes.even_more_recipes.supercompressed.SupercompressedMachines3.INJECTION_MOLDER.type().get(),
            PARALLEL.masterType().get(), ROUTED.masterType().get());
    }

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>(List.of(MOLDER_ITEM.toStack(), COMPRESSED_MOLDER_ITEM.toStack(),
            PARALLEL.item().toStack(), ROUTED.item().toStack()));
        for (DeferredItem<Item> item : List.of(MOULD_GEAR, MOULD_CASING, MOULD_BUSHING, MOULD_HOUSING, NYLON_GEAR,
            NYLON_BUSHING, PLASTIC_HOUSING, ACRYLIC_SHEET, POLYSTYRENE_PELLETS, POLYESTER_CLOTH))
            items.add(item.toStack());
        return items;
    }
}
