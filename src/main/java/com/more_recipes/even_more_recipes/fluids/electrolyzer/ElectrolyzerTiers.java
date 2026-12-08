package com.more_recipes.even_more_recipes.fluids.electrolyzer;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.parallel.ParallelTier;
import com.more_recipes.even_more_recipes.workshop.Workshop;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;
import com.simibubi.create.api.behaviour.display.DisplaySource;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;

/**
 * F10b: the Parallel and Routed Electrolyzers (a row of three full Electrolyzers, see
 * {@link ParallelElectrolyzerBlockEntity}). Blocks {@code parallel_electrolyzer}, {@code routed_electrolyzer}, lanes
 * {@code parallel_electrolyzer_lane}, {@code routed_electrolyzer_lane} (no item, no loot). No Compressed Parallel tier.
 */
public final class ElectrolyzerTiers {

    /** A side lane of a Parallel / Routed Electrolyzer: block (no item) and block entity type. */
    public record Lane(DeferredBlock<ElectrolyzerLaneBlock> block,
                       DeferredHolder<BlockEntityType<?>, BlockEntityType<ParallelElectrolyzerBlockEntity>> type) {}

    public static final Lane PARALLEL_LANE = lane("parallel_electrolyzer_lane", ParallelTier.PARALLEL, MapColor.COLOR_RED);
    public static final Lane ROUTED_LANE = lane("routed_electrolyzer_lane", ParallelTier.ROUTED, MapColor.COLOR_MAGENTA);

    public static final Machine<ParallelElectrolyzerBlock, ParallelElectrolyzerBlockEntity> PARALLEL =
        WorkshopMachines.register("parallel_electrolyzer",
            props -> new ParallelElectrolyzerBlock(props, ParallelTier.PARALLEL,
                () -> ElectrolyzerTiers.PARALLEL.type().get(), () -> ElectrolyzerTiers.PARALLEL_LANE.block().get()),
            (type, pos, state) -> new ParallelElectrolyzerBlockEntity(type, pos, state, ParallelTier.PARALLEL),
            rowProperties(MapColor.COLOR_RED));
    public static final Machine<ParallelElectrolyzerBlock, ParallelElectrolyzerBlockEntity> ROUTED =
        WorkshopMachines.register("routed_electrolyzer",
            props -> new ParallelElectrolyzerBlock(props, ParallelTier.ROUTED,
                () -> ElectrolyzerTiers.ROUTED.type().get(), () -> ElectrolyzerTiers.ROUTED_LANE.block().get()),
            (type, pos, state) -> new ParallelElectrolyzerBlockEntity(type, pos, state, ParallelTier.ROUTED),
            rowProperties(MapColor.COLOR_MAGENTA));

    static {
        WorkshopMachines.armPoint("parallel_electrolyzer", PARALLEL.block());
        WorkshopMachines.armPoint("routed_electrolyzer", ROUTED.block());
        WorkshopMachines.armPoint("parallel_electrolyzer_lane", PARALLEL_LANE.block());
        WorkshopMachines.armPoint("routed_electrolyzer_lane", ROUTED_LANE.block());
    }

    private ElectrolyzerTiers() {}

    private static net.minecraft.world.level.block.state.BlockBehaviour.Properties rowProperties(MapColor colour) {
        return WorkshopMachines.properties(colour).pushReaction(PushReaction.BLOCK);
    }

    @SuppressWarnings("unchecked")
    private static Lane lane(String id, ParallelTier tier, MapColor colour) {
        DeferredHolder<BlockEntityType<?>, BlockEntityType<ParallelElectrolyzerBlockEntity>>[] type = new DeferredHolder[1];
        DeferredBlock<ElectrolyzerLaneBlock> block = CreateEvenMoreRecipes.BLOCKS.registerBlock(id,
            props -> new ElectrolyzerLaneBlock(props, () -> type[0].get()), rowProperties(colour).noLootTable());
        type[0] = CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register(id, () -> BlockEntityType.Builder.of(
            (pos, state) -> new ParallelElectrolyzerBlockEntity(type[0].get(), pos, state, tier), block.get()).build(null));
        return new Lane(block, type[0]);
    }

    /** Loading the class registers everything above. */
    public static void init() {}

    /** In {@code commonSetup}'s {@code enqueueWork}: stress (three Electrolyzers' worth, Routed x1.5) and the Display Source. */
    public static void commonSetup() {
        WorkshopMachines.stress(PARALLEL.block(),
            ElectrolyzerBlockEntity.STRESS_IMPACT * ParallelElectrolyzerBlock.STRESS_MULTIPLIER, false);
        WorkshopMachines.stress(ROUTED.block(), ElectrolyzerBlockEntity.STRESS_IMPACT
            * ParallelElectrolyzerBlock.STRESS_MULTIPLIER * ParallelTier.ROUTED.stressMultiplier, false);
        for (Block block : new Block[] {PARALLEL.block().get(), ROUTED.block().get(), PARALLEL_LANE.block().get(),
            ROUTED_LANE.block().get()})
            DisplaySource.BY_BLOCK.add(block, Workshop.MACHINE_DISPLAY_SOURCE.get());
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        WorkshopMachineBlockEntity.registerCapabilities(event, PARALLEL.type().get());
        WorkshopMachineBlockEntity.registerCapabilities(event, ROUTED.type().get());
        WorkshopMachineBlockEntity.registerCapabilities(event, PARALLEL_LANE.type().get());
        WorkshopMachineBlockEntity.registerCapabilities(event, ROUTED_LANE.type().get());
    }

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        items.add(PARALLEL.stack());
        items.add(ROUTED.stack());
        return items;
    }
}
