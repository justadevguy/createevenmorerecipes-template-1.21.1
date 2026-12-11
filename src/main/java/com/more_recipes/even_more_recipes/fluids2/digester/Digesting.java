package com.more_recipes.even_more_recipes.fluids2.digester;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.compressed_kinetics.CompressedMachine;
import com.more_recipes.even_more_recipes.fluids2.brewing.Brewing;
import com.more_recipes.even_more_recipes.fluids2.agro.AgroRecipe;
import com.more_recipes.even_more_recipes.fluids2.brewing.KettleBlock;
import com.more_recipes.even_more_recipes.fluids2.brewing.KettleBlockEntity;
import com.more_recipes.even_more_recipes.fluids2.brewing.KettleLaneBlock;
import com.more_recipes.even_more_recipes.fluids2.brewing.ParallelKettleBlock;
import com.more_recipes.even_more_recipes.parallel.ParallelTier;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.api.stress.BlockStressValues;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Holder of the Sewage Digester line (Fluid Expansion II X4, Line 5): the Digester (a heated Cast Iron Kettle with two
 * output tanks: Biogas and Digestate), its Compressed tier, the Parallel and Routed rows and the {@code digesting} recipe type.
 */
public final class Digesting {

    public static final WorkshopRecipeType DIGESTING =
        WorkshopRecipeType.create("digesting", params -> new AgroRecipe(Digesting.DIGESTING, params, true, true));

    private static BlockBehaviour.Properties properties(MapColor colour) {
        return BlockBehaviour.Properties.of().mapColor(colour).strength(3.5f, 6f).sound(SoundType.METAL).noOcclusion();
    }

