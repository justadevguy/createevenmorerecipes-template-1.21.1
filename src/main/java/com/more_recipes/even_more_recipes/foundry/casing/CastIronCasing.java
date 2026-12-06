package com.more_recipes.even_more_recipes.foundry.casing;

import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.BLOCKS;
import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES;
import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.ITEMS;

import java.util.List;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.decoration.encasing.CasingBlock;
import com.simibubi.create.content.decoration.encasing.EncasingRegistry;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.simpleRelays.SimpleKineticBlockEntity;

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
 * Foundry stage F9b: the Cast Iron Casing and its encased Shaft, Cogwheel and Large Cogwheel, a graphite copy of the
 * Kinetic tier's Steel Casing pattern (see {@code guide/systems/foundry.md}). Connected textures and renderers are in
 * {@code casing/client/CastIronCasingClient}.
 */
public final class CastIronCasing {

    public static final DeferredBlock<CasingBlock> CAST_IRON_CASING = BLOCKS.registerBlock(
        "cast_iron_casing", CasingBlock::new,
        BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).mapColor(MapColor.COLOR_GRAY));
    public static final DeferredItem<BlockItem> CAST_IRON_CASING_ITEM = ITEMS.registerSimpleBlockItem(CAST_IRON_CASING);

    private static BlockBehaviour.Properties encased() {
        return BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).mapColor(MapColor.COLOR_GRAY).noOcclusion();
    }

    public static final DeferredBlock<CastIronEncasedShaftBlock> CAST_IRON_ENCASED_SHAFT = BLOCKS.registerBlock(
        "cast_iron_encased_shaft", CastIronEncasedShaftBlock::new, encased());
    public static final DeferredItem<BlockItem> CAST_IRON_ENCASED_SHAFT_ITEM =
        ITEMS.registerSimpleBlockItem(CAST_IRON_ENCASED_SHAFT);

    public static final DeferredBlock<CastIronEncasedCogwheelBlock> CAST_IRON_ENCASED_COGWHEEL = BLOCKS.registerBlock(
        "cast_iron_encased_cogwheel", p -> new CastIronEncasedCogwheelBlock(p, false), encased());
    public static final DeferredItem<BlockItem> CAST_IRON_ENCASED_COGWHEEL_ITEM =
        ITEMS.registerSimpleBlockItem(CAST_IRON_ENCASED_COGWHEEL);

    public static final DeferredBlock<CastIronEncasedCogwheelBlock> CAST_IRON_ENCASED_LARGE_COGWHEEL = BLOCKS.registerBlock(
        "cast_iron_encased_large_cogwheel", p -> new CastIronEncasedCogwheelBlock(p, true), encased());
    public static final DeferredItem<BlockItem> CAST_IRON_ENCASED_LARGE_COGWHEEL_ITEM =
        ITEMS.registerSimpleBlockItem(CAST_IRON_ENCASED_LARGE_COGWHEEL);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<KineticBlockEntity>> CAST_IRON_ENCASED_SHAFT_BE =
        BLOCK_ENTITY_TYPES.register("cast_iron_encased_shaft",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new KineticBlockEntity(CastIronCasing.CAST_IRON_ENCASED_SHAFT_BE.get(), pos, state),
                CAST_IRON_ENCASED_SHAFT.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SimpleKineticBlockEntity>> CAST_IRON_ENCASED_COGWHEEL_BE =
        BLOCK_ENTITY_TYPES.register("cast_iron_encased_cogwheel",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new SimpleKineticBlockEntity(CastIronCasing.CAST_IRON_ENCASED_COGWHEEL_BE.get(), pos, state),
                CAST_IRON_ENCASED_COGWHEEL.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SimpleKineticBlockEntity>> CAST_IRON_ENCASED_LARGE_COGWHEEL_BE =
        BLOCK_ENTITY_TYPES.register("cast_iron_encased_large_cogwheel",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new SimpleKineticBlockEntity(CastIronCasing.CAST_IRON_ENCASED_LARGE_COGWHEEL_BE.get(), pos, state),
                CAST_IRON_ENCASED_LARGE_COGWHEEL.get()).build(null));

    private CastIronCasing() {}

    /** Loading the class adds the blocks, items and block entity types to our registers. */
    public static void init() {}

    /**
     * Common setup, inside {@code enqueueWork}: clicking the casing on a Shaft or Cogwheel encases it. Like the
     * Steel ones, the encased blocks have no stress impact of their own (Create registers none for its own).
     */
    public static void commonSetup() {
        EncasingRegistry.addVariant(AllBlocks.SHAFT.get(), CAST_IRON_ENCASED_SHAFT.get());
        EncasingRegistry.addVariant(AllBlocks.COGWHEEL.get(), CAST_IRON_ENCASED_COGWHEEL.get());
        EncasingRegistry.addVariant(AllBlocks.LARGE_COGWHEEL.get(), CAST_IRON_ENCASED_LARGE_COGWHEEL.get());
    }

    public static void tabItems(List<ItemStack> items) {
        items.add(new ItemStack(CAST_IRON_CASING_ITEM.get()));
        items.add(new ItemStack(CAST_IRON_ENCASED_SHAFT_ITEM.get()));
        items.add(new ItemStack(CAST_IRON_ENCASED_COGWHEEL_ITEM.get()));
        items.add(new ItemStack(CAST_IRON_ENCASED_LARGE_COGWHEEL_ITEM.get()));
    }
}
