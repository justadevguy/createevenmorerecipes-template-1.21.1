package com.more_recipes.even_more_recipes.workshop.machine;

import java.util.function.Function;
import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.compressed_kinetics.CompressedMachine;
import com.simibubi.create.api.registry.CreateRegistries;
import com.simibubi.create.api.stress.BlockStressValues;
import com.simibubi.create.content.kinetics.mechanicalArm.AllArmInteractionPointTypes;
import com.simibubi.create.content.kinetics.mechanicalArm.ArmInteractionPointType;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Registration helpers shared by the Workshop machines: one call registers a block, its item and its block entity
 * type ({@link #register}), one call gives it a stress impact ({@link #stress}), one call makes it a Mechanical Arm
 * point ({@link #armPoint}). Everything lands on the mod's shared registers (and our own arm point register, bound in
 * {@code Workshop.register}), so call these from static fields of a sub-holder that {@code Workshop.init()} loads.
 */
public final class WorkshopMachines {

    private static final DeferredRegister<ArmInteractionPointType> ARM_POINTS =
        DeferredRegister.create(CreateRegistries.ARM_INTERACTION_POINT_TYPE, CreateEvenMoreRecipes.MODID);

    private WorkshopMachines() {}

    /** A registered machine: block, block item and block entity type, all under one id. */
    public record Machine<B extends Block, BE extends BlockEntity>(DeferredBlock<B> block, DeferredItem<BlockItem> item,
                                                                    DeferredHolder<BlockEntityType<?>, BlockEntityType<BE>> type) {
        public ItemStack stack() {
            return item.toStack();
        }
    }

    /** Builds a block entity of a given type (the type is passed in so one class serves both tiers). */
    @FunctionalInterface
    public interface BlockEntityFactory<BE extends BlockEntity> {
        BE create(BlockEntityType<BE> type, BlockPos pos, BlockState state);
    }

    /**
     * Registers a block, its item and its block entity type, all named {@code id}. Example:
     * <pre>{@code
     * public static final Machine<OilPressBlock, OilPressBlockEntity> PRESS = WorkshopMachines.register("seed_oil_press",
     *     props -> new OilPressBlock(props, false), (type, pos, state) -> new OilPressBlockEntity(type, pos, state, false),
     *     WorkshopMachines.properties(MapColor.COLOR_ORANGE));
     * }</pre>
     */
    public static <B extends Block, BE extends BlockEntity> Machine<B, BE> register(String id,
            Function<BlockBehaviour.Properties, B> block, BlockEntityFactory<BE> blockEntity, BlockBehaviour.Properties properties) {
        DeferredBlock<B> blockHolder = CreateEvenMoreRecipes.BLOCKS.registerBlock(id, block, properties);
        DeferredItem<BlockItem> item = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(blockHolder);
        @SuppressWarnings("unchecked")
        DeferredHolder<BlockEntityType<?>, BlockEntityType<BE>>[] type = new DeferredHolder[1];
        type[0] = CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register(id, () -> BlockEntityType.Builder.of(
            (pos, state) -> blockEntity.create(type[0].get(), pos, state), blockHolder.get()).build(null));
        return new Machine<>(blockHolder, item, type[0]);
    }

    /** Usual machine block properties: metal, Centrifuge-like strength, {@code noOcclusion} (models with gaps). */
    public static BlockBehaviour.Properties properties(MapColor colour) {
        return BlockBehaviour.Properties.of().mapColor(colour).strength(3.5f, 6f).sound(SoundType.METAL).noOcclusion();
    }

    /**
     * In {@code commonSetup}'s {@code enqueueWork}: the machine's stress impact per RPM, times
     * {@link CompressedMachine#STRESS_MULTIPLIER} (8) when {@code compressed}.
     */
    public static void stress(Supplier<? extends Block> block, double impactPerRpm, boolean compressed) {
        double impact = compressed ? impactPerRpm * CompressedMachine.STRESS_MULTIPLIER : impactPerRpm;
        BlockStressValues.IMPACTS.register(block.get(), () -> impact);
    }

    /**
     * Makes a block a Mechanical Arm point that works like Create's Millstone point: the arm inserts through the
     * block's item handler and takes from it. Create's own types match its blocks by name, hence a copy per block.
     * Call from a static initialiser (before registration); {@code id} must be unique (use the block id).
     */
    public static void armPoint(String id, Supplier<? extends Block> block) {
        ARM_POINTS.register(id, () -> new AllArmInteractionPointTypes.MillstoneType() {
            @Override
            public boolean canCreatePoint(Level level, BlockPos pos, BlockState state) {
                return state.is(block.get());
            }
        });
    }

    /** Called once from {@code Workshop.register}. */
    public static void register(IEventBus modEventBus) {
        ARM_POINTS.register(modEventBus);
    }
}
