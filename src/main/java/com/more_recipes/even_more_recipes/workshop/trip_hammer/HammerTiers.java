package com.more_recipes.even_more_recipes.workshop.trip_hammer;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.parallel.ParallelMachines;
import com.more_recipes.even_more_recipes.parallel.ParallelPartBlock;
import com.more_recipes.even_more_recipes.parallel.ParallelTier;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.simibubi.create.api.registry.CreateRegistries;
import com.simibubi.create.api.stress.BlockStressValues;
import com.simibubi.create.content.kinetics.mechanicalArm.AllArmInteractionPointTypes;
import com.simibubi.create.content.kinetics.mechanicalArm.ArmInteractionPoint;
import com.simibubi.create.content.kinetics.mechanicalArm.ArmInteractionPointType;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * The Trip Hammer's higher tiers: the Compressed Trip Hammer (Steel ladder: whole stacks per strike, 2x speed, 8x
 * stress) and the three-lane Parallel, Routed and Compressed Parallel Trip Hammers on the {@code parallel/} framework
 * (their side lanes are the {@link ParallelPartBlock}s the Parallel Press uses).
 */
public final class HammerTiers {

    private static final DeferredRegister<ArmInteractionPointType> ARM_POINTS =
        DeferredRegister.create(CreateRegistries.ARM_INTERACTION_POINT_TYPE, CreateEvenMoreRecipes.MODID);

    // ---- Compressed Trip Hammer -------------------------------------------------------------------------------------

