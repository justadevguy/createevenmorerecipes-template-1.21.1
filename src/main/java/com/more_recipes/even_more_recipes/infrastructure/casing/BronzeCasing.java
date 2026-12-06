package com.more_recipes.even_more_recipes.infrastructure.casing;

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
 * Infrastructure stage I1: the Bronze Casing and its encased Shaft, Cogwheel and Large Cogwheel, a bronze copy of the
 * Kinetic tier's Steel Casing pattern (see {@code guide/systems/infrastructure.md}). Connected textures and renderers are in
 * {@code casing/client/BronzeCasingClient}.
 */
public final class BronzeCasing {

    public static final DeferredBlock<CasingBlock> BRONZE_CASING = BLOCKS.registerBlock(
        "bronze_casing", CasingBlock::new,
        BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).mapColor(MapColor.COLOR_ORANGE));
    public static final DeferredItem<BlockItem> BRONZE_CASING_ITEM = ITEMS.registerSimpleBlockItem(BRONZE_CASING);

    private static BlockBehaviour.Properties encased() {
        return BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).mapColor(MapColor.COLOR_ORANGE).noOcclusion();
    }

    public static final DeferredBlock<BronzeEncasedShaftBlock> BRONZE_ENCASED_SHAFT = BLOCKS.registerBlock(
        "bronze_encased_shaft", BronzeEncasedShaftBlock::new, encased());
    public static final DeferredItem<BlockItem> BRONZE_ENCASED_SHAFT_ITEM =
        ITEMS.registerSimpleBlockItem(BRONZE_ENCASED_SHAFT);

    public static final DeferredBlock<BronzeEncasedCogwheelBlock> BRONZE_ENCASED_COGWHEEL = BLOCKS.registerBlock(
        "bronze_encased_cogwheel", p -> new BronzeEncasedCogwheelBlock(p, false), encased());
    public static final DeferredItem<BlockItem> BRONZE_ENCASED_COGWHEEL_ITEM =
        ITEMS.registerSimpleBlockItem(BRONZE_ENCASED_COGWHEEL);

    public static final DeferredBlock<BronzeEncasedCogwheelBlock> BRONZE_ENCASED_LARGE_COGWHEEL = BLOCKS.registerBlock(
        "bronze_encased_large_cogwheel", p -> new BronzeEncasedCogwheelBlock(p, true), encased());
    public static final DeferredItem<BlockItem> BRONZE_ENCASED_LARGE_COGWHEEL_ITEM =
        ITEMS.registerSimpleBlockItem(BRONZE_ENCASED_LARGE_COGWHEEL);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<KineticBlockEntity>> BRONZE_ENCASED_SHAFT_BE =
        BLOCK_ENTITY_TYPES.register("bronze_encased_shaft",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new KineticBlockEntity(BronzeCasing.BRONZE_ENCASED_SHAFT_BE.get(), pos, state),
                BRONZE_ENCASED_SHAFT.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SimpleKineticBlockEntity>> BRONZE_ENCASED_COGWHEEL_BE =
        BLOCK_ENTITY_TYPES.register("bronze_encased_cogwheel",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new SimpleKineticBlockEntity(BronzeCasing.BRONZE_ENCASED_COGWHEEL_BE.get(), pos, state),
                BRONZE_ENCASED_COGWHEEL.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SimpleKineticBlockEntity>> BRONZE_ENCASED_LARGE_COGWHEEL_BE =
        BLOCK_ENTITY_TYPES.register("bronze_encased_large_cogwheel",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new SimpleKineticBlockEntity(BronzeCasing.BRONZE_ENCASED_LARGE_COGWHEEL_BE.get(), pos, state),
                BRONZE_ENCASED_LARGE_COGWHEEL.get()).build(null));

    private BronzeCasing() {}

    /** Loading the class adds the blocks, items and block entity types to our registers. */
    public static void init() {}

    /**
     * Common setup, inside {@code enqueueWork}: clicking the casing on a Shaft or Cogwheel encases it. Like the
     * Steel ones, the encased blocks have no stress impact of their own (Create registers none for its own).
     */
    public static void commonSetup() {
        EncasingRegistry.addVariant(AllBlocks.SHAFT.get(), BRONZE_ENCASED_SHAFT.get());
        EncasingRegistry.addVariant(AllBlocks.COGWHEEL.get(), BRONZE_ENCASED_COGWHEEL.get());
        EncasingRegistry.addVariant(AllBlocks.LARGE_COGWHEEL.get(), BRONZE_ENCASED_LARGE_COGWHEEL.get());
    }

    public static void tabItems(List<ItemStack> items) {
        items.add(new ItemStack(BRONZE_CASING_ITEM.get()));
        items.add(new ItemStack(BRONZE_ENCASED_SHAFT_ITEM.get()));
        items.add(new ItemStack(BRONZE_ENCASED_COGWHEEL_ITEM.get()));
        items.add(new ItemStack(BRONZE_ENCASED_LARGE_COGWHEEL_ITEM.get()));
    }
}
