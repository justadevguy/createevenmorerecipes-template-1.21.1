package com.more_recipes.even_more_recipes.ironworks.mold;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.fabrication.sand_caster.SandCasterBlockEntity;
import com.more_recipes.even_more_recipes.parallel.ParallelTier;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;

/**
 * Registration of the Mold Row (Iron Works I4): Parallel and Routed Sand Caster rows.
 * Follows the Coil Winder pattern (3-wide row, master in middle, 2 lane blocks).
 */
public final class MoldRows {

    public static final double PARALLEL_STRESS = SandCasterBlockEntity.STRESS_IMPACT * 3;
    public static final double ROUTED_STRESS = PARALLEL_STRESS * 1.5;

    public record Lane(DeferredBlock<MoldRowLaneBlock> block,
                       DeferredHolder<BlockEntityType<?>, BlockEntityType<MoldRowBlockEntity>> type) {}

    public static final Lane PARALLEL_LANE = lane("parallel_mold_row_lane", ParallelTier.PARALLEL, MapColor.COLOR_RED);
    public static final Lane ROUTED_LANE = lane("routed_mold_row_lane", ParallelTier.ROUTED, MapColor.COLOR_MAGENTA);

    public static final Machine<MoldRowBlock, MoldRowBlockEntity> PARALLEL_MOLD_ROW =
        WorkshopMachines.register("parallel_mold_row",
            props -> new MoldRowBlock(props, ParallelTier.PARALLEL,
                () -> MoldRows.PARALLEL_MOLD_ROW.type().get(), () -> MoldRows.PARALLEL_LANE.block().get()),
            (type, pos, state) -> new MoldRowBlockEntity(type, pos, state, ParallelTier.PARALLEL),
            rowProperties(MapColor.COLOR_RED));

    public static final Machine<MoldRowBlock, MoldRowBlockEntity> ROUTED_MOLD_ROW =
        WorkshopMachines.register("routed_mold_row",
            props -> new MoldRowBlock(props, ParallelTier.ROUTED,
                () -> MoldRows.ROUTED_MOLD_ROW.type().get(), () -> MoldRows.ROUTED_LANE.block().get()),
            (type, pos, state) -> new MoldRowBlockEntity(type, pos, state, ParallelTier.ROUTED),
            rowProperties(MapColor.COLOR_MAGENTA));

    static {
        WorkshopMachines.armPoint("parallel_mold_row", PARALLEL_MOLD_ROW.block());
        WorkshopMachines.armPoint("routed_mold_row", ROUTED_MOLD_ROW.block());
        WorkshopMachines.armPoint("parallel_mold_row_lane", PARALLEL_LANE.block());
        WorkshopMachines.armPoint("routed_mold_row_lane", ROUTED_LANE.block());
    }

    private MoldRows() {}

    private static BlockBehaviour.Properties rowProperties(MapColor colour) {
        return WorkshopMachines.properties(colour).pushReaction(PushReaction.BLOCK);
    }

    @SuppressWarnings("unchecked")
    private static Lane lane(String id, ParallelTier tier, MapColor colour) {
        DeferredHolder<BlockEntityType<?>, BlockEntityType<MoldRowBlockEntity>>[] type = new DeferredHolder[1];
        DeferredBlock<MoldRowLaneBlock> block = CreateEvenMoreRecipes.BLOCKS.registerBlock(id,
            props -> new MoldRowLaneBlock(props, () -> type[0].get()), rowProperties(colour).noLootTable());
        type[0] = CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register(id, () -> BlockEntityType.Builder.of(
            (pos, state) -> new MoldRowBlockEntity(type[0].get(), pos, state, tier),
            block.get()).build(null));
        return new Lane(block, type[0]);
    }

    public static void init() {}

    public static void register(IEventBus modEventBus) {}

    public static void commonSetup() {
        WorkshopMachines.stress(PARALLEL_MOLD_ROW.block(), PARALLEL_STRESS, false);
        WorkshopMachines.stress(ROUTED_MOLD_ROW.block(), ROUTED_STRESS, false);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        WorkshopMachineBlockEntity.registerCapabilities(event, PARALLEL_MOLD_ROW.type().get());
        WorkshopMachineBlockEntity.registerCapabilities(event, ROUTED_MOLD_ROW.type().get());
        WorkshopMachineBlockEntity.registerCapabilities(event, PARALLEL_LANE.type().get());
        WorkshopMachineBlockEntity.registerCapabilities(event, ROUTED_LANE.type().get());
    }

    public static List<ItemStack> tabItems() {
        return List.of(PARALLEL_MOLD_ROW.stack(), ROUTED_MOLD_ROW.stack());
    }
}
