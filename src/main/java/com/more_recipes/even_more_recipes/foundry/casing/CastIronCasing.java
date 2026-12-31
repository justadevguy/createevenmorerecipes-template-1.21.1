package com.more_recipes.even_more_recipes.foundry.casing;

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
 * Foundry stage F9b: the Cast Iron Casing and its encased Shaft, Cogwheel and Large Cogwheel, a graphite copy of the
 * Kinetic tier's Steel Casing pattern (see {@code guide/systems/foundry.md}). Connected textures and renderers are in
 * {@code casing/client/CastIronCasingClient}.
 */
public final class CastIronCasing {

    private static final MetalCasingKit<CastIronEncasedShaftBlock, CastIronEncasedCogwheelBlock> KIT = new MetalCasingKit<>(
        "cast_iron", MapColor.COLOR_GRAY, CastIronEncasedShaftBlock::new, CastIronEncasedCogwheelBlock::new);

    public static final DeferredBlock<CasingBlock> CAST_IRON_CASING = KIT.casing;
    public static final DeferredBlock<CastIronEncasedShaftBlock> CAST_IRON_ENCASED_SHAFT = KIT.shaft;
    public static final DeferredBlock<CastIronEncasedCogwheelBlock> CAST_IRON_ENCASED_COGWHEEL = KIT.cogwheel;
    public static final DeferredBlock<CastIronEncasedCogwheelBlock> CAST_IRON_ENCASED_LARGE_COGWHEEL = KIT.largeCogwheel;

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<KineticBlockEntity>> CAST_IRON_ENCASED_SHAFT_BE =
        KIT.shaftBe;
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SimpleKineticBlockEntity>> CAST_IRON_ENCASED_COGWHEEL_BE =
        KIT.cogwheelBe;
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SimpleKineticBlockEntity>> CAST_IRON_ENCASED_LARGE_COGWHEEL_BE =
        KIT.largeCogwheelBe;

    private CastIronCasing() {}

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
