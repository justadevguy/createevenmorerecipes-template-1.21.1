package com.more_recipes.even_more_recipes.fortified.decor;

import java.util.List;

import com.more_recipes.even_more_recipes.industry.decor.SteelCatwalkBlock;
import com.more_recipes.even_more_recipes.util.MetalDecorSet;
import com.simibubi.create.content.decoration.encasing.CasingBlock;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.simpleRelays.SimpleKineticBlockEntity;

import net.minecraft.world.item.DoubleHighBlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Fortified Casing (with encased shaft/cogwheels) and Fortified Industrial Decor (plating, grating, catwalk, bars,
 * door, lamp).
 */
public final class FortifiedDecor {

    /** The shared block set (casing, encased shaft/cogwheels, plating, grating, catwalk, bars, door, lamp), see {@link MetalDecorSet}. */
    private static final MetalDecorSet<FortifiedEncasedShaftBlock, FortifiedEncasedCogwheelBlock> SET = new MetalDecorSet<>(
        "fortified_steel", MapColor.WARPED_STEM, 6.5f, 8.0f,
        FortifiedEncasedShaftBlock::new, FortifiedEncasedCogwheelBlock::new);

    public static final BlockSetType FORTIFIED_SET = SET.set;
    public static final DeferredBlock<CasingBlock> FORTIFIED_CASING = SET.casing;
    public static final DeferredBlock<FortifiedEncasedShaftBlock> FORTIFIED_ENCASED_SHAFT = SET.shaft;
    public static final DeferredBlock<FortifiedEncasedCogwheelBlock> FORTIFIED_ENCASED_COGWHEEL = SET.cogwheel;
    public static final DeferredBlock<FortifiedEncasedCogwheelBlock> FORTIFIED_ENCASED_LARGE_COGWHEEL = SET.largeCogwheel;
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<KineticBlockEntity>> FORTIFIED_ENCASED_SHAFT_BE = SET.shaftBe;
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SimpleKineticBlockEntity>> FORTIFIED_ENCASED_COGWHEEL_BE = SET.cogwheelBe;
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SimpleKineticBlockEntity>> FORTIFIED_ENCASED_LARGE_COGWHEEL_BE = SET.largeCogwheelBe;
    public static final DeferredBlock<Block> FORTIFIED_PLATING = SET.plating;
    public static final DeferredBlock<SlabBlock> FORTIFIED_PLATING_SLAB = SET.platingSlab;
    public static final DeferredBlock<StairBlock> FORTIFIED_PLATING_STAIRS = SET.platingStairs;
    public static final DeferredBlock<WallBlock> FORTIFIED_PLATING_WALL = SET.platingWall;
    public static final DeferredBlock<TransparentBlock> FORTIFIED_GRATING = SET.grating;
    public static final DeferredBlock<SteelCatwalkBlock> FORTIFIED_CATWALK = SET.catwalk;
    public static final DeferredBlock<StairBlock> FORTIFIED_CATWALK_STAIRS = SET.catwalkStairs;
    public static final DeferredBlock<IronBarsBlock> FORTIFIED_BARS = SET.bars;
    public static final DeferredBlock<DoorBlock> FORTIFIED_DOOR = SET.door;
    public static final DeferredItem<DoubleHighBlockItem> FORTIFIED_DOOR_ITEM = SET.doorItem;
    public static final DeferredBlock<Block> FORTIFIED_LAMP = SET.lamp;

    private FortifiedDecor() {}

    public static void init() {}

    public static void commonSetup() {
        SET.commonSetup();
    }

    public static List<ItemStack> tabItems() {
        return SET.tabItems();
    }
}
