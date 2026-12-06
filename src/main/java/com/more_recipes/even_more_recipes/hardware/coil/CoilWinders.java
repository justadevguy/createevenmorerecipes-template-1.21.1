package com.more_recipes.even_more_recipes.hardware.coil;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.parallel.ParallelTier;
import com.more_recipes.even_more_recipes.workshop.Workshop;
import com.more_recipes.even_more_recipes.workshop.machine.MachineLayout;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType;
import com.simibubi.create.api.behaviour.display.DisplaySource;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;

/**
 * Coil Winder machines (the Coil Winder tiers: wire and spring coiling): the Coil Winder and the Compressed Coil Winder
 * and the recipe type {@code coiling}. Layout, stress and speed constants live here so the Parallel and Routed tiers
 * can reuse {@link CoilWinderBlockEntity}. See {@code guide/systems/hardware-notes/coil_winder.md}.
 */
public final class CoilWinders {

    public static final WorkshopRecipeType COILING = WorkshopRecipeType.create("coiling", CoilingRecipe::new);

    /** Stress per RPM (Compressed x8). */
    public static final double STRESS_IMPACT = 8;
    public static final int INPUT_SLOTS = 4;
    public static final int OUTPUT_SLOTS = 6;
    public static final MachineLayout LAYOUT = MachineLayout.items(INPUT_SLOTS, OUTPUT_SLOTS);
    public static final MachineLayout COMPRESSED_LAYOUT = LAYOUT.compressed();

    public static final Machine<CoilWinderBlock, CoilWinderBlockEntity> COIL_WINDER = WorkshopMachines.register("coil_winder",
        props -> new CoilWinderBlock(props, false, () -> CoilWinders.COIL_WINDER.type().get()),
        (type, pos, state) -> new CoilWinderBlockEntity(type, pos, state, false),
        WorkshopMachines.properties(MapColor.COLOR_ORANGE));
    public static final Machine<CoilWinderBlock, CoilWinderBlockEntity> COMPRESSED_COIL_WINDER = WorkshopMachines.register(
        "compressed_coil_winder",
        props -> new CoilWinderBlock(props, true, () -> CoilWinders.COMPRESSED_COIL_WINDER.type().get()),
        (type, pos, state) -> new CoilWinderBlockEntity(type, pos, state, true),
        WorkshopMachines.properties(MapColor.COLOR_BROWN));

    /** A side lane of a Parallel / Routed Coil Winder: block (no item) and block entity type. */
    public record Lane(DeferredBlock<CoilLaneBlock> block,
                       DeferredHolder<BlockEntityType<?>, BlockEntityType<ParallelCoilWinderBlockEntity>> type) {}

    public static final Lane PARALLEL_LANE = lane("parallel_coil_winder_lane", ParallelTier.PARALLEL, MapColor.COLOR_RED);
    public static final Lane ROUTED_LANE = lane("routed_coil_winder_lane", ParallelTier.ROUTED, MapColor.COLOR_MAGENTA);

    public static final Machine<ParallelCoilWinderBlock, ParallelCoilWinderBlockEntity> PARALLEL_COIL_WINDER =
        WorkshopMachines.register("parallel_coil_winder",
            props -> new ParallelCoilWinderBlock(props, ParallelTier.PARALLEL,
                () -> CoilWinders.PARALLEL_COIL_WINDER.type().get(), () -> CoilWinders.PARALLEL_LANE.block().get()),
            (type, pos, state) -> new ParallelCoilWinderBlockEntity(type, pos, state, ParallelTier.PARALLEL),
            rowProperties(MapColor.COLOR_RED));
    public static final Machine<ParallelCoilWinderBlock, ParallelCoilWinderBlockEntity> ROUTED_COIL_WINDER =
        WorkshopMachines.register("routed_coil_winder",
            props -> new ParallelCoilWinderBlock(props, ParallelTier.ROUTED,
                () -> CoilWinders.ROUTED_COIL_WINDER.type().get(), () -> CoilWinders.ROUTED_LANE.block().get()),
            (type, pos, state) -> new ParallelCoilWinderBlockEntity(type, pos, state, ParallelTier.ROUTED),
            rowProperties(MapColor.COLOR_MAGENTA));

