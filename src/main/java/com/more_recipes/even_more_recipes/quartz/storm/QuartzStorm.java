package com.more_recipes.even_more_recipes.quartz.storm;

import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.BLOCKS;
import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES;
import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.ITEMS;

import java.util.List;

import com.simibubi.create.api.stress.BlockStressValues;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * The Storm quartz machines (Quartz update, stage Q8): the Piezo Generator (a Mechanical Press strike makes it
 * turn), the Tesla Coil (zaps hostile mobs, needs 64 RPM) and the Storm Engine (burns Storm Collector charge).
 * Loading this class (one line in the mod constructor) adds the blocks, items and block entities to the shared
 * registers. Guide: {@code guide/systems/quartz.md}.
 */
public final class QuartzStorm {

    private static BlockBehaviour.Properties casing(MapColor colour) {
        return BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).mapColor(colour).noOcclusion();
    }

    public static final DeferredBlock<PiezoGeneratorBlock> PIEZO_GENERATOR = BLOCKS.registerBlock(
        "piezo_generator", PiezoGeneratorBlock::new, casing(MapColor.STONE));
    public static final DeferredItem<BlockItem> PIEZO_GENERATOR_ITEM = ITEMS.registerSimpleBlockItem(PIEZO_GENERATOR);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PiezoGeneratorBlockEntity>> PIEZO_GENERATOR_BE =
        BLOCK_ENTITY_TYPES.register("piezo_generator",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new PiezoGeneratorBlockEntity(QuartzStorm.PIEZO_GENERATOR_BE.get(), pos, state),
                PIEZO_GENERATOR.get()).build(null));

    public static final DeferredBlock<TeslaCoilBlock> TESLA_COIL = BLOCKS.registerBlock(
        "tesla_coil", TeslaCoilBlock::new, casing(MapColor.COLOR_GRAY));
    public static final DeferredItem<BlockItem> TESLA_COIL_ITEM = ITEMS.registerSimpleBlockItem(TESLA_COIL);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TeslaCoilBlockEntity>> TESLA_COIL_BE =
        BLOCK_ENTITY_TYPES.register("tesla_coil",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new TeslaCoilBlockEntity(QuartzStorm.TESLA_COIL_BE.get(), pos, state),
                TESLA_COIL.get()).build(null));

    public static final DeferredBlock<StormEngineBlock> STORM_ENGINE = BLOCKS.registerBlock(
        "storm_engine", StormEngineBlock::new, casing(MapColor.COLOR_GRAY));
    public static final DeferredItem<BlockItem> STORM_ENGINE_ITEM = ITEMS.registerSimpleBlockItem(STORM_ENGINE);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<StormEngineBlockEntity>> STORM_ENGINE_BE =
        BLOCK_ENTITY_TYPES.register("storm_engine",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new StormEngineBlockEntity(QuartzStorm.STORM_ENGINE_BE.get(), pos, state),
                STORM_ENGINE.get()).build(null));

    private QuartzStorm() {}

    public static void init() {}

    /** Called inside commonSetup's enqueueWork: the stress numbers Create's tooltips and the stressometer read. */
    public static void commonSetup() {
        BlockStressValues.CAPACITIES.register(PIEZO_GENERATOR.get(), () -> PiezoGeneratorBlockEntity.CAPACITY);
        BlockStressValues.RPM.register(PIEZO_GENERATOR.get(), new BlockStressValues.GeneratedRpm(PiezoGeneratorBlockEntity.RPM, true));
        BlockStressValues.IMPACTS.register(TESLA_COIL.get(), () -> TeslaCoilBlockEntity.IMPACT);
        BlockStressValues.CAPACITIES.register(STORM_ENGINE.get(), () -> StormEngineBlockEntity.CAPACITY);
        BlockStressValues.RPM.register(STORM_ENGINE.get(), new BlockStressValues.GeneratedRpm(StormEngineBlockEntity.RPM, true));
    }

    /** Creative tab entries, hooked right after {@code Quartz.tabItems()}. */
    public static List<ItemStack> tabItems() {
        return List.of(PIEZO_GENERATOR_ITEM.toStack(), TESLA_COIL_ITEM.toStack(), STORM_ENGINE_ITEM.toStack());
    }
}
