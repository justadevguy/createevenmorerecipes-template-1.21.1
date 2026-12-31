package com.more_recipes.even_more_recipes.supercompressed;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.workshop.vacuum.ItemVacuums;
import com.more_recipes.even_more_recipes.compressed_drain.CompressedItemDrainBlockEntity;
import com.more_recipes.even_more_recipes.compressed_kinetics.crusher.CompressedCrushingWheelControllerBlockEntity;
import com.more_recipes.even_more_recipes.compressed_kinetics.millstone.CompressedMillstoneBlockEntity;
import com.more_recipes.even_more_recipes.compressed_spout.CompressedSpoutBlockEntity;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.api.stress.BlockStressValues;
import com.simibubi.create.content.processing.AssemblyOperatorBlockItem;

import com.simibubi.create.content.contraptions.glue.SuperGlueItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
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
 * The Supercompressed tier (guide/systems/compressed.md): an upgrade of a Compressed machine, one rung above it, with
 * 4x the stress, 4x the tanks, 1.5x the speed. Chat 1 holds the kinetic pilot: Millstone, Spout, Item Drain and
 * Crushing Wheel. Each is its Compressed block's subclass under its own block entity type; the recipes, models and
 * lang are written by tools/supercompressed/gen_supercompressed.py.
 */
public final class Supercompressed {

    private Supercompressed() {}

    // ---- Titanium line (the Bronze-graded Compressed machines) ----------------------------------------------------