    static {
        WorkshopMachines.armPoint("parallel_coil_winder", PARALLEL_COIL_WINDER.block());
        WorkshopMachines.armPoint("routed_coil_winder", ROUTED_COIL_WINDER.block());
        WorkshopMachines.armPoint("parallel_coil_winder_lane", PARALLEL_LANE.block());
        WorkshopMachines.armPoint("routed_coil_winder_lane", ROUTED_LANE.block());
        WorkshopMachines.armPoint("coil_winder", COIL_WINDER.block());
        WorkshopMachines.armPoint("compressed_coil_winder", COMPRESSED_COIL_WINDER.block());
    }

    private CoilWinders() {}

    private static net.minecraft.world.level.block.state.BlockBehaviour.Properties rowProperties(MapColor colour) {
        return WorkshopMachines.properties(colour).pushReaction(PushReaction.BLOCK);
    }

    @SuppressWarnings("unchecked")
    private static Lane lane(String id, ParallelTier tier, MapColor colour) {
        DeferredHolder<BlockEntityType<?>, BlockEntityType<ParallelCoilWinderBlockEntity>>[] type = new DeferredHolder[1];
        DeferredBlock<CoilLaneBlock> block = CreateEvenMoreRecipes.BLOCKS.registerBlock(id,
            props -> new CoilLaneBlock(props, () -> type[0].get()), rowProperties(colour).noLootTable());
        type[0] = CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register(id, () -> BlockEntityType.Builder.of(
            (pos, state) -> new ParallelCoilWinderBlockEntity(type[0].get(), pos, state, tier), block.get()).build(null));
        return new Lane(block, type[0]);
    }

    /** Loading the class registers everything above. */
    public static void init() {}

    public static void register(IEventBus modEventBus) {}

    /** In {@code commonSetup}'s {@code enqueueWork}: stress and the Workshop machine Display Source. */
    public static void commonSetup() {
        WorkshopMachines.stress(COIL_WINDER.block(), STRESS_IMPACT, false);
        WorkshopMachines.stress(COMPRESSED_COIL_WINDER.block(), STRESS_IMPACT, true);
        for (ParallelTier tier : new ParallelTier[] {ParallelTier.PARALLEL, ParallelTier.ROUTED}) {
            WorkshopMachines.stress(tier == ParallelTier.PARALLEL ? PARALLEL_COIL_WINDER.block() : ROUTED_COIL_WINDER.block(),
                STRESS_IMPACT * ParallelCoilWinderBlock.STRESS_MULTIPLIER * tier.stressMultiplier, false);
        }
        for (var block : new net.minecraft.world.level.block.Block[] {PARALLEL_COIL_WINDER.block().get(),
            ROUTED_COIL_WINDER.block().get(), PARALLEL_LANE.block().get(), ROUTED_LANE.block().get()})
            DisplaySource.BY_BLOCK.add(block, Workshop.MACHINE_DISPLAY_SOURCE.get());
        DisplaySource.BY_BLOCK.add(COIL_WINDER.block().get(), Workshop.MACHINE_DISPLAY_SOURCE.get());
        DisplaySource.BY_BLOCK.add(COMPRESSED_COIL_WINDER.block().get(), Workshop.MACHINE_DISPLAY_SOURCE.get());
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        WorkshopMachineBlockEntity.registerCapabilities(event, PARALLEL_COIL_WINDER.type().get());
        WorkshopMachineBlockEntity.registerCapabilities(event, ROUTED_COIL_WINDER.type().get());
        WorkshopMachineBlockEntity.registerCapabilities(event, PARALLEL_LANE.type().get());
        WorkshopMachineBlockEntity.registerCapabilities(event, ROUTED_LANE.type().get());
        WorkshopMachineBlockEntity.registerCapabilities(event, COIL_WINDER.type().get());
        WorkshopMachineBlockEntity.registerCapabilities(event, COMPRESSED_COIL_WINDER.type().get());
    }

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        items.add(COIL_WINDER.stack());
        items.add(COMPRESSED_COIL_WINDER.stack());
        items.add(PARALLEL_COIL_WINDER.stack());
        items.add(ROUTED_COIL_WINDER.stack());
        return items;
    }
}
