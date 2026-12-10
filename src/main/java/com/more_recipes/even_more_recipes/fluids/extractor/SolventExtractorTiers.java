package com.more_recipes.even_more_recipes.fluids.extractor;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.parallel.ParallelTier;
import com.more_recipes.even_more_recipes.workshop.Workshop;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.api.stress.BlockStressValues;

import net.minecraft.core.Direction;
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

/** Parallel and Routed rows of the Solvent Extractor. */
public final class SolventExtractorTiers {

    public record Row(DeferredBlock<ParallelSolventExtractorBlock> master, DeferredItem<BlockItem> item,
                      DeferredHolder<BlockEntityType<?>, BlockEntityType<SolventExtractorRowBlockEntity>> masterType,
                      DeferredBlock<SolventExtractorLaneBlock> lane,
                      DeferredHolder<BlockEntityType<?>, BlockEntityType<SolventExtractorRowBlockEntity>> laneType) {}

    public static final Row PARALLEL = row("parallel_solvent_extractor", ParallelTier.PARALLEL, MapColor.COLOR_RED);
    public static final Row ROUTED = row("routed_solvent_extractor", ParallelTier.ROUTED, MapColor.COLOR_MAGENTA);

    static {
        WorkshopMachines.armPoint("parallel_solvent_extractor", PARALLEL.master());
        WorkshopMachines.armPoint("routed_solvent_extractor", ROUTED.master());
    }

    private SolventExtractorTiers() {}

    private static BlockBehaviour.Properties props(MapColor colour) {
        return BlockBehaviour.Properties.of().mapColor(colour).strength(4f, 8f).sound(SoundType.METAL)
            .noOcclusion().pushReaction(PushReaction.BLOCK);
    }

    @SuppressWarnings("unchecked")
    private static Row row(String id, ParallelTier tier, MapColor colour) {
        DeferredHolder<BlockEntityType<?>, BlockEntityType<SolventExtractorRowBlockEntity>>[] masterType = new DeferredHolder[1];
        DeferredHolder<BlockEntityType<?>, BlockEntityType<SolventExtractorRowBlockEntity>>[] laneType = new DeferredHolder[1];
        DeferredBlock<SolventExtractorLaneBlock>[] lane = new DeferredBlock[1];
        DeferredBlock<ParallelSolventExtractorBlock> master = CreateEvenMoreRecipes.BLOCKS.registerBlock(id,
            p -> new ParallelSolventExtractorBlock(p, tier, () -> masterType[0].get(), () -> lane[0].get()), props(colour));
        lane[0] = CreateEvenMoreRecipes.BLOCKS.registerBlock(id + "_lane",
            p -> new SolventExtractorLaneBlock(p, () -> laneType[0].get()), props(colour).noLootTable());
        masterType[0] = CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register(id, () -> BlockEntityType.Builder.of(
            (pos, state) -> new SolventExtractorRowBlockEntity(masterType[0].get(), pos, state, tier), master.get()).build(null));
        laneType[0] = CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register(id + "_lane", () -> BlockEntityType.Builder.of(
            (pos, state) -> new SolventExtractorRowBlockEntity(laneType[0].get(), pos, state, tier), lane[0].get()).build(null));
        return new Row(master, CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(master), masterType[0], lane[0], laneType[0]);
    }

    public static void init() {}

    public static void commonSetup() {
        double parallel = SolventExtractorBlockEntity.STRESS_IMPACT * ParallelSolventExtractorBlock.STRESS_MULTIPLIER;
        BlockStressValues.IMPACTS.register(PARALLEL.master().get(), () -> parallel);
        double routed = parallel * ParallelTier.ROUTED.stressMultiplier;
        BlockStressValues.IMPACTS.register(ROUTED.master().get(), () -> routed);
        for (Block b : new Block[] {PARALLEL.master().get(), ROUTED.master().get(), PARALLEL.lane().get(), ROUTED.lane().get()})
            DisplaySource.BY_BLOCK.add(b, Workshop.MACHINE_DISPLAY_SOURCE.get());
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        for (BlockEntityType<SolventExtractorRowBlockEntity> type : types()) {
            event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type, (be, s) -> be.itemHandler());
            event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, type, (be, s) -> s == Direction.DOWN ? null : be.fluidHandler(s));
        }
    }

    public static List<BlockEntityType<SolventExtractorRowBlockEntity>> types() {
        return List.of(PARALLEL.masterType().get(), PARALLEL.laneType().get(),
            ROUTED.masterType().get(), ROUTED.laneType().get());
    }

    public static List<ItemStack> tabItems() {
        return List.of(PARALLEL.item().toStack(), ROUTED.item().toStack());
    }
}
