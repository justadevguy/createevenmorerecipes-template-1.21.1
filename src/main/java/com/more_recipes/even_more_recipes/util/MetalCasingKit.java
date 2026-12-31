package com.more_recipes.even_more_recipes.util;

import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Function;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.decoration.encasing.CasingBlock;
import com.simibubi.create.content.decoration.encasing.EncasingRegistry;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.simpleRelays.SimpleKineticBlockEntity;
import com.simibubi.create.content.kinetics.simpleRelays.encased.EncasedCogwheelBlock;
import com.simibubi.create.content.kinetics.simpleRelays.encased.EncasedShaftBlock;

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
 * A metal casing with its encased shaft, cogwheel and large cogwheel (an iron-block copy, no decor: for the full set see
 * {@link MetalDecorSet}). A metal's {@code ...Casing} class creates one kit (its id, map colour and its own encased
 * block classes) and exposes the fields under its own constant names. Registration order: casing, shaft, cogwheel, large
 * cogwheel (each block then its item), then the three block entity types.
 */
public final class MetalCasingKit<S extends EncasedShaftBlock, C extends EncasedCogwheelBlock> {

    public final DeferredBlock<CasingBlock> casing;
    public final DeferredBlock<S> shaft;
    public final DeferredBlock<C> cogwheel;
    public final DeferredBlock<C> largeCogwheel;
    public final DeferredHolder<BlockEntityType<?>, BlockEntityType<KineticBlockEntity>> shaftBe;
    public final DeferredHolder<BlockEntityType<?>, BlockEntityType<SimpleKineticBlockEntity>> cogwheelBe;
    public final DeferredHolder<BlockEntityType<?>, BlockEntityType<SimpleKineticBlockEntity>> largeCogwheelBe;

    private final DeferredItem<BlockItem> casingItem;
    private final DeferredItem<BlockItem> shaftItem;
    private final DeferredItem<BlockItem> cogwheelItem;
    private final DeferredItem<BlockItem> largeCogwheelItem;

    /**
     * @param id              registry prefix, e.g. {@code cast_iron} (blocks are {@code <id>_casing}, {@code <id>_encased_shaft}, ...)
     * @param shaftFactory    the metal's own encased shaft block class
     * @param cogwheelFactory the metal's own encased cogwheel class, called with {@code large}
     */
    public MetalCasingKit(String id, MapColor color,
                          Function<BlockBehaviour.Properties, S> shaftFactory,
                          BiFunction<BlockBehaviour.Properties, Boolean, C> cogwheelFactory) {
        BlockBehaviour.Properties base = BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).mapColor(color);
        casing = CreateEvenMoreRecipes.BLOCKS.registerBlock(id + "_casing", CasingBlock::new, base);
        casingItem = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(casing);

        shaft = CreateEvenMoreRecipes.BLOCKS.registerBlock(id + "_encased_shaft", shaftFactory, encased(color));
        shaftItem = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(shaft);
        cogwheel = CreateEvenMoreRecipes.BLOCKS.registerBlock(
            id + "_encased_cogwheel", p -> cogwheelFactory.apply(p, false), encased(color));
        cogwheelItem = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(cogwheel);
        largeCogwheel = CreateEvenMoreRecipes.BLOCKS.registerBlock(
            id + "_encased_large_cogwheel", p -> cogwheelFactory.apply(p, true), encased(color));
        largeCogwheelItem = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(largeCogwheel);

        shaftBe = MetalDecorSet.beType(id + "_encased_shaft", shaft, KineticBlockEntity::new);
        cogwheelBe = MetalDecorSet.beType(id + "_encased_cogwheel", cogwheel, SimpleKineticBlockEntity::new);
        largeCogwheelBe = MetalDecorSet.beType(id + "_encased_large_cogwheel", largeCogwheel, SimpleKineticBlockEntity::new);
    }

    private static BlockBehaviour.Properties encased(MapColor color) {
        return BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).mapColor(color).noOcclusion();
    }

    /** Common setup, inside {@code enqueueWork}: clicking the casing on a Shaft or Cogwheel encases it. */
    public void commonSetup() {
        EncasingRegistry.addVariant(AllBlocks.SHAFT.get(), shaft.get());
        EncasingRegistry.addVariant(AllBlocks.COGWHEEL.get(), cogwheel.get());
        EncasingRegistry.addVariant(AllBlocks.LARGE_COGWHEEL.get(), largeCogwheel.get());
    }

    /** Creative-tab items: casing, shaft, cogwheel, large cogwheel. */
    public void tabItems(List<ItemStack> items) {
        items.add(new ItemStack(casingItem.get()));
        items.add(new ItemStack(shaftItem.get()));
        items.add(new ItemStack(cogwheelItem.get()));
        items.add(new ItemStack(largeCogwheelItem.get()));
    }
}
