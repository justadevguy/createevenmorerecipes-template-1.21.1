package com.more_recipes.even_more_recipes.cryosteel.decor;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import com.more_recipes.even_more_recipes.industry.decor.SteelCatwalkBlock;
import com.more_recipes.even_more_recipes.util.MetalDecorSet;
import com.simibubi.create.content.decoration.encasing.CasingBlock;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.simpleRelays.SimpleKineticBlockEntity;

import net.minecraft.world.item.DoubleHighBlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Cryosteel Casing (with encased shaft/cogwheels) and Cryosteel Industrial Decor (plating, grating, catwalk, bars,
 * door, lamp), plus Frost Glass and its pane (Cryosteel chat 5).
 */
public final class CryosteelDecor {

    /** The shared block set (casing, encased shaft/cogwheels, plating, grating, catwalk, bars, door, lamp), see {@link MetalDecorSet}. */
    private static final MetalDecorSet<CryosteelEncasedShaftBlock, CryosteelEncasedCogwheelBlock> SET = new MetalDecorSet<>(
        "cryosteel", MapColor.ICE, 8.0f, 12.0f,
        CryosteelEncasedShaftBlock::new, CryosteelEncasedCogwheelBlock::new);

    public static final BlockSetType CRYOSTEEL_SET = SET.set;
    public static final DeferredBlock<CasingBlock> CRYOSTEEL_CASING = SET.casing;
    public static final DeferredBlock<CryosteelEncasedShaftBlock> CRYOSTEEL_ENCASED_SHAFT = SET.shaft;
    public static final DeferredBlock<CryosteelEncasedCogwheelBlock> CRYOSTEEL_ENCASED_COGWHEEL = SET.cogwheel;
    public static final DeferredBlock<CryosteelEncasedCogwheelBlock> CRYOSTEEL_ENCASED_LARGE_COGWHEEL = SET.largeCogwheel;
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<KineticBlockEntity>> CRYOSTEEL_ENCASED_SHAFT_BE = SET.shaftBe;
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SimpleKineticBlockEntity>> CRYOSTEEL_ENCASED_COGWHEEL_BE = SET.cogwheelBe;
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SimpleKineticBlockEntity>> CRYOSTEEL_ENCASED_LARGE_COGWHEEL_BE = SET.largeCogwheelBe;
    public static final DeferredBlock<Block> CRYOSTEEL_PLATING = SET.plating;
    public static final DeferredBlock<SlabBlock> CRYOSTEEL_PLATING_SLAB = SET.platingSlab;
    public static final DeferredBlock<StairBlock> CRYOSTEEL_PLATING_STAIRS = SET.platingStairs;
    public static final DeferredBlock<WallBlock> CRYOSTEEL_PLATING_WALL = SET.platingWall;
    public static final DeferredBlock<TransparentBlock> CRYOSTEEL_GRATING = SET.grating;
    public static final DeferredBlock<SteelCatwalkBlock> CRYOSTEEL_CATWALK = SET.catwalk;
    public static final DeferredBlock<StairBlock> CRYOSTEEL_CATWALK_STAIRS = SET.catwalkStairs;
    public static final DeferredBlock<IronBarsBlock> CRYOSTEEL_BARS = SET.bars;
    public static final DeferredBlock<DoorBlock> CRYOSTEEL_DOOR = SET.door;
    public static final DeferredItem<DoubleHighBlockItem> CRYOSTEEL_DOOR_ITEM = SET.doorItem;
    public static final DeferredBlock<Block> CRYOSTEEL_LAMP = SET.lamp;

    /** Frost Glass (a clear, ice-blue glass) and its pane: made from glass and Rime Dust, no metal in them. */
    public static final DeferredBlock<TransparentBlock> FROST_GLASS = CreateEvenMoreRecipes.BLOCKS.registerBlock("frost_glass", TransparentBlock::new, glass());
    public static final DeferredBlock<IronBarsBlock> FROST_GLASS_PANE = CreateEvenMoreRecipes.BLOCKS.registerBlock("frost_glass_pane", IronBarsBlock::new, glass());
    private static final DeferredItem<?> FROST_GLASS_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(FROST_GLASS);
    private static final DeferredItem<?> FROST_GLASS_PANE_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(FROST_GLASS_PANE);

    private static BlockBehaviour.Properties glass() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.ICE).strength(0.5f).sound(SoundType.GLASS).noOcclusion()
            .isValidSpawn((s, l, p, e) -> false).isRedstoneConductor((s, l, p) -> false).isSuffocating((s, l, p) -> false)
            .isViewBlocking((s, l, p) -> false);
    }

    private CryosteelDecor() {}

    public static void init() {}

    public static void commonSetup() {
        SET.commonSetup();
    }

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>(SET.tabItems());
        items.add(FROST_GLASS_ITEM.toStack());
        items.add(FROST_GLASS_PANE_ITEM.toStack());
        return items;
    }
}
