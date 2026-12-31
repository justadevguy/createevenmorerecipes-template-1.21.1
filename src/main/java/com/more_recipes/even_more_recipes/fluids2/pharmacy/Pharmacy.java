package com.more_recipes.even_more_recipes.fluids2.pharmacy;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.compressed_kinetics.CompressedMachine;
import com.more_recipes.even_more_recipes.fluids2.brewing.Brewing;
import com.more_recipes.even_more_recipes.fluids2.brewing.ChemRecipe;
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
 * Holder of the Pharmacy Reactor line (Fluid Expansion II X5, Line 11): the Reactor, its Compressed tier, the Parallel and
 * Routed rows (a master and two lanes, the Brewing Kettle's pattern) and the {@code compounding} recipe type.
 */
public final class Pharmacy {

    public static final WorkshopRecipeType COMPOUNDING =
        WorkshopRecipeType.create("compounding", params -> new ChemRecipe(Pharmacy.COMPOUNDING, params, false));

    private static BlockBehaviour.Properties properties(MapColor colour) {
        return BlockBehaviour.Properties.of().mapColor(colour).strength(3.5f, 6f).sound(SoundType.METAL).noOcclusion();
    }

    public static final DeferredBlock<KettleBlock> REACTOR = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "pharmacy_reactor", props -> new KettleBlock(props, false, () -> Pharmacy.REACTOR_BE.get()), properties(MapColor.SNOW));
    public static final DeferredItem<BlockItem> REACTOR_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(REACTOR);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PharmacyReactorBlockEntity>> REACTOR_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("pharmacy_reactor", () -> BlockEntityType.Builder.of(
            (pos, state) -> new PharmacyReactorBlockEntity(Pharmacy.REACTOR_BE.get(), pos, state, false), REACTOR.get()).build(null));

    public static final DeferredBlock<KettleBlock> COMPRESSED_REACTOR = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "compressed_pharmacy_reactor", props -> new KettleBlock(props, true, () -> Pharmacy.COMPRESSED_REACTOR_BE.get()),
        properties(MapColor.COLOR_LIGHT_GREEN));
    public static final DeferredItem<BlockItem> COMPRESSED_REACTOR_ITEM =
        CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(COMPRESSED_REACTOR);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PharmacyReactorBlockEntity>> COMPRESSED_REACTOR_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("compressed_pharmacy_reactor", () -> BlockEntityType.Builder.of(
            (pos, state) -> new PharmacyReactorBlockEntity(Pharmacy.COMPRESSED_REACTOR_BE.get(), pos, state, true),
            COMPRESSED_REACTOR.get()).build(null));

    /** A tier's row: master block, its item, the master's and the lane's block entity types and the lane block. */
    public record Row(DeferredBlock<ParallelKettleBlock> master, DeferredItem<BlockItem> item,
                      DeferredHolder<BlockEntityType<?>, BlockEntityType<PharmacyRowBlockEntity>> masterType,
                      DeferredBlock<KettleLaneBlock> lane,
                      DeferredHolder<BlockEntityType<?>, BlockEntityType<PharmacyRowBlockEntity>> laneType) {}

    public static final Row PARALLEL = row("parallel_pharmacy_reactor", ParallelTier.PARALLEL, MapColor.COLOR_LIGHT_BLUE);
    public static final Row ROUTED = row("routed_pharmacy_reactor", ParallelTier.ROUTED, MapColor.COLOR_PURPLE);

    private Pharmacy() {}

    @SuppressWarnings("unchecked")
    private static Row row(String id, ParallelTier tier, MapColor colour) {
        DeferredHolder<BlockEntityType<?>, BlockEntityType<PharmacyRowBlockEntity>>[] masterType = new DeferredHolder[1];
        DeferredHolder<BlockEntityType<?>, BlockEntityType<PharmacyRowBlockEntity>>[] laneType = new DeferredHolder[1];
        DeferredBlock<KettleLaneBlock>[] lane = new DeferredBlock[1];
        String laneId = id + "_lane";
        DeferredBlock<ParallelKettleBlock> master = CreateEvenMoreRecipes.BLOCKS.registerBlock(id,
            props -> new ParallelKettleBlock(props, tier, () -> masterType[0].get(), () -> lane[0].get()),
            properties(colour).pushReaction(PushReaction.BLOCK));
        lane[0] = CreateEvenMoreRecipes.BLOCKS.registerBlock(laneId,
            props -> new KettleLaneBlock(props, () -> laneType[0].get()),
            properties(colour).pushReaction(PushReaction.BLOCK).noLootTable());
        masterType[0] = CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register(id, () -> BlockEntityType.Builder.of(
            (pos, state) -> new PharmacyRowBlockEntity(masterType[0].get(), pos, state, tier), master.get()).build(null));
        laneType[0] = CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register(laneId, () -> BlockEntityType.Builder.of(
            (pos, state) -> new PharmacyRowBlockEntity(laneType[0].get(), pos, state, tier), lane[0].get()).build(null));
        return new Row(master, CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(master), masterType[0], lane[0], laneType[0]);
    }

    /** Loading the class registers everything above. */
    public static void init() {}

    /** In {@code commonSetup}'s {@code enqueueWork}: stress (8 SU per RPM, x8 compressed, x3 parallel, x1.5 more routed) and the Display Source. */
    public static void commonSetup() {
        BlockStressValues.IMPACTS.register(REACTOR.get(), () -> KettleBlockEntity.STRESS_IMPACT);
        double compressed = KettleBlockEntity.STRESS_IMPACT * CompressedMachine.STRESS_MULTIPLIER;
        BlockStressValues.IMPACTS.register(COMPRESSED_REACTOR.get(), () -> compressed);
        double parallel = KettleBlockEntity.STRESS_IMPACT * ParallelKettleBlock.STRESS_MULTIPLIER;
        BlockStressValues.IMPACTS.register(PARALLEL.master().get(), () -> parallel);
        double routed = parallel * ParallelTier.ROUTED.stressMultiplier;
        BlockStressValues.IMPACTS.register(ROUTED.master().get(), () -> routed);
        for (Block block : new Block[] {REACTOR.get(), COMPRESSED_REACTOR.get(), PARALLEL.master().get(),
            ROUTED.master().get(), PARALLEL.lane().get(), ROUTED.lane().get()})
            DisplaySource.BY_BLOCK.add(block, Brewing.DISPLAY_SOURCE.get());
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        List<BlockEntityType<? extends KettleBlockEntity>> types = new ArrayList<>(List.of(REACTOR_BE.get(),
            COMPRESSED_REACTOR_BE.get(), PARALLEL.masterType().get(), PARALLEL.laneType().get(), ROUTED.masterType().get(),
            ROUTED.laneType().get()));
        for (BlockEntityType<? extends KettleBlockEntity> type : types) {
            event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, type, (be, side) -> be.fluidHandler());
            event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type, (be, side) -> be.itemHandler());
        }
    }

    /** Every block entity type with a shaft on top (for the renderers and visuals). */
    public static List<BlockEntityType<? extends KettleBlockEntity>> shaftTypes() {
        return List.of(REACTOR_BE.get(), COMPRESSED_REACTOR_BE.get(), com.more_recipes.even_more_recipes.supercompressed.SupercompressedMachines3.PHARMACY_REACTOR.type().get(),
            PARALLEL.masterType().get(), ROUTED.masterType().get());
    }

    public static List<ItemStack> tabItems() {
        return List.of(REACTOR_ITEM.toStack(), COMPRESSED_REACTOR_ITEM.toStack(), PARALLEL.item().toStack(),
            ROUTED.item().toStack());
    }
}
