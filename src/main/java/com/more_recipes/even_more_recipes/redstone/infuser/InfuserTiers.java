package com.more_recipes.even_more_recipes.redstone.infuser;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.parallel.ParallelTier;
import com.more_recipes.even_more_recipes.workshop.Workshop;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;
import com.simibubi.create.api.behaviour.display.DisplaySource;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;

/**
 * R11d: the Compressed, Parallel and Routed Charge Infusers (no Compressed Parallel tier). The Compressed one is the
 * Infuser with the Compressed layout (2 output slots, 16 runs per cycle), x2 speed and x8 stress; its recipe
 * {@code min_speed} still applies to the real RPM. The Parallel and Routed ones are a row of three infusers across the
 * shaft (see {@link ParallelChargeInfuserBlock}). See {@code guide/systems/redstone.md}.
 */
public final class InfuserTiers {

    /** A side lane of a Parallel / Routed Charge Infuser: block (no item) and block entity type. */
    public record Lane(DeferredBlock<ChargeInfuserLaneBlock> block,
                       DeferredHolder<BlockEntityType<?>, BlockEntityType<ParallelChargeInfuserBlockEntity>> type) {}

    public static final Machine<ChargeInfuserBlock, ChargeInfuserBlockEntity> COMPRESSED = WorkshopMachines.register(
        "compressed_charge_infuser",
        props -> new ChargeInfuserBlock(props, true, () -> InfuserTiers.COMPRESSED.type().get()),
        (type, pos, state) -> new ChargeInfuserBlockEntity(type, pos, state, true,
            ChargeInfuserBlockEntity.LAYOUT.compressed(), 1),
        WorkshopMachines.properties(MapColor.COLOR_BROWN));

    public static final Lane PARALLEL_LANE = lane("parallel_charge_infuser_lane", ParallelTier.PARALLEL, MapColor.COLOR_RED);
    public static final Lane ROUTED_LANE = lane("routed_charge_infuser_lane", ParallelTier.ROUTED, MapColor.COLOR_MAGENTA);

    public static final Machine<ParallelChargeInfuserBlock, ParallelChargeInfuserBlockEntity> PARALLEL = WorkshopMachines.register(
        "parallel_charge_infuser",
        props -> new ParallelChargeInfuserBlock(props, ParallelTier.PARALLEL,
            () -> InfuserTiers.PARALLEL.type().get(), () -> InfuserTiers.PARALLEL_LANE.block().get()),
        (type, pos, state) -> new ParallelChargeInfuserBlockEntity(type, pos, state, ParallelTier.PARALLEL),
        rowProperties(MapColor.COLOR_RED));
    public static final Machine<ParallelChargeInfuserBlock, ParallelChargeInfuserBlockEntity> ROUTED = WorkshopMachines.register(
        "routed_charge_infuser",
        props -> new ParallelChargeInfuserBlock(props, ParallelTier.ROUTED,
            () -> InfuserTiers.ROUTED.type().get(), () -> InfuserTiers.ROUTED_LANE.block().get()),
        (type, pos, state) -> new ParallelChargeInfuserBlockEntity(type, pos, state, ParallelTier.ROUTED),
        rowProperties(MapColor.COLOR_MAGENTA));

    private InfuserTiers() {}

    private static net.minecraft.world.level.block.state.BlockBehaviour.Properties rowProperties(MapColor colour) {
        return WorkshopMachines.properties(colour).pushReaction(PushReaction.BLOCK);
    }

    @SuppressWarnings("unchecked")
    private static Lane lane(String id, ParallelTier tier, MapColor colour) {
        DeferredHolder<BlockEntityType<?>, BlockEntityType<ParallelChargeInfuserBlockEntity>>[] type = new DeferredHolder[1];
        DeferredBlock<ChargeInfuserLaneBlock> block = CreateEvenMoreRecipes.BLOCKS.registerBlock(id,
            props -> new ChargeInfuserLaneBlock(props, () -> type[0].get()), rowProperties(colour).noLootTable());
        type[0] = CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register(id, () -> BlockEntityType.Builder.of(
            (pos, state) -> new ParallelChargeInfuserBlockEntity(type[0].get(), pos, state, tier), block.get()).build(null));
        return new Lane(block, type[0]);
    }

    /** Called from the mod constructor: loading the class registers everything above. */
    public static void init() {}

    /** In {@code commonSetup}'s {@code enqueueWork}: stress and the Workshop machine Display Source. */
    public static void commonSetup() {
        double base = ChargeInfuserBlockEntity.STRESS_IMPACT;
        WorkshopMachines.stress(COMPRESSED.block(), base, true);
        WorkshopMachines.stress(PARALLEL.block(), base * ParallelChargeInfuserBlock.STRESS_MULTIPLIER, false);
        WorkshopMachines.stress(ROUTED.block(),
            base * ParallelChargeInfuserBlock.STRESS_MULTIPLIER * ParallelTier.ROUTED.stressMultiplier, false);
        for (Block block : new Block[] {COMPRESSED.block().get(), PARALLEL.block().get(), ROUTED.block().get(),
            PARALLEL_LANE.block().get(), ROUTED_LANE.block().get()})
            DisplaySource.BY_BLOCK.add(block, Workshop.MACHINE_DISPLAY_SOURCE.get());
    }

    /** Items in from the top and the sides, out from below, as on the plain Charge Infuser. */
    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        for (BlockEntityType<? extends ChargeInfuserBlockEntity> type : List.of(COMPRESSED.type().get(), PARALLEL.type().get(),
            ROUTED.type().get(), PARALLEL_LANE.type().get(), ROUTED_LANE.type().get()))
            event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type, (be, side) -> be.itemHandler(side));
    }

    public static List<ItemStack> tabItems() {
        return List.of(COMPRESSED.stack(), PARALLEL.stack(), ROUTED.stack());
    }
}
