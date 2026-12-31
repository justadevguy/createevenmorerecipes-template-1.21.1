package com.more_recipes.even_more_recipes.industry4.decor;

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
 * Carbon Steel Casing (with encased shaft/cogwheels) and Carbon Steel Industrial Decor (plating, grating, catwalk, bars,
 * door, lamp).
 */
public final class CarbonSteelDecor {

    /** The shared block set (casing, encased shaft/cogwheels, plating, grating, catwalk, bars, door, lamp), see {@link MetalDecorSet}. */
    private static final MetalDecorSet<CarbonSteelEncasedShaftBlock, CarbonSteelEncasedCogwheelBlock> SET = new MetalDecorSet<>(
        "carbon_steel", MapColor.COLOR_BLUE, 7.5f, 9.0f,
        CarbonSteelEncasedShaftBlock::new, CarbonSteelEncasedCogwheelBlock::new);

    public static final BlockSetType CARBON_STEEL_SET = SET.set;
    public static final DeferredBlock<CasingBlock> CARBON_STEEL_CASING = SET.casing;
    public static final DeferredBlock<CarbonSteelEncasedShaftBlock> CARBON_STEEL_ENCASED_SHAFT = SET.shaft;
    public static final DeferredBlock<CarbonSteelEncasedCogwheelBlock> CARBON_STEEL_ENCASED_COGWHEEL = SET.cogwheel;
    public static final DeferredBlock<CarbonSteelEncasedCogwheelBlock> CARBON_STEEL_ENCASED_LARGE_COGWHEEL = SET.largeCogwheel;
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<KineticBlockEntity>> CARBON_STEEL_ENCASED_SHAFT_BE = SET.shaftBe;
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SimpleKineticBlockEntity>> CARBON_STEEL_ENCASED_COGWHEEL_BE = SET.cogwheelBe;
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SimpleKineticBlockEntity>> CARBON_STEEL_ENCASED_LARGE_COGWHEEL_BE = SET.largeCogwheelBe;
    public static final DeferredBlock<Block> CARBON_STEEL_PLATING = SET.plating;
    public static final DeferredBlock<SlabBlock> CARBON_STEEL_PLATING_SLAB = SET.platingSlab;
    public static final DeferredBlock<StairBlock> CARBON_STEEL_PLATING_STAIRS = SET.platingStairs;
    public static final DeferredBlock<WallBlock> CARBON_STEEL_PLATING_WALL = SET.platingWall;
    public static final DeferredBlock<TransparentBlock> CARBON_STEEL_GRATING = SET.grating;
    public static final DeferredBlock<SteelCatwalkBlock> CARBON_STEEL_CATWALK = SET.catwalk;
    public static final DeferredBlock<StairBlock> CARBON_STEEL_CATWALK_STAIRS = SET.catwalkStairs;
    public static final DeferredBlock<IronBarsBlock> CARBON_STEEL_BARS = SET.bars;
    public static final DeferredBlock<DoorBlock> CARBON_STEEL_DOOR = SET.door;
    public static final DeferredItem<DoubleHighBlockItem> CARBON_STEEL_DOOR_ITEM = SET.doorItem;
    public static final DeferredBlock<Block> CARBON_STEEL_LAMP = SET.lamp;

    private CarbonSteelDecor() {}

    public static void init() {}

    public static void commonSetup() {
        SET.commonSetup();
    }

    public static List<ItemStack> tabItems() {
        return SET.tabItems();
    }
}
