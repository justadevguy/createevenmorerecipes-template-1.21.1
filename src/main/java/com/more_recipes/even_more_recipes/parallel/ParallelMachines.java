package com.more_recipes.even_more_recipes.parallel;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.parallel.assembly.AssemblyStationBlock;
import com.more_recipes.even_more_recipes.parallel.assembly.AssemblyStationBlockEntity;
import com.more_recipes.even_more_recipes.parallel.arm.DualArmBlock;
import com.more_recipes.even_more_recipes.parallel.arm.DualArmBlockEntity;
import com.more_recipes.even_more_recipes.parallel.deployer.ParallelDeployerBlock;
import com.more_recipes.even_more_recipes.parallel.deployer.ParallelDeployerBlockEntity;
import com.more_recipes.even_more_recipes.parallel.mixer.ParallelMixerBlock;
import com.more_recipes.even_more_recipes.parallel.mixer.ParallelMixerBlockEntity;
import com.more_recipes.even_more_recipes.parallel.press.ParallelPressBlock;
import com.more_recipes.even_more_recipes.parallel.press.ParallelPressBlockEntity;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.api.stress.BlockStressValues;
import com.simibubi.create.content.kinetics.mechanicalArm.ArmItem;
import com.simibubi.create.content.processing.AssemblyOperatorBlockItem;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * The machines made with the Parallel Mechanism. Registered into the mod's shared registers; loading this class (from
 * the mod constructor) is what adds them.
 */
public final class ParallelMachines {

    private static BlockBehaviour.Properties machine() {
        return BlockBehaviour.Properties.ofFullCopy(Blocks.COPPER_BLOCK).noOcclusion().mapColor(MapColor.COLOR_RED)
            .pushReaction(PushReaction.BLOCK);
    }

