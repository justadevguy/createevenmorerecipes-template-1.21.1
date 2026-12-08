package com.more_recipes.even_more_recipes.redstone.amalgamator;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.compressed_kinetics.CompressedMachine;
import com.more_recipes.even_more_recipes.parallel.ParallelTier;
import com.more_recipes.even_more_recipes.workshop.Workshop;
import com.more_recipes.even_more_recipes.workshop.machine.MachineLayout;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;
import com.simibubi.create.api.behaviour.display.DisplaySource;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;

/**
 * R11c: the Compressed, Parallel and Routed Amalgamators (no Compressed Parallel tier), built the way the Coil Winder
 * tiers are. Compressed: {@link #COMPRESSED_LAYOUT} (8 output slots, an 8000 mB tank, 16 runs per cycle), x2 speed, x8
 * stress. Parallel / Routed: a row of three whole Amalgamators ({@link ParallelAmalgamatorBlock} master + two
 * {@link AmalgamatorLaneBlock}s), 24 / 36 SU per RPM. See {@code guide/systems/redstone.md}.
 */
public final class AmalgamatorTiers {

    /** Compressed layout: the Amalgamator's 4 inputs, 8 outputs, 8000 mB tank (4x), 16 runs per cycle. */
    public static final MachineLayout COMPRESSED_LAYOUT = AmalgamatorBlockEntity.LAYOUT.compressed()
        .withInputTank(8000);
    /** Compressed progress factor: the Amalgamator's own over the Compressed machines' x2. */
    public static final float COMPRESSED_SPEED_FACTOR = AmalgamatorBlockEntity.SPEED_FACTOR * CompressedMachine.SPEED_MULTIPLIER;

    public static final Machine<AmalgamatorBlock, AmalgamatorBlockEntity> COMPRESSED_AMALGAMATOR = WorkshopMachines.register(
        "compressed_amalgamator",
        props -> new AmalgamatorBlock(props, true, () -> AmalgamatorTiers.COMPRESSED_AMALGAMATOR.type().get()),
        (type, pos, state) -> new AmalgamatorBlockEntity(type, pos, state, COMPRESSED_LAYOUT, COMPRESSED_SPEED_FACTOR, true),
        WorkshopMachines.properties(MapColor.COLOR_GRAY));

    /** A side lane of a Parallel / Routed Amalgamator: block (no item) and block entity type. */
    public record Lane(DeferredBlock<AmalgamatorLaneBlock> block,
                       DeferredHolder<BlockEntityType<?>, BlockEntityType<ParallelAmalgamatorBlockEntity>> type) {}

    public static final Lane PARALLEL_LANE = lane("parallel_amalgamator_lane", ParallelTier.PARALLEL, MapColor.COLOR_RED);
    public static final Lane ROUTED_LANE = lane("routed_amalgamator_lane", ParallelTier.ROUTED, MapColor.COLOR_MAGENTA);

    public static final Machine<ParallelAmalgamatorBlock, ParallelAmalgamatorBlockEntity> PARALLEL_AMALGAMATOR =
        WorkshopMachines.register("parallel_amalgamator",
            props -> new ParallelAmalgamatorBlock(props, ParallelTier.PARALLEL,
                () -> AmalgamatorTiers.PARALLEL_AMALGAMATOR.type().get(), () -> AmalgamatorTiers.PARALLEL_LANE.block().get()),
            (type, pos, state) -> new ParallelAmalgamatorBlockEntity(type, pos, state, ParallelTier.PARALLEL),
            rowProperties(MapColor.COLOR_RED));
    public static final Machine<ParallelAmalgamatorBlock, ParallelAmalgamatorBlockEntity> ROUTED_AMALGAMATOR =
        WorkshopMachines.register("routed_amalgamator",
            props -> new ParallelAmalgamatorBlock(props, ParallelTier.ROUTED,
                () -> AmalgamatorTiers.ROUTED_AMALGAMATOR.type().get(), () -> AmalgamatorTiers.ROUTED_LANE.block().get()),
            (type, pos, state) -> new ParallelAmalgamatorBlockEntity(type, pos, state, ParallelTier.ROUTED),
            rowProperties(MapColor.COLOR_MAGENTA));

