package com.more_recipes.even_more_recipes.drivetrain.stage1;

import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.BLOCKS;
import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES;
import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.ITEMS;

import java.util.List;

import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.simpleRelays.BracketedKineticBlockEntity;
import com.simibubi.create.infrastructure.config.AllConfigs;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Drivetrain Stage 1 (Frontier & Core): Wooden Shaft, Wooden Cogwheel, Half-Shaft, and Stub Cogwheel.
 */
public final class DrivetrainStage1 {

    private static BlockBehaviour.Properties wood() {
        return BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS)
            .mapColor(MapColor.WOOD)
            .sound(SoundType.WOOD)
            .noOcclusion();
    }

    private static BlockBehaviour.Properties andesite() {
        return BlockBehaviour.Properties.ofFullCopy(Blocks.STONE)
            .mapColor(MapColor.STONE)
            .sound(SoundType.STONE)
            .noOcclusion();
    }

    public static final DeferredBlock<WoodenShaftBlock> WOODEN_SHAFT = BLOCKS.registerBlock(
        "wooden_shaft", WoodenShaftBlock::new, wood());
    public static final DeferredItem<BlockItem> WOODEN_SHAFT_ITEM =
        ITEMS.registerSimpleBlockItem(WOODEN_SHAFT);

    public static final DeferredBlock<WoodenCogwheelBlock> WOODEN_COGWHEEL = BLOCKS.registerBlock(
        "wooden_cogwheel", WoodenCogwheelBlock::new, wood());
    public static final DeferredItem<BlockItem> WOODEN_COGWHEEL_ITEM =
        ITEMS.registerSimpleBlockItem(WOODEN_COGWHEEL);

    public static final DeferredBlock<HalfShaftBlock> HALF_SHAFT = BLOCKS.registerBlock(
        "half_shaft", HalfShaftBlock::new, andesite());
    public static final DeferredItem<BlockItem> HALF_SHAFT_ITEM =
        ITEMS.registerSimpleBlockItem(HALF_SHAFT);

    public static final DeferredBlock<StubCogwheelBlock> STUB_COGWHEEL = BLOCKS.registerBlock(
        "stub_cogwheel", StubCogwheelBlock::new, andesite());
    public static final DeferredItem<BlockItem> STUB_COGWHEEL_ITEM =
        ITEMS.registerSimpleBlockItem(STUB_COGWHEEL);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WoodenKineticBlockEntity>> WOODEN_SHAFT_BE =
        BLOCK_ENTITY_TYPES.register("wooden_shaft",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new WoodenKineticBlockEntity(DrivetrainStage1.WOODEN_SHAFT_BE.get(), pos, state),
                WOODEN_SHAFT.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WoodenKineticBlockEntity>> WOODEN_COGWHEEL_BE =
        BLOCK_ENTITY_TYPES.register("wooden_cogwheel",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new WoodenKineticBlockEntity(DrivetrainStage1.WOODEN_COGWHEEL_BE.get(), pos, state),
                WOODEN_COGWHEEL.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<KineticBlockEntity>> HALF_SHAFT_BE =
        BLOCK_ENTITY_TYPES.register("half_shaft",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new KineticBlockEntity(DrivetrainStage1.HALF_SHAFT_BE.get(), pos, state),
                HALF_SHAFT.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BracketedKineticBlockEntity>> STUB_COGWHEEL_BE =
        BLOCK_ENTITY_TYPES.register("stub_cogwheel",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new BracketedKineticBlockEntity(DrivetrainStage1.STUB_COGWHEEL_BE.get(), pos, state),
                STUB_COGWHEEL.get()).build(null));

    private DrivetrainStage1() {}

    public static void init() {}

    public static void commonSetup() {
        // Shafts and cogwheels have 0 stress impact, matching Create's relays.
    }

    public static void tabItems(List<ItemStack> items) {
        items.add(new ItemStack(WOODEN_SHAFT_ITEM.get()));
        items.add(new ItemStack(WOODEN_COGWHEEL_ITEM.get()));
        items.add(new ItemStack(HALF_SHAFT_ITEM.get()));
        items.add(new ItemStack(STUB_COGWHEEL_ITEM.get()));
    }
}
