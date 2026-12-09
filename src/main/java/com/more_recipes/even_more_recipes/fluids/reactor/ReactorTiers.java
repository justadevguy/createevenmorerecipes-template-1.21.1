package com.more_recipes.even_more_recipes.fluids.reactor;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.parallel.ParallelTier;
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
 * F10b: the Parallel and Routed Chemical Reactors (a row of three full Reactors, see {@link ParallelReactorBlockEntity}).
 * Blocks {@code parallel_chemical_reactor}, {@code routed_chemical_reactor}, lanes {@code parallel_chemical_reactor_lane},
 * {@code routed_chemical_reactor_lane} (no item, no loot). No Compressed Parallel tier.
 */
public final class ReactorTiers {

    /** A tier's row: master block, its item, the master's and the lane's block entity types and the lane block. */
    public record Row(DeferredBlock<ParallelReactorBlock> master, DeferredItem<BlockItem> item,
                      DeferredHolder<BlockEntityType<?>, BlockEntityType<ParallelReactorBlockEntity>> masterType,
                      DeferredBlock<ReactorLaneBlock> lane,
                      DeferredHolder<BlockEntityType<?>, BlockEntityType<ParallelReactorBlockEntity>> laneType) {}

    public static final Row PARALLEL = row("parallel_chemical_reactor", ParallelTier.PARALLEL, MapColor.COLOR_RED);
    public static final Row ROUTED = row("routed_chemical_reactor", ParallelTier.ROUTED, MapColor.COLOR_MAGENTA);

    private ReactorTiers() {}

    private static BlockBehaviour.Properties properties(MapColor colour) {
        return BlockBehaviour.Properties.of().mapColor(colour).strength(4f, 8f).sound(SoundType.NETHERITE_BLOCK)
            .noOcclusion().pushReaction(PushReaction.BLOCK);
    }

    @SuppressWarnings("unchecked")
    private static Row row(String id, ParallelTier tier, MapColor colour) {
        DeferredHolder<BlockEntityType<?>, BlockEntityType<ParallelReactorBlockEntity>>[] masterType = new DeferredHolder[1];
        DeferredHolder<BlockEntityType<?>, BlockEntityType<ParallelReactorBlockEntity>>[] laneType = new DeferredHolder[1];
        DeferredBlock<ReactorLaneBlock>[] lane = new DeferredBlock[1];
        String laneId = id + "_lane";
        DeferredBlock<ParallelReactorBlock> master = CreateEvenMoreRecipes.BLOCKS.registerBlock(id,
            props -> new ParallelReactorBlock(props, tier, () -> masterType[0].get(), () -> lane[0].get()), properties(colour));
        lane[0] = CreateEvenMoreRecipes.BLOCKS.registerBlock(laneId,
            props -> new ReactorLaneBlock(props, () -> laneType[0].get()), properties(colour).noLootTable());
        masterType[0] = CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register(id, () -> BlockEntityType.Builder.of(
            (pos, state) -> new ParallelReactorBlockEntity(masterType[0].get(), pos, state, tier), master.get()).build(null));
        laneType[0] = CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register(laneId, () -> BlockEntityType.Builder.of(
            (pos, state) -> new ParallelReactorBlockEntity(laneType[0].get(), pos, state, tier), lane[0].get()).build(null));
        return new Row(master, CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(master), masterType[0], lane[0], laneType[0]);
    }

    /** Loading the class registers everything above. */
    public static void init() {}

    /** In {@code commonSetup}'s {@code enqueueWork}: stress (three Reactors' worth, Routed x1.5) and the Display Source. */
    public static void commonSetup() {
        double parallel = ReactorBlockEntity.STRESS_IMPACT * ParallelReactorBlock.STRESS_MULTIPLIER;
        BlockStressValues.IMPACTS.register(PARALLEL.master().get(), () -> parallel);
        double routed = parallel * ParallelTier.ROUTED.stressMultiplier;
        BlockStressValues.IMPACTS.register(ROUTED.master().get(), () -> routed);
        for (Block block : new Block[] {PARALLEL.master().get(), ROUTED.master().get(), PARALLEL.lane().get(),
            ROUTED.lane().get()})
            DisplaySource.BY_BLOCK.add(block, Reactors.DISPLAY_SOURCE.get());
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        for (BlockEntityType<ParallelReactorBlockEntity> type : types()) {
            event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, type, (be, side) -> be.fluidHandler());
            event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type, (be, side) -> be.itemHandler());
        }
    }

    /** Every block entity type of the tiers. */
    public static List<BlockEntityType<ParallelReactorBlockEntity>> types() {
        return List.of(PARALLEL.masterType().get(), PARALLEL.laneType().get(), ROUTED.masterType().get(),
            ROUTED.laneType().get());
    }

    public static List<ItemStack> tabItems() {
        return List.of(PARALLEL.item().toStack(), ROUTED.item().toStack());
    }
}
