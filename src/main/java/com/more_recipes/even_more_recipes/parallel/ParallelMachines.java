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
        "parallel_mechanical_press", ParallelPressBlock::new, machine());
    public static final DeferredItem<AssemblyOperatorBlockItem> PRESS_ITEM = CreateEvenMoreRecipes.ITEMS.registerItem(
        "parallel_mechanical_press", props -> new AssemblyOperatorBlockItem(PRESS.get(), props));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ParallelPressBlockEntity>> PRESS_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("parallel_mechanical_press", () -> BlockEntityType.Builder.of(
            (pos, state) -> new ParallelPressBlockEntity(ParallelMachines.PRESS_BE.get(), pos, state), PRESS.get()).build(null));

    // Parallel Mixer
    public static final DeferredBlock<ParallelMixerBlock> MIXER = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "parallel_mechanical_mixer", ParallelMixerBlock::new, machine());
    public static final DeferredItem<AssemblyOperatorBlockItem> MIXER_ITEM = CreateEvenMoreRecipes.ITEMS.registerItem(
        "parallel_mechanical_mixer", props -> new AssemblyOperatorBlockItem(MIXER.get(), props));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ParallelMixerBlockEntity>> MIXER_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("parallel_mechanical_mixer", () -> BlockEntityType.Builder.of(
            (pos, state) -> new ParallelMixerBlockEntity(ParallelMachines.MIXER_BE.get(), pos, state), MIXER.get()).build(null));

    // Parallel Deployer
    public static final DeferredBlock<ParallelDeployerBlock> DEPLOYER = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "parallel_deployer", ParallelDeployerBlock::new, machine());
    public static final DeferredItem<AssemblyOperatorBlockItem> DEPLOYER_ITEM = CreateEvenMoreRecipes.ITEMS.registerItem(
        "parallel_deployer", props -> new AssemblyOperatorBlockItem(DEPLOYER.get(), props));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ParallelDeployerBlockEntity>> DEPLOYER_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("parallel_deployer", () -> BlockEntityType.Builder.of(
            (pos, state) -> new ParallelDeployerBlockEntity(ParallelMachines.DEPLOYER_BE.get(), pos, state), DEPLOYER.get()).build(null));

    // Dual Mechanical Arm
    public static final DeferredBlock<DualArmBlock> DUAL_ARM = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "dual_mechanical_arm", DualArmBlock::new, BlockBehaviour.Properties.ofFullCopy(Blocks.COPPER_BLOCK).noOcclusion()
            .mapColor(MapColor.COLOR_RED));
    public static final DeferredItem<ArmItem> DUAL_ARM_ITEM = CreateEvenMoreRecipes.ITEMS.registerItem(
        "dual_mechanical_arm", props -> new ArmItem(DUAL_ARM.get(), props));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DualArmBlockEntity>> DUAL_ARM_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("dual_mechanical_arm", () -> BlockEntityType.Builder.of(
            (pos, state) -> new DualArmBlockEntity(ParallelMachines.DUAL_ARM_BE.get(), pos, state), DUAL_ARM.get()).build(null));

    // Assembly Station
    public static final DeferredBlock<AssemblyStationBlock> ASSEMBLY_STATION = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "assembly_station", AssemblyStationBlock::new, BlockBehaviour.Properties.ofFullCopy(Blocks.COPPER_BLOCK)
            .mapColor(MapColor.COLOR_RED));
    public static final DeferredItem<BlockItem> ASSEMBLY_STATION_ITEM =
        CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(ASSEMBLY_STATION);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AssemblyStationBlockEntity>> ASSEMBLY_STATION_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("assembly_station", () -> BlockEntityType.Builder.of(
            (pos, state) -> new AssemblyStationBlockEntity(ParallelMachines.ASSEMBLY_STATION_BE.get(), pos, state),
            ASSEMBLY_STATION.get()).build(null));

    private ParallelMachines() {}

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        ParallelDeployerBlockEntity.registerCapabilities(event, DEPLOYER_BE.get());
        AssemblyStationBlockEntity.registerCapabilities(event, ASSEMBLY_STATION_BE.get());
    }

    /** Loads this class so its entries are in the shared registers before they are registered. */
    public static void init() {}

    /** Inside commonSetup's enqueueWork: stress impacts. */
    public static void commonSetup() {
        BlockStressValues.IMPACTS.register(PRESS.get(),
            () -> BlockStressValues.getImpact(AllBlocks.MECHANICAL_PRESS.get()) * ParallelPressBlock.STRESS_MULTIPLIER);
        BlockStressValues.IMPACTS.register(MIXER.get(),
            () -> BlockStressValues.getImpact(AllBlocks.MECHANICAL_MIXER.get()) * ParallelMixerBlock.STRESS_MULTIPLIER);
        BlockStressValues.IMPACTS.register(DEPLOYER.get(),
            () -> BlockStressValues.getImpact(AllBlocks.DEPLOYER.get()) * ParallelDeployerBlock.STRESS_MULTIPLIER);
        BlockStressValues.IMPACTS.register(DUAL_ARM.get(),
            () -> BlockStressValues.getImpact(AllBlocks.MECHANICAL_ARM.get()) * DualArmBlock.STRESS_MULTIPLIER);
        BlockStressValues.IMPACTS.register(ASSEMBLY_STATION.get(), () -> AssemblyStationBlockEntity.STRESS_IMPACT);
    }

    public static List<ItemStack> tabItems() {
        return List.of(PRESS_ITEM.toStack(), MIXER_ITEM.toStack(), DEPLOYER_ITEM.toStack(), DUAL_ARM_ITEM.toStack(),
            ASSEMBLY_STATION_ITEM.toStack());
    }
}
