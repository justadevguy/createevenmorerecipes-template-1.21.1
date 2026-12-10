package com.more_recipes.even_more_recipes.hardware.kinetic;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.simibubi.create.api.stress.BlockStressValues;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;

/**
 * Kinetic &amp; drivetrain hardware: Reinforced Chain Drive, Spring Chain Tensioner,
 * Pillow Block Bearing, Torsion Spring Accumulators, and Mechanical Hinge.
 */
public final class HardwareKinetic {

    private static final List<DeferredBlock<? extends Block>> BLOCKS = new ArrayList<>();

    public static final DeferredBlock<ReinforcedChainDriveBlock> REINFORCED_CHAIN_DRIVE =
        reg("reinforced_chain_drive", ReinforcedChainDriveBlock::new, metal(4.5f));
    public static final DeferredBlock<PillowBlockBearingBlock> SPRING_CHAIN_TENSIONER =
        reg("spring_chain_tensioner", p -> new PillowBlockBearingBlock(p, true), metal(4.0f));
    public static final DeferredBlock<PillowBlockBearingBlock> PILLOW_BLOCK_BEARING =
        reg("pillow_block_bearing", p -> new PillowBlockBearingBlock(p, false), metal(4.0f));

    public static final DeferredBlock<TorsionSpringBlock> IRON_TORSION_ACCUMULATOR =
        reg("iron_torsion_accumulator", p -> new TorsionSpringBlock(p, TorsionSpringBlock.Tier.IRON), metal(4.5f));
    public static final DeferredBlock<TorsionSpringBlock> STEEL_TORSION_ACCUMULATOR =
        reg("steel_torsion_accumulator", p -> new TorsionSpringBlock(p, TorsionSpringBlock.Tier.STEEL), metal(5.5f));
    public static final DeferredBlock<TorsionSpringBlock> TITANIUM_TORSION_ACCUMULATOR =
        reg("titanium_torsion_accumulator", p -> new TorsionSpringBlock(p, TorsionSpringBlock.Tier.TITANIUM), metal(6.5f));

    public static final DeferredBlock<MechanicalHingeBlock> MECHANICAL_HINGE =
        reg("mechanical_hinge", MechanicalHingeBlock::new, metal(4.0f));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<KineticBlockEntity>> REINFORCED_CHAIN_DRIVE_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("reinforced_chain_drive", () ->
            BlockEntityType.Builder.of((pos, state) -> new KineticBlockEntity(HardwareKinetic.REINFORCED_CHAIN_DRIVE_BE.get(), pos, state),
                REINFORCED_CHAIN_DRIVE.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<KineticBlockEntity>> SPRING_TENSIONER_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("spring_chain_tensioner", () ->
            BlockEntityType.Builder.of((pos, state) -> new KineticBlockEntity(HardwareKinetic.SPRING_TENSIONER_BE.get(), pos, state),
                SPRING_CHAIN_TENSIONER.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<KineticBlockEntity>> PILLOW_BEARING_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("pillow_block_bearing", () ->
            BlockEntityType.Builder.of((pos, state) -> new KineticBlockEntity(HardwareKinetic.PILLOW_BEARING_BE.get(), pos, state),
                PILLOW_BLOCK_BEARING.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TorsionSpringBlockEntity>> IRON_TORSION_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("iron_torsion_accumulator", () ->
            BlockEntityType.Builder.of((pos, state) -> new TorsionSpringBlockEntity(HardwareKinetic.IRON_TORSION_BE.get(), pos, state),
                IRON_TORSION_ACCUMULATOR.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TorsionSpringBlockEntity>> STEEL_TORSION_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("steel_torsion_accumulator", () ->
            BlockEntityType.Builder.of((pos, state) -> new TorsionSpringBlockEntity(HardwareKinetic.STEEL_TORSION_BE.get(), pos, state),
                STEEL_TORSION_ACCUMULATOR.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TorsionSpringBlockEntity>> TITANIUM_TORSION_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("titanium_torsion_accumulator", () ->
            BlockEntityType.Builder.of((pos, state) -> new TorsionSpringBlockEntity(HardwareKinetic.TITANIUM_TORSION_BE.get(), pos, state),
                TITANIUM_TORSION_ACCUMULATOR.get()).build(null));

    private HardwareKinetic() {}

    private static BlockBehaviour.Properties metal(float strength) {
        return BlockBehaviour.Properties.of()
            .mapColor(MapColor.METAL)
            .strength(strength, strength + 2.0f)
            .sound(SoundType.METAL)
            .noOcclusion()
            .requiresCorrectToolForDrops();
    }

    private static <T extends Block> DeferredBlock<T> reg(String id,
            java.util.function.Function<BlockBehaviour.Properties, T> factory, BlockBehaviour.Properties props) {
        DeferredBlock<T> block = CreateEvenMoreRecipes.BLOCKS.registerBlock(id, factory, props);
        CreateEvenMoreRecipes.ITEMS.registerItem(id, p -> new BlockItem(block.get(), p));
        BLOCKS.add(block);
        return block;
    }

    public static void init() {}

    public static void register(IEventBus modEventBus) {}

    public static void commonSetup() {
        BlockStressValues.IMPACTS.register(REINFORCED_CHAIN_DRIVE.get(), () -> 0.5);
        BlockStressValues.IMPACTS.register(SPRING_CHAIN_TENSIONER.get(), () -> 0.0);
        BlockStressValues.IMPACTS.register(PILLOW_BLOCK_BEARING.get(), () -> 0.0);
        BlockStressValues.CAPACITIES.register(IRON_TORSION_ACCUMULATOR.get(), () -> 16.0);
        BlockStressValues.CAPACITIES.register(STEEL_TORSION_ACCUMULATOR.get(), () -> 32.0);
        BlockStressValues.CAPACITIES.register(TITANIUM_TORSION_ACCUMULATOR.get(), () -> 64.0);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {}

    public static List<ItemStack> tabItems() {
        List<ItemStack> list = new ArrayList<>(BLOCKS.size());
        for (DeferredBlock<? extends Block> b : BLOCKS) {
            list.add(new ItemStack(b.get()));
        }
        return list;
    }
}