    static {
        WorkshopMachines.armPoint("compressed_amalgamator", COMPRESSED_AMALGAMATOR.block());
        WorkshopMachines.armPoint("parallel_amalgamator", PARALLEL_AMALGAMATOR.block());
        WorkshopMachines.armPoint("routed_amalgamator", ROUTED_AMALGAMATOR.block());
        WorkshopMachines.armPoint("parallel_amalgamator_lane", PARALLEL_LANE.block());
        WorkshopMachines.armPoint("routed_amalgamator_lane", ROUTED_LANE.block());
    }

    private AmalgamatorTiers() {}

    private static BlockBehaviour.Properties rowProperties(MapColor colour) {
        return WorkshopMachines.properties(colour).pushReaction(PushReaction.BLOCK);
    }

    @SuppressWarnings("unchecked")
    private static Lane lane(String id, ParallelTier tier, MapColor colour) {
        DeferredHolder<BlockEntityType<?>, BlockEntityType<ParallelAmalgamatorBlockEntity>>[] type = new DeferredHolder[1];
        DeferredBlock<AmalgamatorLaneBlock> block = CreateEvenMoreRecipes.BLOCKS.registerBlock(id,
            props -> new AmalgamatorLaneBlock(props, () -> type[0].get()), rowProperties(colour).noLootTable());
        type[0] = CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register(id, () -> BlockEntityType.Builder.of(
            (pos, state) -> new ParallelAmalgamatorBlockEntity(type[0].get(), pos, state, tier), block.get()).build(null));
        return new Lane(block, type[0]);
    }

    /** Called from the mod constructor: loading the class registers everything above. */
    public static void init() {}

    /** In {@code commonSetup}'s {@code enqueueWork}: stress (Compressed x8, Parallel x3, Routed x3 x1.5) and Display Sources. */
    public static void commonSetup() {
        WorkshopMachines.stress(COMPRESSED_AMALGAMATOR.block(), AmalgamatorBlockEntity.STRESS_IMPACT, true);
        WorkshopMachines.stress(PARALLEL_AMALGAMATOR.block(), AmalgamatorBlockEntity.STRESS_IMPACT
            * ParallelAmalgamatorBlock.STRESS_MULTIPLIER * ParallelTier.PARALLEL.stressMultiplier, false);
        WorkshopMachines.stress(ROUTED_AMALGAMATOR.block(), AmalgamatorBlockEntity.STRESS_IMPACT
            * ParallelAmalgamatorBlock.STRESS_MULTIPLIER * ParallelTier.ROUTED.stressMultiplier, false);
        for (Block block : new Block[] {COMPRESSED_AMALGAMATOR.block().get(), PARALLEL_AMALGAMATOR.block().get(),
            ROUTED_AMALGAMATOR.block().get(), PARALLEL_LANE.block().get(), ROUTED_LANE.block().get()})
            DisplaySource.BY_BLOCK.add(block, Workshop.MACHINE_DISPLAY_SOURCE.get());
    }

    /** Same sides as the Amalgamator: items in from the sides and out below, fluid in from the sides. */
    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        for (BlockEntityType<? extends AmalgamatorBlockEntity> type : List.<BlockEntityType<? extends AmalgamatorBlockEntity>>of(
            COMPRESSED_AMALGAMATOR.type().get(), PARALLEL_AMALGAMATOR.type().get(), ROUTED_AMALGAMATOR.type().get(),
            PARALLEL_LANE.type().get(), ROUTED_LANE.type().get())) {
            event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type, (be, side) -> be.itemHandler(side));
            event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, type, (be, side) -> be.fluidHandler(side));
        }
    }

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        items.add(COMPRESSED_AMALGAMATOR.stack());
        items.add(PARALLEL_AMALGAMATOR.stack());
        items.add(ROUTED_AMALGAMATOR.stack());
        return items;
    }
}