    public static final DeferredBlock<TripHammerBlock> COMPRESSED_TRIP_HAMMER = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "compressed_trip_hammer", props -> new TripHammerBlock(props, true), WorkshopMachines.properties(MapColor.COLOR_GRAY));
    public static final DeferredItem<TripHammerBlockItem> COMPRESSED_TRIP_HAMMER_ITEM = CreateEvenMoreRecipes.ITEMS.register(
        "compressed_trip_hammer", () -> new TripHammerBlockItem(COMPRESSED_TRIP_HAMMER.get(), new Item.Properties()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TripHammerBlockEntity>> COMPRESSED_TRIP_HAMMER_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("compressed_trip_hammer", () -> BlockEntityType.Builder.of(
            (pos, state) -> new TripHammerBlockEntity(HammerTiers.COMPRESSED_TRIP_HAMMER_BE.get(), pos, state, true),
            COMPRESSED_TRIP_HAMMER.get()).build(null));

    // ---- Parallel / Routed / Compressed Parallel Trip Hammers ---------------------------------------------------------

    private static BlockBehaviour.Properties parallel(MapColor colour) {
        return BlockBehaviour.Properties.ofFullCopy(Blocks.COPPER_BLOCK).noOcclusion().mapColor(colour)
            .pushReaction(PushReaction.BLOCK);
    }

    public static final DeferredBlock<ParallelTripHammerBlock> PARALLEL_TRIP_HAMMER = parallelBlock(
        "parallel_trip_hammer", ParallelTier.PARALLEL, MapColor.COLOR_RED);
    public static final DeferredItem<TripHammerBlockItem> PARALLEL_TRIP_HAMMER_ITEM = parallelItem(
        "parallel_trip_hammer", PARALLEL_TRIP_HAMMER);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ParallelTripHammerBlockEntity>> PARALLEL_TRIP_HAMMER_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("parallel_trip_hammer", () -> BlockEntityType.Builder.of(
            (pos, state) -> new ParallelTripHammerBlockEntity(HammerTiers.PARALLEL_TRIP_HAMMER_BE.get(), pos, state,
                ParallelTier.PARALLEL), PARALLEL_TRIP_HAMMER.get()).build(null));

    public static final DeferredBlock<ParallelTripHammerBlock> ROUTED_TRIP_HAMMER = parallelBlock(
        "routed_trip_hammer", ParallelTier.ROUTED, MapColor.COLOR_MAGENTA);
    public static final DeferredItem<TripHammerBlockItem> ROUTED_TRIP_HAMMER_ITEM = parallelItem(
        "routed_trip_hammer", ROUTED_TRIP_HAMMER);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ParallelTripHammerBlockEntity>> ROUTED_TRIP_HAMMER_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("routed_trip_hammer", () -> BlockEntityType.Builder.of(
            (pos, state) -> new ParallelTripHammerBlockEntity(HammerTiers.ROUTED_TRIP_HAMMER_BE.get(), pos, state,
                ParallelTier.ROUTED), ROUTED_TRIP_HAMMER.get()).build(null));

    public static final DeferredBlock<ParallelTripHammerBlock> COMPRESSED_PARALLEL_TRIP_HAMMER = parallelBlock(
        "compressed_parallel_trip_hammer", ParallelTier.COMPRESSED, MapColor.CRIMSON_NYLIUM);
    public static final DeferredItem<TripHammerBlockItem> COMPRESSED_PARALLEL_TRIP_HAMMER_ITEM = parallelItem(
        "compressed_parallel_trip_hammer", COMPRESSED_PARALLEL_TRIP_HAMMER);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ParallelTripHammerBlockEntity>> COMPRESSED_PARALLEL_TRIP_HAMMER_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("compressed_parallel_trip_hammer", () -> BlockEntityType.Builder.of(
            (pos, state) -> new ParallelTripHammerBlockEntity(HammerTiers.COMPRESSED_PARALLEL_TRIP_HAMMER_BE.get(), pos, state,
                ParallelTier.COMPRESSED), COMPRESSED_PARALLEL_TRIP_HAMMER.get()).build(null));

    private static DeferredBlock<ParallelTripHammerBlock> parallelBlock(String id, ParallelTier tier, MapColor colour) {
        return CreateEvenMoreRecipes.BLOCKS.registerBlock(id, props -> new ParallelTripHammerBlock(props, tier), parallel(colour));
    }

    private static DeferredItem<TripHammerBlockItem> parallelItem(String id, DeferredBlock<ParallelTripHammerBlock> block) {
        return CreateEvenMoreRecipes.ITEMS.register(id, () -> new TripHammerBlockItem(block.get(), new Item.Properties()));
    }

    /** The Parallel Trip Hammer's tier's block. */
    public static DeferredBlock<ParallelTripHammerBlock> parallelBlock(ParallelTier tier) {
        return tier.pick(PARALLEL_TRIP_HAMMER, ROUTED_TRIP_HAMMER, COMPRESSED_PARALLEL_TRIP_HAMMER);
    }

    public static BlockEntityType<ParallelTripHammerBlockEntity> parallelType(ParallelTier tier) {
        return tier.pick(PARALLEL_TRIP_HAMMER_BE, ROUTED_TRIP_HAMMER_BE, COMPRESSED_PARALLEL_TRIP_HAMMER_BE).get();
    }

    static {
        // Deposit-only supply points, like the plain hammer's ("trip_hammer" in TripHammers).
        ARM_POINTS.register("compressed_trip_hammer", () -> depositOnly(COMPRESSED_TRIP_HAMMER));
        ARM_POINTS.register("parallel_trip_hammer", () -> new ArmInteractionPointType() {
            @Override
            public boolean canCreatePoint(Level level, BlockPos pos, BlockState state) {
                return state.getBlock() instanceof ParallelTripHammerBlock;
            }

            @Override
            public ArmInteractionPoint createPoint(Level level, BlockPos pos, BlockState state) {
                return new AllArmInteractionPointTypes.DepositOnlyArmInteractionPoint(this, level, pos, state);
            }
        });
    }

    private static ArmInteractionPointType depositOnly(DeferredBlock<?> block) {
        return new ArmInteractionPointType() {
            @Override
            public boolean canCreatePoint(Level level, BlockPos pos, BlockState state) {
                return state.is(block.get());
            }

            @Override
            public ArmInteractionPoint createPoint(Level level, BlockPos pos, BlockState state) {
                return new AllArmInteractionPointTypes.DepositOnlyArmInteractionPoint(this, level, pos, state);
            }
        };
    }

    private HammerTiers() {}

    /** Called from {@code Workshop.init()}: loading the class registers everything above. */
    public static void init() {}

    /** Called from {@code Workshop.register}: the arm point register. */
    public static void register(IEventBus modEventBus) {
        ARM_POINTS.register(modEventBus);
    }

    /**
     * In {@code commonSetup}'s {@code enqueueWork}. Compressed: 8x the Trip Hammer's 8 SU/RPM. Parallel tiers: the
     * Trip Hammer's x {@link ParallelTripHammerBlock#STRESS_MULTIPLIER} (3, like the Parallel Press) x the tier's
     * multiplier (1, 1.5, 8): 24 / 36 / 192 SU/RPM.
     */
    public static void commonSetup() {
        WorkshopMachines.stress(COMPRESSED_TRIP_HAMMER, TripHammers.STRESS_IMPACT, true);
        for (ParallelTier tier : ParallelTier.values())
            BlockStressValues.IMPACTS.register(parallelBlock(tier).get(),
                () -> TripHammers.STRESS_IMPACT * ParallelTripHammerBlock.STRESS_MULTIPLIER * tier.stressMultiplier);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        TripHammerBlockEntity.registerCapabilities(event, COMPRESSED_TRIP_HAMMER_BE.get());
        for (ParallelTier tier : ParallelTier.values())
            TripHammerBlockEntity.registerCapabilities(event, parallelType(tier));
        // A Parallel Trip Hammer's side lanes take supply and oil for the master (null for other row machines).
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ParallelMachines.PART_BE.get(),
            (part, side) -> side != Direction.DOWN && part.master() instanceof ParallelTripHammerBlockEntity hammer
                ? hammer.supplyHandler() : null);
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, ParallelMachines.PART_BE.get(),
            (part, side) -> side != Direction.DOWN && part.master() instanceof ParallelTripHammerBlockEntity hammer
                ? hammer.oilHandler() : null);
    }

    public static List<ItemStack> tabItems() {
        return List.of(COMPRESSED_TRIP_HAMMER_ITEM.toStack(), PARALLEL_TRIP_HAMMER_ITEM.toStack(),
            ROUTED_TRIP_HAMMER_ITEM.toStack(), COMPRESSED_PARALLEL_TRIP_HAMMER_ITEM.toStack());
    }
}
