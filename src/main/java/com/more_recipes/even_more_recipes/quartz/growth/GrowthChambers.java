package com.more_recipes.even_more_recipes.quartz.growth;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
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
 * Registration of the Crystal Growth Chambers (Quartz update Q1): the base chamber, the Compressed one and the Parallel
 * one (a row of three, with its lane block). Hooked into the mod with one line per method (constructor, commonSetup,
 * capabilities, creative tab). See {@code guide/systems/quartz.md}.
 */
public final class GrowthChambers {

    public static final Machine<GrowthChamberBlock, GrowthChamberBlockEntity> CHAMBER = WorkshopMachines.register(
        "crystal_growth_chamber",
        props -> new GrowthChamberBlock(props, false, () -> GrowthChambers.CHAMBER.type().get()),
        (type, pos, state) -> new GrowthChamberBlockEntity(type, pos, state, false),
        WorkshopMachines.properties(MapColor.COLOR_LIGHT_BLUE));
    public static final Machine<GrowthChamberBlock, GrowthChamberBlockEntity> COMPRESSED_CHAMBER = WorkshopMachines.register(
        "compressed_crystal_growth_chamber",
        props -> new GrowthChamberBlock(props, true, () -> GrowthChambers.COMPRESSED_CHAMBER.type().get()),
        (type, pos, state) -> new GrowthChamberBlockEntity(type, pos, state, true),
        WorkshopMachines.properties(MapColor.COLOR_BROWN));

    /** The side lane of the Parallel chamber: block (no item) and block entity type. */
    public record Lane(DeferredBlock<GrowthLaneBlock> block,
                       DeferredHolder<BlockEntityType<?>, BlockEntityType<ParallelGrowthChamberBlockEntity>> type) {}

    public static final Lane PARALLEL_LANE = lane("parallel_crystal_growth_chamber_lane");

    public static final Machine<ParallelGrowthChamberBlock, ParallelGrowthChamberBlockEntity> PARALLEL_CHAMBER =
        WorkshopMachines.register("parallel_crystal_growth_chamber",
            props -> new ParallelGrowthChamberBlock(props, () -> GrowthChambers.PARALLEL_CHAMBER.type().get(),
                () -> GrowthChambers.PARALLEL_LANE.block().get()),
            (type, pos, state) -> new ParallelGrowthChamberBlockEntity(type, pos, state),
            rowProperties());

    static {
        WorkshopMachines.armPoint("crystal_growth_chamber", CHAMBER.block());
        WorkshopMachines.armPoint("compressed_crystal_growth_chamber", COMPRESSED_CHAMBER.block());
        WorkshopMachines.armPoint("parallel_crystal_growth_chamber", PARALLEL_CHAMBER.block());
        WorkshopMachines.armPoint("parallel_crystal_growth_chamber_lane", PARALLEL_LANE.block());
    }

    private GrowthChambers() {}

    private static net.minecraft.world.level.block.state.BlockBehaviour.Properties rowProperties() {
        return WorkshopMachines.properties(MapColor.COLOR_RED).pushReaction(PushReaction.BLOCK);
    }

    @SuppressWarnings("unchecked")
    private static Lane lane(String id) {
        DeferredHolder<BlockEntityType<?>, BlockEntityType<ParallelGrowthChamberBlockEntity>>[] type = new DeferredHolder[1];
        DeferredBlock<GrowthLaneBlock> block = CreateEvenMoreRecipes.BLOCKS.registerBlock(id,
            props -> new GrowthLaneBlock(props, () -> type[0].get()), rowProperties().noLootTable());
        type[0] = CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register(id, () -> BlockEntityType.Builder.of(
            (pos, state) -> new ParallelGrowthChamberBlockEntity(type[0].get(), pos, state), block.get()).build(null));
        return new Lane(block, type[0]);
    }

    /** Called from the mod constructor: loading the class registers everything above. */
    public static void init() {}

    /** In {@code commonSetup}'s {@code enqueueWork}: stress (4 / 32 / 12 SU per RPM) and the Workshop Display Source. */
    public static void commonSetup() {
        WorkshopMachines.stress(CHAMBER.block(), GrowthChamberBlockEntity.STRESS_IMPACT, false);
        WorkshopMachines.stress(COMPRESSED_CHAMBER.block(), GrowthChamberBlockEntity.STRESS_IMPACT, true);
        WorkshopMachines.stress(PARALLEL_CHAMBER.block(),
            GrowthChamberBlockEntity.STRESS_IMPACT * ParallelGrowthChamberBlock.LANES, false);
        for (Block block : new Block[] {CHAMBER.block().get(), COMPRESSED_CHAMBER.block().get(),
            PARALLEL_CHAMBER.block().get(), PARALLEL_LANE.block().get()})
            DisplaySource.BY_BLOCK.add(block, Workshop.MACHINE_DISPLAY_SOURCE.get());
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        WorkshopMachineBlockEntity.registerCapabilities(event, CHAMBER.type().get());
        WorkshopMachineBlockEntity.registerCapabilities(event, COMPRESSED_CHAMBER.type().get());
        WorkshopMachineBlockEntity.registerCapabilities(event, PARALLEL_CHAMBER.type().get());
        WorkshopMachineBlockEntity.registerCapabilities(event, PARALLEL_LANE.type().get());
    }

    public static List<ItemStack> tabItems() {
        return List.of(CHAMBER.stack(), COMPRESSED_CHAMBER.stack(), PARALLEL_CHAMBER.stack());
    }
}
