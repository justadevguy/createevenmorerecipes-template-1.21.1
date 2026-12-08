package com.more_recipes.even_more_recipes.redstone.retort;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.parallel.ParallelTier;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;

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

/**
 * The Cinnabar Retort tiers (R11a of the Redstone Synthesis update): the Compressed Cinnabar Retort (x2 speed, 4 runs
 * per cycle, bigger tank and slots) and the Parallel / Routed Cinnabar Retorts (a row of three retorts, see
 * {@link RetortRowBlock}). Like the Coil Winder tiers; there is no Compressed Parallel tier. See
 * {@code guide/systems/redstone.md}.
 */
public final class RetortTiers {

    public static final float COMPRESSED_SPEED = 2.0f;
    public static final int COMPRESSED_BATCH = 4;
    public static final int COMPRESSED_INPUT_SLOTS = 12;
    public static final int COMPRESSED_OUTPUT_SLOTS = 4;
    public static final int COMPRESSED_TANK = 16000;

    public static final Machine<CinnabarRetortBlock, CinnabarRetortBlockEntity> COMPRESSED =
        WorkshopMachines.register("compressed_cinnabar_retort",
            props -> new CinnabarRetortBlock(props, () -> RetortTiers.COMPRESSED.type().get()),
            (type, pos, state) -> new CinnabarRetortBlockEntity(type, pos, state, COMPRESSED_SPEED, COMPRESSED_BATCH,
                COMPRESSED_INPUT_SLOTS, COMPRESSED_OUTPUT_SLOTS, COMPRESSED_TANK, false),
            properties(false));

    /** A side lane of a Parallel / Routed retort: block (no item) and block entity type. */
    public record Lane(DeferredBlock<RetortLaneBlock> block,
                       DeferredHolder<BlockEntityType<?>, BlockEntityType<CinnabarRetortBlockEntity>> type) {}

    public static final Lane PARALLEL_LANE = lane("parallel_cinnabar_retort_lane", false);
    public static final Lane ROUTED_LANE = lane("routed_cinnabar_retort_lane", true);

    public static final Machine<RetortRowBlock, CinnabarRetortBlockEntity> PARALLEL =
        WorkshopMachines.register("parallel_cinnabar_retort",
            props -> new RetortRowBlock(props, ParallelTier.PARALLEL, () -> RetortTiers.PARALLEL.type().get(),
                () -> RetortTiers.PARALLEL_LANE.block().get()),
            (type, pos, state) -> new CinnabarRetortBlockEntity(type, pos, state, CinnabarRetorts.BASE_SPEED,
                CinnabarRetorts.BASE_BATCH, CinnabarRetortBlockEntity.INPUT_SLOTS, CinnabarRetortBlockEntity.OUTPUT_SLOTS,
                CinnabarRetortBlockEntity.TANK_CAPACITY, false),
            properties(true));
    public static final Machine<RetortRowBlock, CinnabarRetortBlockEntity> ROUTED =
        WorkshopMachines.register("routed_cinnabar_retort",
            props -> new RetortRowBlock(props, ParallelTier.ROUTED, () -> RetortTiers.ROUTED.type().get(),
                () -> RetortTiers.ROUTED_LANE.block().get()),
            (type, pos, state) -> new CinnabarRetortBlockEntity(type, pos, state, CinnabarRetorts.BASE_SPEED,
                CinnabarRetorts.BASE_BATCH, CinnabarRetortBlockEntity.INPUT_SLOTS, CinnabarRetortBlockEntity.OUTPUT_SLOTS,
                CinnabarRetortBlockEntity.TANK_CAPACITY, true),
            properties(true));

    private RetortTiers() {}

    private static BlockBehaviour.Properties properties(boolean row) {
        BlockBehaviour.Properties props = BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(5f, 9f)
            .sound(SoundType.NETHERITE_BLOCK).noOcclusion()
            .lightLevel(state -> state.getValue(CinnabarRetortBlock.LIT) ? 12 : 0);
        return row ? props.pushReaction(PushReaction.BLOCK) : props;
    }

    @SuppressWarnings("unchecked")
    private static Lane lane(String id, boolean routed) {
        DeferredHolder<BlockEntityType<?>, BlockEntityType<CinnabarRetortBlockEntity>>[] type = new DeferredHolder[1];
        DeferredBlock<RetortLaneBlock> block = CreateEvenMoreRecipes.BLOCKS.registerBlock(id,
            props -> new RetortLaneBlock(props, () -> type[0].get()), properties(true).noLootTable());
        type[0] = CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register(id, () -> BlockEntityType.Builder.of(
            (pos, state) -> new CinnabarRetortBlockEntity(type[0].get(), pos, state, CinnabarRetorts.BASE_SPEED,
                CinnabarRetorts.BASE_BATCH, CinnabarRetortBlockEntity.INPUT_SLOTS, CinnabarRetortBlockEntity.OUTPUT_SLOTS,
                CinnabarRetortBlockEntity.TANK_CAPACITY, routed), block.get()).build(null));
        return new Lane(block, type[0]);
    }

    /** Called from the mod constructor: loading the class registers everything above. */
    public static void init() {}

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        for (BlockEntityType<CinnabarRetortBlockEntity> type : List.of(COMPRESSED.type().get(), PARALLEL.type().get(),
            ROUTED.type().get(), PARALLEL_LANE.type().get(), ROUTED_LANE.type().get())) {
            event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, type, (be, side) -> be.fluidHandler());
            event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type, (be, side) -> be.itemHandler(side));
        }
    }

    public static List<ItemStack> tabItems() {
        return List.of(COMPRESSED.stack(), PARALLEL.stack(), ROUTED.stack());
    }

    /** The blocks that are a retort of some tier (for the JEI catalysts). */
    public static List<Block> catalystBlocks() {
        return List.of(COMPRESSED.block().get(), PARALLEL.block().get(), ROUTED.block().get());
    }
}