    // Side lanes of the 3-wide machines
    public static final DeferredBlock<ParallelPartBlock> PART = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "parallel_machine_part", ParallelPartBlock::new, machine().noLootTable());
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ParallelPartBlockEntity>> PART_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("parallel_machine_part", () -> BlockEntityType.Builder.of(
            (pos, state) -> new ParallelPartBlockEntity(ParallelMachines.PART_BE.get(), pos, state), PART.get()).build(null));

    // Parallel Press
    public static final DeferredBlock<ParallelPressBlock> PRESS = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "parallel_mechanical_press", props -> new ParallelPressBlock(props, ParallelTier.PARALLEL), machine());
    public static final DeferredItem<AssemblyOperatorBlockItem> PRESS_ITEM = CreateEvenMoreRecipes.ITEMS.registerItem(
        "parallel_mechanical_press", props -> new AssemblyOperatorBlockItem(PRESS.get(), props));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ParallelPressBlockEntity>> PRESS_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("parallel_mechanical_press", () -> BlockEntityType.Builder.of(
            (pos, state) -> new ParallelPressBlockEntity(ParallelMachines.PRESS_BE.get(), pos, state, ParallelTier.PARALLEL), PRESS.get()).build(null));

    // Parallel Mixer
    public static final DeferredBlock<ParallelMixerBlock> MIXER = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "parallel_mechanical_mixer", props -> new ParallelMixerBlock(props, ParallelTier.PARALLEL), machine());
    public static final DeferredItem<AssemblyOperatorBlockItem> MIXER_ITEM = CreateEvenMoreRecipes.ITEMS.registerItem(
        "parallel_mechanical_mixer", props -> new AssemblyOperatorBlockItem(MIXER.get(), props));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ParallelMixerBlockEntity>> MIXER_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("parallel_mechanical_mixer", () -> BlockEntityType.Builder.of(
            (pos, state) -> new ParallelMixerBlockEntity(ParallelMachines.MIXER_BE.get(), pos, state, ParallelTier.PARALLEL), MIXER.get()).build(null));

    // Parallel Deployer
    public static final DeferredBlock<ParallelDeployerBlock> DEPLOYER = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "parallel_deployer", props -> new ParallelDeployerBlock(props, ParallelTier.PARALLEL), machine());
    public static final DeferredItem<AssemblyOperatorBlockItem> DEPLOYER_ITEM = CreateEvenMoreRecipes.ITEMS.registerItem(
        "parallel_deployer", props -> new AssemblyOperatorBlockItem(DEPLOYER.get(), props));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ParallelDeployerBlockEntity>> DEPLOYER_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("parallel_deployer", () -> BlockEntityType.Builder.of(
            (pos, state) -> new ParallelDeployerBlockEntity(ParallelMachines.DEPLOYER_BE.get(), pos, state, ParallelTier.PARALLEL), DEPLOYER.get()).build(null));

    // Compressed Parallel machines: the same classes with the compressed flag, under their own block entity types.
    private static BlockBehaviour.Properties compressedMachine() {
        return machine().mapColor(MapColor.CRIMSON_NYLIUM);
    }

    public static final DeferredBlock<ParallelPressBlock> COMPRESSED_PRESS = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "compressed_parallel_mechanical_press", props -> new ParallelPressBlock(props, ParallelTier.COMPRESSED), compressedMachine());
    public static final DeferredItem<AssemblyOperatorBlockItem> COMPRESSED_PRESS_ITEM = CreateEvenMoreRecipes.ITEMS.registerItem(
        "compressed_parallel_mechanical_press", props -> new AssemblyOperatorBlockItem(COMPRESSED_PRESS.get(), props));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ParallelPressBlockEntity>> COMPRESSED_PRESS_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("compressed_parallel_mechanical_press", () -> BlockEntityType.Builder.of(
            (pos, state) -> new ParallelPressBlockEntity(ParallelMachines.COMPRESSED_PRESS_BE.get(), pos, state, ParallelTier.COMPRESSED),
            COMPRESSED_PRESS.get()).build(null));

    public static final DeferredBlock<ParallelMixerBlock> COMPRESSED_MIXER = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "compressed_parallel_mechanical_mixer", props -> new ParallelMixerBlock(props, ParallelTier.COMPRESSED), compressedMachine());
    public static final DeferredItem<AssemblyOperatorBlockItem> COMPRESSED_MIXER_ITEM = CreateEvenMoreRecipes.ITEMS.registerItem(
        "compressed_parallel_mechanical_mixer", props -> new AssemblyOperatorBlockItem(COMPRESSED_MIXER.get(), props));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ParallelMixerBlockEntity>> COMPRESSED_MIXER_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("compressed_parallel_mechanical_mixer", () -> BlockEntityType.Builder.of(
            (pos, state) -> new ParallelMixerBlockEntity(ParallelMachines.COMPRESSED_MIXER_BE.get(), pos, state, ParallelTier.COMPRESSED),
            COMPRESSED_MIXER.get()).build(null));

    public static final DeferredBlock<ParallelDeployerBlock> COMPRESSED_DEPLOYER = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "compressed_parallel_deployer", props -> new ParallelDeployerBlock(props, ParallelTier.COMPRESSED), compressedMachine());
    public static final DeferredItem<AssemblyOperatorBlockItem> COMPRESSED_DEPLOYER_ITEM = CreateEvenMoreRecipes.ITEMS.registerItem(
        "compressed_parallel_deployer", props -> new AssemblyOperatorBlockItem(COMPRESSED_DEPLOYER.get(), props));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ParallelDeployerBlockEntity>> COMPRESSED_DEPLOYER_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("compressed_parallel_deployer", () -> BlockEntityType.Builder.of(
            (pos, state) -> new ParallelDeployerBlockEntity(ParallelMachines.COMPRESSED_DEPLOYER_BE.get(), pos, state, ParallelTier.COMPRESSED),
            COMPRESSED_DEPLOYER.get()).build(null));

    // Dual Mechanical Arm
    public static final DeferredBlock<DualArmBlock> DUAL_ARM = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "dual_mechanical_arm", props -> new DualArmBlock(props, ParallelTier.PARALLEL), BlockBehaviour.Properties.ofFullCopy(Blocks.COPPER_BLOCK).noOcclusion()
            .mapColor(MapColor.COLOR_RED));
    public static final DeferredItem<ArmItem> DUAL_ARM_ITEM = CreateEvenMoreRecipes.ITEMS.registerItem(
        "dual_mechanical_arm", props -> new ArmItem(DUAL_ARM.get(), props));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DualArmBlockEntity>> DUAL_ARM_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("dual_mechanical_arm", () -> BlockEntityType.Builder.of(
            (pos, state) -> new DualArmBlockEntity(ParallelMachines.DUAL_ARM_BE.get(), pos, state, ParallelTier.PARALLEL), DUAL_ARM.get()).build(null));

    // Compressed Dual Mechanical Arm
    public static final DeferredBlock<DualArmBlock> COMPRESSED_DUAL_ARM = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "compressed_dual_mechanical_arm", props -> new DualArmBlock(props, ParallelTier.COMPRESSED), BlockBehaviour.Properties
            .ofFullCopy(Blocks.COPPER_BLOCK).noOcclusion().mapColor(MapColor.CRIMSON_NYLIUM));
    public static final DeferredItem<ArmItem> COMPRESSED_DUAL_ARM_ITEM = CreateEvenMoreRecipes.ITEMS.registerItem(
        "compressed_dual_mechanical_arm", props -> new ArmItem(COMPRESSED_DUAL_ARM.get(), props));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DualArmBlockEntity>> COMPRESSED_DUAL_ARM_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("compressed_dual_mechanical_arm", () -> BlockEntityType.Builder.of(
            (pos, state) -> new DualArmBlockEntity(ParallelMachines.COMPRESSED_DUAL_ARM_BE.get(), pos, state, ParallelTier.COMPRESSED),
            COMPRESSED_DUAL_ARM.get()).build(null));

    // Assembly Station
    public static final DeferredBlock<AssemblyStationBlock> ASSEMBLY_STATION = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "assembly_station", props -> new AssemblyStationBlock(props, ParallelTier.PARALLEL), BlockBehaviour.Properties.ofFullCopy(Blocks.COPPER_BLOCK)
            .mapColor(MapColor.COLOR_RED));
    public static final DeferredItem<BlockItem> ASSEMBLY_STATION_ITEM =
        CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(ASSEMBLY_STATION);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AssemblyStationBlockEntity>> ASSEMBLY_STATION_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("assembly_station", () -> BlockEntityType.Builder.of(
            (pos, state) -> new AssemblyStationBlockEntity(ParallelMachines.ASSEMBLY_STATION_BE.get(), pos, state, ParallelTier.PARALLEL),
            ASSEMBLY_STATION.get()).build(null));

    // Compressed Assembly Station
    public static final DeferredBlock<AssemblyStationBlock> COMPRESSED_ASSEMBLY_STATION = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "compressed_assembly_station", props -> new AssemblyStationBlock(props, ParallelTier.COMPRESSED), BlockBehaviour.Properties
            .ofFullCopy(Blocks.COPPER_BLOCK).mapColor(MapColor.CRIMSON_NYLIUM));
    public static final DeferredItem<BlockItem> COMPRESSED_ASSEMBLY_STATION_ITEM =
        CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(COMPRESSED_ASSEMBLY_STATION);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AssemblyStationBlockEntity>> COMPRESSED_ASSEMBLY_STATION_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("compressed_assembly_station", () -> BlockEntityType.Builder.of(
            (pos, state) -> new AssemblyStationBlockEntity(ParallelMachines.COMPRESSED_ASSEMBLY_STATION_BE.get(), pos, state, ParallelTier.COMPRESSED),
            COMPRESSED_ASSEMBLY_STATION.get()).build(null));

    // Routed machines (Parallel + Logistics Node): the same classes with the Routed tier, under their own block entity
    // types.
    private static BlockBehaviour.Properties routedMachine() {
        return machine().mapColor(MapColor.COLOR_MAGENTA);
    }

    public static final DeferredBlock<ParallelPressBlock> ROUTED_PRESS = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "routed_mechanical_press", props -> new ParallelPressBlock(props, ParallelTier.ROUTED), routedMachine());
    public static final DeferredItem<AssemblyOperatorBlockItem> ROUTED_PRESS_ITEM = CreateEvenMoreRecipes.ITEMS.registerItem(
        "routed_mechanical_press", props -> new AssemblyOperatorBlockItem(ROUTED_PRESS.get(), props));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ParallelPressBlockEntity>> ROUTED_PRESS_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("routed_mechanical_press", () -> BlockEntityType.Builder.of(
            (pos, state) -> new ParallelPressBlockEntity(ParallelMachines.ROUTED_PRESS_BE.get(), pos, state, ParallelTier.ROUTED),
            ROUTED_PRESS.get()).build(null));

    public static final DeferredBlock<ParallelMixerBlock> ROUTED_MIXER = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "routed_mechanical_mixer", props -> new ParallelMixerBlock(props, ParallelTier.ROUTED), routedMachine());
    public static final DeferredItem<AssemblyOperatorBlockItem> ROUTED_MIXER_ITEM = CreateEvenMoreRecipes.ITEMS.registerItem(
        "routed_mechanical_mixer", props -> new AssemblyOperatorBlockItem(ROUTED_MIXER.get(), props));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ParallelMixerBlockEntity>> ROUTED_MIXER_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("routed_mechanical_mixer", () -> BlockEntityType.Builder.of(
            (pos, state) -> new ParallelMixerBlockEntity(ParallelMachines.ROUTED_MIXER_BE.get(), pos, state, ParallelTier.ROUTED),
            ROUTED_MIXER.get()).build(null));

    public static final DeferredBlock<ParallelDeployerBlock> ROUTED_DEPLOYER = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "routed_deployer", props -> new ParallelDeployerBlock(props, ParallelTier.ROUTED), routedMachine());
    public static final DeferredItem<AssemblyOperatorBlockItem> ROUTED_DEPLOYER_ITEM = CreateEvenMoreRecipes.ITEMS.registerItem(
        "routed_deployer", props -> new AssemblyOperatorBlockItem(ROUTED_DEPLOYER.get(), props));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ParallelDeployerBlockEntity>> ROUTED_DEPLOYER_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("routed_deployer", () -> BlockEntityType.Builder.of(
            (pos, state) -> new ParallelDeployerBlockEntity(ParallelMachines.ROUTED_DEPLOYER_BE.get(), pos, state, ParallelTier.ROUTED),
            ROUTED_DEPLOYER.get()).build(null));

    public static final DeferredBlock<DualArmBlock> ROUTED_DUAL_ARM = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "routed_dual_mechanical_arm", props -> new DualArmBlock(props, ParallelTier.ROUTED), BlockBehaviour.Properties
            .ofFullCopy(Blocks.COPPER_BLOCK).noOcclusion().mapColor(MapColor.COLOR_MAGENTA));
    public static final DeferredItem<ArmItem> ROUTED_DUAL_ARM_ITEM = CreateEvenMoreRecipes.ITEMS.registerItem(
        "routed_dual_mechanical_arm", props -> new ArmItem(ROUTED_DUAL_ARM.get(), props));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DualArmBlockEntity>> ROUTED_DUAL_ARM_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("routed_dual_mechanical_arm", () -> BlockEntityType.Builder.of(
            (pos, state) -> new DualArmBlockEntity(ParallelMachines.ROUTED_DUAL_ARM_BE.get(), pos, state, ParallelTier.ROUTED),
            ROUTED_DUAL_ARM.get()).build(null));

    public static final DeferredBlock<AssemblyStationBlock> ROUTED_ASSEMBLY_STATION = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "routed_assembly_station", props -> new AssemblyStationBlock(props, ParallelTier.ROUTED), BlockBehaviour.Properties
            .ofFullCopy(Blocks.COPPER_BLOCK).mapColor(MapColor.COLOR_MAGENTA));
    public static final DeferredItem<BlockItem> ROUTED_ASSEMBLY_STATION_ITEM =
        CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(ROUTED_ASSEMBLY_STATION);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AssemblyStationBlockEntity>> ROUTED_ASSEMBLY_STATION_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("routed_assembly_station", () -> BlockEntityType.Builder.of(
            (pos, state) -> new AssemblyStationBlockEntity(ParallelMachines.ROUTED_ASSEMBLY_STATION_BE.get(), pos, state, ParallelTier.ROUTED),
            ROUTED_ASSEMBLY_STATION.get()).build(null));

    private ParallelMachines() {}

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        ParallelDeployerBlockEntity.registerCapabilities(event, DEPLOYER_BE.get());
        ParallelDeployerBlockEntity.registerCapabilities(event, ROUTED_DEPLOYER_BE.get());
        ParallelDeployerBlockEntity.registerCapabilities(event, COMPRESSED_DEPLOYER_BE.get());
        AssemblyStationBlockEntity.registerCapabilities(event, ASSEMBLY_STATION_BE.get());
        AssemblyStationBlockEntity.registerCapabilities(event, ROUTED_ASSEMBLY_STATION_BE.get());
        AssemblyStationBlockEntity.registerCapabilities(event, COMPRESSED_ASSEMBLY_STATION_BE.get());
    }

    /** Loads this class so its entries are in the shared registers before they are registered. */
    public static void init() {}

    /** Inside commonSetup's enqueueWork: stress impacts (the Parallel machine's times its tier's multiplier). */
    public static void commonSetup() {
        stress(PRESS, ROUTED_PRESS, COMPRESSED_PRESS, AllBlocks.MECHANICAL_PRESS.get(), ParallelPressBlock.STRESS_MULTIPLIER);
        stress(MIXER, ROUTED_MIXER, COMPRESSED_MIXER, AllBlocks.MECHANICAL_MIXER.get(), ParallelMixerBlock.STRESS_MULTIPLIER);
        stress(DEPLOYER, ROUTED_DEPLOYER, COMPRESSED_DEPLOYER, AllBlocks.DEPLOYER.get(), ParallelDeployerBlock.STRESS_MULTIPLIER);
        stress(DUAL_ARM, ROUTED_DUAL_ARM, COMPRESSED_DUAL_ARM, AllBlocks.MECHANICAL_ARM.get(), DualArmBlock.STRESS_MULTIPLIER);
        for (ParallelTier tier : ParallelTier.values())
            BlockStressValues.IMPACTS.register(tier.pick(ASSEMBLY_STATION, ROUTED_ASSEMBLY_STATION, COMPRESSED_ASSEMBLY_STATION).get(),
                () -> AssemblyStationBlockEntity.STRESS_IMPACT * tier.stressMultiplier);
    }

    private static void stress(DeferredBlock<?> parallel, DeferredBlock<?> routed, DeferredBlock<?> compressed, Block create,
                               double parallelMultiplier) {
        for (ParallelTier tier : ParallelTier.values())
            BlockStressValues.IMPACTS.register(tier.pick(parallel, routed, compressed).get(),
                () -> BlockStressValues.getImpact(create) * parallelMultiplier * tier.stressMultiplier);
    }

    public static List<ItemStack> tabItems() {
        return List.of(PRESS_ITEM.toStack(), MIXER_ITEM.toStack(), DEPLOYER_ITEM.toStack(), DUAL_ARM_ITEM.toStack(),
            ASSEMBLY_STATION_ITEM.toStack(), ROUTED_PRESS_ITEM.toStack(), ROUTED_MIXER_ITEM.toStack(),
            ROUTED_DEPLOYER_ITEM.toStack(), ROUTED_DUAL_ARM_ITEM.toStack(), ROUTED_ASSEMBLY_STATION_ITEM.toStack(),
            COMPRESSED_PRESS_ITEM.toStack(), COMPRESSED_MIXER_ITEM.toStack(),
            COMPRESSED_DEPLOYER_ITEM.toStack(), COMPRESSED_DUAL_ARM_ITEM.toStack(), COMPRESSED_ASSEMBLY_STATION_ITEM.toStack());
    }
}
