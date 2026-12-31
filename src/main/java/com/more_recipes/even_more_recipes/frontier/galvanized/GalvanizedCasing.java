package com.more_recipes.even_more_recipes.frontier.galvanized;

import java.util.List;

import com.more_recipes.even_more_recipes.util.MetalCasingKit;
import com.simibubi.create.content.decoration.encasing.CasingBlock;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.simpleRelays.SimpleKineticBlockEntity;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;

/**
 * Frontier FR11: the Galvanized Casing and its encased Shaft, Cogwheel and Large Cogwheel, a copy of the Foundry's Cast
 * Iron Casing pattern (see {@code guide/systems/frontier.md}). Connected textures and renderers are in
 * {@code galvanized/client/GalvanizedCasingClient}.
 */
public final class GalvanizedCasing {

    private static final MetalCasingKit<GalvanizedEncasedShaftBlock, GalvanizedEncasedCogwheelBlock> KIT = new MetalCasingKit<>(
        "galvanized", MapColor.COLOR_LIGHT_BLUE, GalvanizedEncasedShaftBlock::new, GalvanizedEncasedCogwheelBlock::new);

    public static final DeferredBlock<CasingBlock> GALVANIZED_CASING = KIT.casing;
    public static final DeferredBlock<GalvanizedEncasedShaftBlock> GALVANIZED_ENCASED_SHAFT = KIT.shaft;
    public static final DeferredBlock<GalvanizedEncasedCogwheelBlock> GALVANIZED_ENCASED_COGWHEEL = KIT.cogwheel;
    public static final DeferredBlock<GalvanizedEncasedCogwheelBlock> GALVANIZED_ENCASED_LARGE_COGWHEEL = KIT.largeCogwheel;

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<KineticBlockEntity>> GALVANIZED_ENCASED_SHAFT_BE =
        KIT.shaftBe;
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SimpleKineticBlockEntity>> GALVANIZED_ENCASED_COGWHEEL_BE =
        KIT.cogwheelBe;
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SimpleKineticBlockEntity>> GALVANIZED_ENCASED_LARGE_COGWHEEL_BE =
        KIT.largeCogwheelBe;

    private GalvanizedCasing() {}

    /** Loading the class adds the blocks, items and block entity types to our registers. */
    public static void init() {}

    /** Common setup, inside {@code enqueueWork}: clicking the casing on a Shaft or Cogwheel encases it (no stress impact of their own). */
    public static void commonSetup() {
        KIT.commonSetup();
    }

    public static void tabItems(List<ItemStack> items) {
        KIT.tabItems(items);
    }
}
