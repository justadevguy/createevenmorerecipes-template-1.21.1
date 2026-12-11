package com.more_recipes.even_more_recipes.fluids2.brewing;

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
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * The Parallel and Routed Brewing Kettles (a row of three full Kettles, see {@link ParallelKettleBlockEntity}; the
 * Reactor tiers' pattern). Blocks {@code parallel_brewing_kettle}, {@code routed_brewing_kettle}, lanes
 * {@code parallel_brewing_kettle_lane}, {@code routed_brewing_kettle_lane} (no item, no loot). No Compressed Parallel tier.
 */
public final class BrewingTiers {

    /** A tier's row: master block, its item, the master's and the lane's block entity types and the lane block. */
    public record Row(DeferredBlock<ParallelKettleBlock> master, DeferredItem<BlockItem> item,
                      DeferredHolder<BlockEntityType<?>, BlockEntityType<ParallelKettleBlockEntity>> masterType,
                      DeferredBlock<KettleLaneBlock> lane,
                      DeferredHolder<BlockEntityType<?>, BlockEntityType<ParallelKettleBlockEntity>> laneType) {}

    public static final Row PARALLEL = row("parallel_brewing_kettle", ParallelTier.PARALLEL, MapColor.COLOR_RED);
    public static final Row ROUTED = row("routed_brewing_kettle", ParallelTier.ROUTED, MapColor.COLOR_MAGENTA);

    private BrewingTiers() {}

    private static BlockBehaviour.Properties properties(MapColor colour) {
        return BlockBehaviour.Properties.of().mapColor(colour).strength(3.5f, 6f).sound(SoundType.METAL)
            .noOcclusion().pushReaction(PushReaction.BLOCK);
    }

    @SuppressWarnings("unchecked")
    private static Row row(String id, ParallelTier tier, MapColor colour) {
        DeferredHolder<BlockEntityType<?>, BlockEntityType<ParallelKettleBlockEntity>>[] masterType = new DeferredHolder[1];
        DeferredHolder<BlockEntityType<?>, BlockEntityType<ParallelKettleBlockEntity>>[] laneType = new DeferredHolder[1];
        DeferredBlock<KettleLaneBlock>[] lane = new DeferredBlock[1];
        String laneId = id + "_lane";
        DeferredBlock<ParallelKettleBlock> master = CreateEvenMoreRecipes.BLOCKS.registerBlock(id,
            props -> new ParallelKettleBlock(props, tier, () -> masterType[0].get(), () -> lane[0].get()), properties(colour));
        lane[0] = CreateEvenMoreRecipes.BLOCKS.registerBlock(laneId,
            props -> new KettleLaneBlock(props, () -> laneType[0].get()), properties(colour).noLootTable());
        masterType[0] = CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register(id, () -> BlockEntityType.Builder.of(
            (pos, state) -> new ParallelKettleBlockEntity(masterType[0].get(), pos, state, tier), master.get()).build(null));
        laneType[0] = CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register(laneId, () -> BlockEntityType.Builder.of(
            (pos, state) -> new ParallelKettleBlockEntity(laneType[0].get(), pos, state, tier), lane[0].get()).build(null));
        return new Row(master, CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(master), masterType[0], lane[0], laneType[0]);
    }

    /** Loading the class registers everything above. */
    public static void init() {}

    /** In {@code commonSetup}'s {@code enqueueWork}: stress (three Kettles' worth, Routed x1.5) and the Display Source. */
    public static void commonSetup() {
        double parallel = KettleBlockEntity.STRESS_IMPACT * ParallelKettleBlock.STRESS_MULTIPLIER;
        BlockStressValues.IMPACTS.register(PARALLEL.master().get(), () -> parallel);
        double routed = parallel * ParallelTier.ROUTED.stressMultiplier;
        BlockStressValues.IMPACTS.register(ROUTED.master().get(), () -> routed);
        for (Block block : new Block[] {PARALLEL.master().get(), ROUTED.master().get(), PARALLEL.lane().get(),
            ROUTED.lane().get()})
            DisplaySource.BY_BLOCK.add(block, Brewing.DISPLAY_SOURCE.get());
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        for (BlockEntityType<ParallelKettleBlockEntity> type : types())
            Brewing.registerKettle(event, type);
    }

    /** Every block entity type of the tiers. */
    public static List<BlockEntityType<ParallelKettleBlockEntity>> types() {
        return List.of(PARALLEL.masterType().get(), PARALLEL.laneType().get(), ROUTED.masterType().get(),
            ROUTED.laneType().get());
    }

    public static List<ItemStack> tabItems() {
        return List.of(PARALLEL.item().toStack(), ROUTED.item().toStack());
    }
}