    public static final DeferredBlock<SupercompressedMillstoneBlock> MILLSTONE = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "supercompressed_millstone",
        SupercompressedMillstoneBlock::new,
        BlockBehaviour.Properties.ofFullCopy(Blocks.COPPER_BLOCK).mapColor(MapColor.METAL));
    public static final DeferredItem<BlockItem> MILLSTONE_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(MILLSTONE);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SupercompressedMillstoneBlockEntity>> MILLSTONE_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("supercompressed_millstone",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new SupercompressedMillstoneBlockEntity(Supercompressed.MILLSTONE_BE.get(), pos, state),
                MILLSTONE.get()).build(null));

    public static final DeferredBlock<SupercompressedSpoutBlock> SPOUT = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "supercompressed_spout",
        SupercompressedSpoutBlock::new,
        BlockBehaviour.Properties.ofFullCopy(Blocks.COPPER_BLOCK).noOcclusion());
    // Like Create's spout item: placed above a belt or depot, it leaves the one-block gap the spout needs.
    public static final DeferredItem<AssemblyOperatorBlockItem> SPOUT_ITEM = CreateEvenMoreRecipes.ITEMS.registerItem(
        "supercompressed_spout",
        props -> new AssemblyOperatorBlockItem(SPOUT.get(), props));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SupercompressedSpoutBlockEntity>> SPOUT_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("supercompressed_spout",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new SupercompressedSpoutBlockEntity(Supercompressed.SPOUT_BE.get(), pos, state),
                SPOUT.get()).build(null));

    public static final DeferredBlock<SupercompressedItemDrainBlock> ITEM_DRAIN = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "supercompressed_item_drain",
        SupercompressedItemDrainBlock::new,
        BlockBehaviour.Properties.ofFullCopy(Blocks.COPPER_BLOCK).noOcclusion());
    public static final DeferredItem<BlockItem> ITEM_DRAIN_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(ITEM_DRAIN);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SupercompressedItemDrainBlockEntity>> ITEM_DRAIN_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("supercompressed_item_drain",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new SupercompressedItemDrainBlockEntity(Supercompressed.ITEM_DRAIN_BE.get(), pos, state),
                ITEM_DRAIN.get()).build(null));

    // ---- Blazesteel line (the Steel-graded Compressed machines) ---------------------------------------------------

    public static final DeferredBlock<SupercompressedCrushingWheelBlock> CRUSHING_WHEEL = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "supercompressed_crushing_wheel",
        SupercompressedCrushingWheelBlock::new,
        BlockBehaviour.Properties.ofFullCopy(Blocks.COPPER_BLOCK).noOcclusion().mapColor(MapColor.METAL));
    public static final DeferredItem<BlockItem> CRUSHING_WHEEL_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(CRUSHING_WHEEL);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SupercompressedCrushingWheelBlockEntity>> CRUSHING_WHEEL_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("supercompressed_crushing_wheel",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new SupercompressedCrushingWheelBlockEntity(Supercompressed.CRUSHING_WHEEL_BE.get(), pos, state),
                CRUSHING_WHEEL.get()).build(null));

    // Invisible block placed between two wheels, which does the crushing (no item; same properties as Create's).
    public static final DeferredBlock<SupercompressedCrushingWheelControllerBlock> CRUSHING_WHEEL_CONTROLLER =
        CreateEvenMoreRecipes.BLOCKS.registerBlock(
            "supercompressed_crushing_wheel_controller",
            SupercompressedCrushingWheelControllerBlock::new,
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.STONE)
                .noOcclusion()
                .noLootTable()
                .air()
                .noCollission()
                .pushReaction(PushReaction.BLOCK));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SupercompressedCrushingWheelControllerBlockEntity>> CRUSHING_WHEEL_CONTROLLER_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("supercompressed_crushing_wheel_controller",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new SupercompressedCrushingWheelControllerBlockEntity(
                    Supercompressed.CRUSHING_WHEEL_CONTROLLER_BE.get(), pos, state),
                CRUSHING_WHEEL_CONTROLLER.get()).build(null));

    /** Ultra Glue with 5x the durability (9,900 uses = 100x Create's Super Glue); a plain {@code SuperGlueItem}, so it works wherever Super Glue does. */
    public static final int ULTRA_GLUE_DURABILITY = CreateEvenMoreRecipes.ULTRA_GLUE_DURABILITY * 5;
    public static final DeferredItem<SuperGlueItem> ULTRA_GLUE = CreateEvenMoreRecipes.ITEMS.registerItem("supercompressed_ultra_glue",
        SuperGlueItem::new, new Item.Properties().stacksTo(1).durability(ULTRA_GLUE_DURABILITY));

    /** Called from the mod constructor: loads this class so the DeferredRegisters receive the entries above. */
    public static void init() {
        SupercompressedMachines.init();
    }

    /** Inside enqueueWork: stress, like Create's, follows its config. */
    public static void commonSetup() {
        BlockStressValues.IMPACTS.register(MILLSTONE.get(),
            () -> BlockStressValues.getImpact(AllBlocks.MILLSTONE.get()) * SupercompressedMillstoneBlock.STRESS_MULTIPLIER);
        BlockStressValues.IMPACTS.register(CRUSHING_WHEEL.get(),
            () -> BlockStressValues.getImpact(AllBlocks.CRUSHING_WHEEL.get()) * SupercompressedCrushingWheelBlock.STRESS_MULTIPLIER);
        SupercompressedMachines.commonSetup();
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        CompressedMillstoneBlockEntity.registerCapabilities(event, MILLSTONE_BE.get());
        CompressedSpoutBlockEntity.registerCapabilities(event, SPOUT_BE.get());
        CompressedItemDrainBlockEntity.registerCapabilities(event, ITEM_DRAIN_BE.get());
        CompressedCrushingWheelControllerBlockEntity.registerCapabilities(event, CRUSHING_WHEEL_CONTROLLER_BE.get());
        SupercompressedMachines.registerCapabilities(event);
    }

    /** Creative tab order: Titanium line first, then the Blazesteel line. */
    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>(List.of(new ItemStack(MILLSTONE_ITEM.get()), new ItemStack(SPOUT_ITEM.get()),
            new ItemStack(ITEM_DRAIN_ITEM.get()), new ItemStack(CRUSHING_WHEEL_ITEM.get())));
        items.addAll(SupercompressedMachines.tabItems());
        items.add(ItemVacuums.SUPER.stack());
        items.add(new ItemStack(ULTRA_GLUE.get()));
        return items;
    }
}
