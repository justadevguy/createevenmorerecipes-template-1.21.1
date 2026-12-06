package com.more_recipes.even_more_recipes.frontier.galvanized;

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
 * Frontier FR11: the Galvanized Casing and its encased Shaft, Cogwheel and Large Cogwheel, a copy of the Foundry's Cast
 * Iron Casing pattern (see {@code guide/systems/frontier.md}). Connected textures and renderers are in
 * {@code galvanized/client/GalvanizedCasingClient}.
 */
public final class GalvanizedCasing {

    public static final DeferredBlock<CasingBlock> GALVANIZED_CASING = BLOCKS.registerBlock(
        "galvanized_casing", CasingBlock::new,
        BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).mapColor(MapColor.COLOR_LIGHT_BLUE));
    public static final DeferredItem<BlockItem> GALVANIZED_CASING_ITEM = ITEMS.registerSimpleBlockItem(GALVANIZED_CASING);

    private static BlockBehaviour.Properties encased() {
        return BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).mapColor(MapColor.COLOR_LIGHT_BLUE).noOcclusion();
    }

    public static final DeferredBlock<GalvanizedEncasedShaftBlock> GALVANIZED_ENCASED_SHAFT = BLOCKS.registerBlock(
        "galvanized_encased_shaft", GalvanizedEncasedShaftBlock::new, encased());
    public static final DeferredItem<BlockItem> GALVANIZED_ENCASED_SHAFT_ITEM =
        ITEMS.registerSimpleBlockItem(GALVANIZED_ENCASED_SHAFT);

    public static final DeferredBlock<GalvanizedEncasedCogwheelBlock> GALVANIZED_ENCASED_COGWHEEL = BLOCKS.registerBlock(
        "galvanized_encased_cogwheel", p -> new GalvanizedEncasedCogwheelBlock(p, false), encased());
    public static final DeferredItem<BlockItem> GALVANIZED_ENCASED_COGWHEEL_ITEM =
        ITEMS.registerSimpleBlockItem(GALVANIZED_ENCASED_COGWHEEL);

    public static final DeferredBlock<GalvanizedEncasedCogwheelBlock> GALVANIZED_ENCASED_LARGE_COGWHEEL = BLOCKS.registerBlock(
        "galvanized_encased_large_cogwheel", p -> new GalvanizedEncasedCogwheelBlock(p, true), encased());
    public static final DeferredItem<BlockItem> GALVANIZED_ENCASED_LARGE_COGWHEEL_ITEM =
        ITEMS.registerSimpleBlockItem(GALVANIZED_ENCASED_LARGE_COGWHEEL);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<KineticBlockEntity>> GALVANIZED_ENCASED_SHAFT_BE =
        BLOCK_ENTITY_TYPES.register("galvanized_encased_shaft",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new KineticBlockEntity(GalvanizedCasing.GALVANIZED_ENCASED_SHAFT_BE.get(), pos, state),
                GALVANIZED_ENCASED_SHAFT.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SimpleKineticBlockEntity>> GALVANIZED_ENCASED_COGWHEEL_BE =
        BLOCK_ENTITY_TYPES.register("galvanized_encased_cogwheel",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new SimpleKineticBlockEntity(GalvanizedCasing.GALVANIZED_ENCASED_COGWHEEL_BE.get(), pos, state),
                GALVANIZED_ENCASED_COGWHEEL.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SimpleKineticBlockEntity>> GALVANIZED_ENCASED_LARGE_COGWHEEL_BE =
        BLOCK_ENTITY_TYPES.register("galvanized_encased_large_cogwheel",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new SimpleKineticBlockEntity(GalvanizedCasing.GALVANIZED_ENCASED_LARGE_COGWHEEL_BE.get(), pos, state),
                GALVANIZED_ENCASED_LARGE_COGWHEEL.get()).build(null));

    private GalvanizedCasing() {}

    /** Loading the class adds the blocks, items and block entity types to our registers. */
    public static void init() {}

    /** Common setup, inside {@code enqueueWork}: clicking the casing on a Shaft or Cogwheel encases it. */
    public static void commonSetup() {
        EncasingRegistry.addVariant(AllBlocks.SHAFT.get(), GALVANIZED_ENCASED_SHAFT.get());
        EncasingRegistry.addVariant(AllBlocks.COGWHEEL.get(), GALVANIZED_ENCASED_COGWHEEL.get());
        EncasingRegistry.addVariant(AllBlocks.LARGE_COGWHEEL.get(), GALVANIZED_ENCASED_LARGE_COGWHEEL.get());
    }

    public static void tabItems(List<ItemStack> items) {
        items.add(new ItemStack(GALVANIZED_CASING_ITEM.get()));
        items.add(new ItemStack(GALVANIZED_ENCASED_SHAFT_ITEM.get()));
        items.add(new ItemStack(GALVANIZED_ENCASED_COGWHEEL_ITEM.get()));
        items.add(new ItemStack(GALVANIZED_ENCASED_LARGE_COGWHEEL_ITEM.get()));
    }
}