    public static final DeferredBlock<KettleBlock> DIGESTER = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "sewage_digester", props -> new KettleBlock(props, false, () -> Digesting.DIGESTER_BE.get()), properties(MapColor.COLOR_GRAY));
    public static final DeferredItem<BlockItem> DIGESTER_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(DIGESTER);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DigesterBlockEntity>> DIGESTER_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("sewage_digester", () -> BlockEntityType.Builder.of(
            (pos, state) -> new DigesterBlockEntity(Digesting.DIGESTER_BE.get(), pos, state, false), DIGESTER.get()).build(null));

    public static final DeferredBlock<KettleBlock> COMPRESSED_DIGESTER = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "compressed_sewage_digester", props -> new KettleBlock(props, true, () -> Digesting.COMPRESSED_DIGESTER_BE.get()),
        properties(MapColor.COLOR_BROWN));
    public static final DeferredItem<BlockItem> COMPRESSED_DIGESTER_ITEM =
        CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(COMPRESSED_DIGESTER);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DigesterBlockEntity>> COMPRESSED_DIGESTER_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("compressed_sewage_digester", () -> BlockEntityType.Builder.of(
            (pos, state) -> new DigesterBlockEntity(Digesting.COMPRESSED_DIGESTER_BE.get(), pos, state, true),
            COMPRESSED_DIGESTER.get()).build(null));

    /** A tier's row: master block, its item, the master's and the lane's block entity types and the lane block. */
    public record Row(DeferredBlock<ParallelKettleBlock> master, DeferredItem<BlockItem> item,
                      DeferredHolder<BlockEntityType<?>, BlockEntityType<DigesterRowBlockEntity>> masterType,
                      DeferredBlock<KettleLaneBlock> lane,
                      DeferredHolder<BlockEntityType<?>, BlockEntityType<DigesterRowBlockEntity>> laneType) {}

    public static final Row PARALLEL = row("parallel_sewage_digester", ParallelTier.PARALLEL, MapColor.COLOR_GREEN);
    public static final Row ROUTED = row("routed_sewage_digester", ParallelTier.ROUTED, MapColor.COLOR_PURPLE);

    private Digesting() {}

    @SuppressWarnings("unchecked")
    private static Row row(String id, ParallelTier tier, MapColor colour) {
        DeferredHolder<BlockEntityType<?>, BlockEntityType<DigesterRowBlockEntity>>[] masterType = new DeferredHolder[1];
        DeferredHolder<BlockEntityType<?>, BlockEntityType<DigesterRowBlockEntity>>[] laneType = new DeferredHolder[1];
        DeferredBlock<KettleLaneBlock>[] lane = new DeferredBlock[1];
        String laneId = id + "_lane";
        DeferredBlock<ParallelKettleBlock> master = CreateEvenMoreRecipes.BLOCKS.registerBlock(id,
            props -> new ParallelKettleBlock(props, tier, () -> masterType[0].get(), () -> lane[0].get()),
            properties(colour).pushReaction(PushReaction.BLOCK));
        lane[0] = CreateEvenMoreRecipes.BLOCKS.registerBlock(laneId,
            props -> new KettleLaneBlock(props, () -> laneType[0].get()),
            properties(colour).pushReaction(PushReaction.BLOCK).noLootTable());
        masterType[0] = CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register(id, () -> BlockEntityType.Builder.of(
            (pos, state) -> new DigesterRowBlockEntity(masterType[0].get(), pos, state, tier), master.get()).build(null));
        laneType[0] = CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register(laneId, () -> BlockEntityType.Builder.of(
            (pos, state) -> new DigesterRowBlockEntity(laneType[0].get(), pos, state, tier), lane[0].get()).build(null));
        return new Row(master, CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(master), masterType[0], lane[0], laneType[0]);
    }

    /** Loading the class registers everything above. */
    public static void init() {}

    /** In {@code commonSetup}'s {@code enqueueWork}: stress (8 SU per RPM, x8 compressed, x3 parallel, x1.5 more routed) and the Display Source. */
    public static void commonSetup() {
        BlockStressValues.IMPACTS.register(DIGESTER.get(), () -> KettleBlockEntity.STRESS_IMPACT);
        double compressed = KettleBlockEntity.STRESS_IMPACT * CompressedMachine.STRESS_MULTIPLIER;
        BlockStressValues.IMPACTS.register(COMPRESSED_DIGESTER.get(), () -> compressed);
        double parallel = KettleBlockEntity.STRESS_IMPACT * ParallelKettleBlock.STRESS_MULTIPLIER;
        BlockStressValues.IMPACTS.register(PARALLEL.master().get(), () -> parallel);
        double routed = parallel * ParallelTier.ROUTED.stressMultiplier;
        BlockStressValues.IMPACTS.register(ROUTED.master().get(), () -> routed);
        for (Block block : new Block[] {DIGESTER.get(), COMPRESSED_DIGESTER.get(), PARALLEL.master().get(),
            ROUTED.master().get(), PARALLEL.lane().get(), ROUTED.lane().get()})
            DisplaySource.BY_BLOCK.add(block, Brewing.DISPLAY_SOURCE.get());
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        List<BlockEntityType<? extends KettleBlockEntity>> types = new ArrayList<>(List.of(DIGESTER_BE.get(),
            COMPRESSED_DIGESTER_BE.get(), PARALLEL.masterType().get(), PARALLEL.laneType().get(), ROUTED.masterType().get(),
            ROUTED.laneType().get()));
        for (BlockEntityType<? extends KettleBlockEntity> type : types) {
            event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, type, (be, side) -> be.fluidHandler());
            event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type, (be, side) -> be.itemHandler());
        }
    }

    /** Every block entity type with a shaft on top (for the renderers and visuals). */
    public static List<BlockEntityType<? extends KettleBlockEntity>> shaftTypes() {
        return List.of(DIGESTER_BE.get(), COMPRESSED_DIGESTER_BE.get(), PARALLEL.masterType().get(), ROUTED.masterType().get());
    }

    public static List<ItemStack> tabItems() {
        return List.of(DIGESTER_ITEM.toStack(), COMPRESSED_DIGESTER_ITEM.toStack(), PARALLEL.item().toStack(),
            ROUTED.item().toStack());
    }
}
