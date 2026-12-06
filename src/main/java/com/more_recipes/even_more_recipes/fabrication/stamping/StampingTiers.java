package com.more_recipes.even_more_recipes.fabrication.stamping;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.parallel.ParallelMachines;
import com.more_recipes.even_more_recipes.parallel.ParallelTier;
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
 * The Stamping Press's higher tiers: the three-lane Parallel and Routed Stamping Presses on the {@code parallel/}
 * framework (their side lanes are the {@link com.more_recipes.even_more_recipes.parallel.ParallelPartBlock}s the
 * Parallel Press uses), mirroring the Parallel / Routed Trip Hammer. There is no Compressed or Compressed Parallel
 * tier. Hooked in through {@link StampingPresses}.
 */
public final class StampingTiers {

    private static final DeferredRegister<ArmInteractionPointType> ARM_POINTS =
        DeferredRegister.create(CreateRegistries.ARM_INTERACTION_POINT_TYPE, CreateEvenMoreRecipes.MODID);

    private static BlockBehaviour.Properties parallel(MapColor colour) {
        return BlockBehaviour.Properties.ofFullCopy(Blocks.COPPER_BLOCK).noOcclusion().mapColor(colour)
            .pushReaction(PushReaction.BLOCK);
    }

    public static final DeferredBlock<ParallelStampingPressBlock> PARALLEL_STAMPING_PRESS = parallelBlock(
        "parallel_stamping_press", ParallelTier.PARALLEL, MapColor.COLOR_RED);
    public static final DeferredItem<StampingPressBlockItem> PARALLEL_STAMPING_PRESS_ITEM = parallelItem(
        "parallel_stamping_press", PARALLEL_STAMPING_PRESS);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ParallelStampingPressBlockEntity>> PARALLEL_STAMPING_PRESS_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("parallel_stamping_press", () -> BlockEntityType.Builder.of(
            (pos, state) -> new ParallelStampingPressBlockEntity(StampingTiers.PARALLEL_STAMPING_PRESS_BE.get(), pos, state,
                ParallelTier.PARALLEL), PARALLEL_STAMPING_PRESS.get()).build(null));

    public static final DeferredBlock<ParallelStampingPressBlock> ROUTED_STAMPING_PRESS = parallelBlock(
        "routed_stamping_press", ParallelTier.ROUTED, MapColor.COLOR_MAGENTA);
    public static final DeferredItem<StampingPressBlockItem> ROUTED_STAMPING_PRESS_ITEM = parallelItem(
        "routed_stamping_press", ROUTED_STAMPING_PRESS);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ParallelStampingPressBlockEntity>> ROUTED_STAMPING_PRESS_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("routed_stamping_press", () -> BlockEntityType.Builder.of(
            (pos, state) -> new ParallelStampingPressBlockEntity(StampingTiers.ROUTED_STAMPING_PRESS_BE.get(), pos, state,
                ParallelTier.ROUTED), ROUTED_STAMPING_PRESS.get()).build(null));

    private static DeferredBlock<ParallelStampingPressBlock> parallelBlock(String id, ParallelTier tier, MapColor colour) {
        return CreateEvenMoreRecipes.BLOCKS.registerBlock(id, props -> new ParallelStampingPressBlock(props, tier), parallel(colour));
    }

    private static DeferredItem<StampingPressBlockItem> parallelItem(String id, DeferredBlock<ParallelStampingPressBlock> block) {
        return CreateEvenMoreRecipes.ITEMS.register(id, () -> new StampingPressBlockItem(block.get(), new Item.Properties()));
    }

    /** The block of a tier (PARALLEL or ROUTED: there is no Compressed Parallel Stamping Press). */
    public static DeferredBlock<ParallelStampingPressBlock> block(ParallelTier tier) {
        return tier == ParallelTier.ROUTED ? ROUTED_STAMPING_PRESS : PARALLEL_STAMPING_PRESS;
    }

    public static BlockEntityType<ParallelStampingPressBlockEntity> type(ParallelTier tier) {
        return (tier == ParallelTier.ROUTED ? ROUTED_STAMPING_PRESS_BE : PARALLEL_STAMPING_PRESS_BE).get();
    }

    /** The tiers that exist (Parallel, Routed). */
    public static final List<ParallelTier> TIERS = List.of(ParallelTier.PARALLEL, ParallelTier.ROUTED);

    static {
        // Deposit-only supply point on the master, like the plain press's ("stamping_press" in StampingPresses).
        ARM_POINTS.register("parallel_stamping_press", () -> new ArmInteractionPointType() {
            @Override
            public boolean canCreatePoint(Level level, BlockPos pos, BlockState state) {
                return state.getBlock() instanceof ParallelStampingPressBlock;
            }

            @Override
            public ArmInteractionPoint createPoint(Level level, BlockPos pos, BlockState state) {
                return new AllArmInteractionPointTypes.DepositOnlyArmInteractionPoint(this, level, pos, state);
            }
        });
    }

    private StampingTiers() {}

    /** Called from {@code StampingPresses.init()}: loading the class registers everything above. */
    public static void init() {}

    /** Called from {@code StampingPresses.register}: the arm point register. */
    public static void register(IEventBus modEventBus) {
        ARM_POINTS.register(modEventBus);
    }

    /**
     * In {@code commonSetup}'s {@code enqueueWork}: the press's 8 SU/RPM x
     * {@link ParallelStampingPressBlock#STRESS_MULTIPLIER} (3, like the Parallel Press) x the tier's multiplier
     * (1, 1.5): 24 / 36 SU/RPM.
     */
    public static void commonSetup() {
        for (ParallelTier tier : TIERS)
            BlockStressValues.IMPACTS.register(block(tier).get(),
                () -> StampingPresses.STRESS_IMPACT * ParallelStampingPressBlock.STRESS_MULTIPLIER * tier.stressMultiplier);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        for (ParallelTier tier : TIERS)
            StampingPressBlockEntity.registerCapabilities(event, type(tier));
        // A Parallel Stamping Press's side lanes take supply for the master (null for other row machines).
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ParallelMachines.PART_BE.get(),
            (part, side) -> side != Direction.DOWN && part.master() instanceof ParallelStampingPressBlockEntity press
                ? press.supplyHandler() : null);
    }

    public static List<ItemStack> tabItems() {
        return List.of(PARALLEL_STAMPING_PRESS_ITEM.toStack(), ROUTED_STAMPING_PRESS_ITEM.toStack());
    }
}
