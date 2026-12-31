package com.more_recipes.even_more_recipes.frontier.calloy;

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
 * Frontier FR22: Calloy Casing and its encased Shaft, Cogwheel and Large Cogwheel.
 */
public final class CalloyCasing {

    private static final MetalCasingKit<CalloyEncasedShaftBlock, CalloyEncasedCogwheelBlock> KIT = new MetalCasingKit<>(
        "calloy", MapColor.COLOR_GRAY, CalloyEncasedShaftBlock::new, CalloyEncasedCogwheelBlock::new);

    public static final DeferredBlock<CasingBlock> CALLOY_CASING = KIT.casing;
    public static final DeferredBlock<CalloyEncasedShaftBlock> CALLOY_ENCASED_SHAFT = KIT.shaft;
    public static final DeferredBlock<CalloyEncasedCogwheelBlock> CALLOY_ENCASED_COGWHEEL = KIT.cogwheel;
    public static final DeferredBlock<CalloyEncasedCogwheelBlock> CALLOY_ENCASED_LARGE_COGWHEEL = KIT.largeCogwheel;

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<KineticBlockEntity>> CALLOY_ENCASED_SHAFT_BE =
        KIT.shaftBe;
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SimpleKineticBlockEntity>> CALLOY_ENCASED_COGWHEEL_BE =
        KIT.cogwheelBe;
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SimpleKineticBlockEntity>> CALLOY_ENCASED_LARGE_COGWHEEL_BE =
        KIT.largeCogwheelBe;

    private CalloyCasing() {}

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
