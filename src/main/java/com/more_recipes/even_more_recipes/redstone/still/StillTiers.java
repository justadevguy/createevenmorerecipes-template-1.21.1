package com.more_recipes.even_more_recipes.redstone.still;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.parallel.ParallelTier;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;

/**
 * Redstone Synthesis R11b: the tiers of the Mercury Still. The Compressed Still (x2 speed, 4 runs per cycle, 8,000 mB
 * tanks), and the Parallel and Routed Stills (a row of three, only the master needs a heater; Routed adds a drain side
 * per still). No Compressed Parallel tier. See {@code guide/systems/redstone.md}.
 */
public final class StillTiers {

    public static final float COMPRESSED_SPEED = 2f;
    public static final int COMPRESSED_BATCH = 4;
    public static final int COMPRESSED_TANK = 8000;

    private static BlockBehaviour.Properties lit(MapColor colour) {
        return WorkshopMachines.properties(colour).lightLevel(state -> state.getValue(MercuryStillBlock.DISTILLING) ? 7 : 0);
    }

    private static BlockBehaviour.Properties row(MapColor colour) {
        return lit(colour).pushReaction(PushReaction.BLOCK);
    }

    public static final Machine<MercuryStillBlock, MercuryStillBlockEntity> COMPRESSED = WorkshopMachines.register(
        "compressed_mercury_still",
        props -> new MercuryStillBlock(props, () -> StillTiers.COMPRESSED.type().get()),
        (type, pos, state) -> new MercuryStillBlockEntity(type, pos, state, COMPRESSED_SPEED, COMPRESSED_TANK, COMPRESSED_BATCH),
        lit(MapColor.COLOR_BLACK));

    public record Lane(DeferredBlock<StillLaneBlock> block,
                       DeferredHolder<BlockEntityType<?>, BlockEntityType<ParallelStillBlockEntity>> type) {}

    public static final Lane PARALLEL_LANE = lane("parallel_mercury_still_lane", false, MapColor.COLOR_RED);
    public static final Lane ROUTED_LANE = lane("routed_mercury_still_lane", true, MapColor.COLOR_MAGENTA);

    public static final Machine<ParallelStillBlock, ParallelStillBlockEntity> PARALLEL = WorkshopMachines.register(
        "parallel_mercury_still",
        props -> new ParallelStillBlock(props, ParallelTier.PARALLEL, () -> StillTiers.PARALLEL.type().get(),
            () -> StillTiers.PARALLEL_LANE.block().get()),
        (type, pos, state) -> new ParallelStillBlockEntity(type, pos, state, false),
        row(MapColor.COLOR_RED));
    public static final Machine<ParallelStillBlock, ParallelStillBlockEntity> ROUTED = WorkshopMachines.register(
        "routed_mercury_still",
        props -> new ParallelStillBlock(props, ParallelTier.ROUTED, () -> StillTiers.ROUTED.type().get(),
            () -> StillTiers.ROUTED_LANE.block().get()),
        (type, pos, state) -> new ParallelStillBlockEntity(type, pos, state, true),
        row(MapColor.COLOR_MAGENTA));

    private StillTiers() {}

    @SuppressWarnings("unchecked")
    private static Lane lane(String id, boolean routed, MapColor colour) {
        DeferredHolder<BlockEntityType<?>, BlockEntityType<ParallelStillBlockEntity>>[] type = new DeferredHolder[1];
        DeferredBlock<StillLaneBlock> block = CreateEvenMoreRecipes.BLOCKS.registerBlock(id,
            props -> new StillLaneBlock(props, routed, () -> type[0].get()), row(colour).noLootTable());
        type[0] = CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register(id, () -> BlockEntityType.Builder.of(
            (pos, state) -> new ParallelStillBlockEntity(type[0].get(), pos, state, routed), block.get()).build(null));
        return new Lane(block, type[0]);
    }

    /** Called from the mod constructor: loading the class registers everything above. */
    public static void init() {}

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, COMPRESSED.type().get(), (be, side) -> be.fluidHandler());
        for (BlockEntityType<ParallelStillBlockEntity> type : List.of(PARALLEL.type().get(), ROUTED.type().get(),
            PARALLEL_LANE.type().get(), ROUTED_LANE.type().get()))
            event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, type, (be, side) -> be.fluidHandler(side));
    }

    public static List<ItemStack> tabItems() {
        return List.of(COMPRESSED.stack(), PARALLEL.stack(), ROUTED.stack());
    }
}
