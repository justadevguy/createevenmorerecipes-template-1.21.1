package com.more_recipes.even_more_recipes.utility_alloys.materials;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Registers every utility metal ({@link UtilityMetal}), their full hardware part sets, and their storage blocks.
 */
public final class UtilityMetals {

    public record MetalSet(
        UtilityMetal metal,
        DeferredItem<Item> ingot,
        DeferredItem<Item> nugget,
        DeferredItem<Item> sheet,
        DeferredItem<Item> rod,
        DeferredItem<Item> gear,
        DeferredItem<Item> bolts,
        DeferredItem<Item> spring,
        DeferredItem<Item> wire,
        DeferredItem<Item> bushing,
        DeferredItem<Item> offcuts,
        DeferredBlock<Block> sheetBlock,
        DeferredItem<BlockItem> sheetBlockItem,
        DeferredBlock<Block> boltKeg,
        DeferredItem<BlockItem> boltKegItem,
        DeferredBlock<RotatedPillarBlock> rodBundle,
        DeferredItem<BlockItem> rodBundleItem,
        DeferredBlock<Block> gearCrate,
        DeferredItem<BlockItem> gearCrateItem,
        DeferredBlock<Block> springCrate,
        DeferredItem<BlockItem> springCrateItem,
        DeferredBlock<RotatedPillarBlock> wireSpool,
        DeferredItem<BlockItem> wireSpoolItem
    ) {}

    private static final Map<UtilityMetal, MetalSet> SETS = new EnumMap<>(UtilityMetal.class);
    private static final List<ItemStack> TAB_ITEMS = new ArrayList<>();

    static {
        BlockBehaviour.Properties woodProps = BlockBehaviour.Properties.of()
            .mapColor(MapColor.WOOD)
            .strength(2.0f)
            .sound(SoundType.WOOD);
        BlockBehaviour.Properties bundleProps = BlockBehaviour.Properties.of()
            .mapColor(MapColor.METAL)
            .strength(5.0f, 6.0f)
            .sound(SoundType.METAL)
            .requiresCorrectToolForDrops();

        for (UtilityMetal m : UtilityMetal.values()) {
            DeferredItem<Item> ingot = item(m.id + "_ingot");
            DeferredItem<Item> nugget = item(m.id + "_nugget");
            DeferredItem<Item> sheet = item(m.id + "_sheet");
            DeferredItem<Item> rod = item(m.id + "_rod");
            DeferredItem<Item> gear = item(m.id + "_gear");
            DeferredItem<Item> bolts = item(m.id + "_bolts");
            DeferredItem<Item> spring = item(m.id + "_spring");
            DeferredItem<Item> wire = item(m.id + "_wire");
            DeferredItem<Item> bushing = item(m.id + "_bushing");
            DeferredItem<Item> offcuts = item(m.id + "_offcuts");

            BlockBehaviour.Properties sheetBlockProps = BlockBehaviour.Properties.of()
                .mapColor(m.mapColor)
                .strength(m.hardness, m.resistance)
                .sound(SoundType.METAL)
                .requiresCorrectToolForDrops();
            DeferredBlock<Block> sheetBlock = CreateEvenMoreRecipes.BLOCKS.registerSimpleBlock(
                m.id + "_sheet_block", sheetBlockProps);
            DeferredItem<BlockItem> sheetBlockItem = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(sheetBlock);

            DeferredBlock<Block> boltKeg = CreateEvenMoreRecipes.BLOCKS.registerSimpleBlock(
                m.id + "_bolt_keg", woodProps);
            DeferredItem<BlockItem> boltKegItem = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(boltKeg);

            DeferredBlock<RotatedPillarBlock> rodBundle = CreateEvenMoreRecipes.BLOCKS.registerBlock(
                m.id + "_rod_bundle", RotatedPillarBlock::new, bundleProps);
            DeferredItem<BlockItem> rodBundleItem = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(rodBundle);

            DeferredBlock<Block> gearCrate = CreateEvenMoreRecipes.BLOCKS.registerSimpleBlock(
                m.id + "_gear_crate", woodProps);
            DeferredItem<BlockItem> gearCrateItem = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(gearCrate);

            DeferredBlock<Block> springCrate = CreateEvenMoreRecipes.BLOCKS.registerSimpleBlock(
                m.id + "_spring_crate", woodProps);
            DeferredItem<BlockItem> springCrateItem = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(springCrate);

            DeferredBlock<RotatedPillarBlock> wireSpool = CreateEvenMoreRecipes.BLOCKS.registerBlock(
                m.id + "_wire_spool", RotatedPillarBlock::new, woodProps);
            DeferredItem<BlockItem> wireSpoolItem = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(wireSpool);

            SETS.put(m, new MetalSet(
                m, ingot, nugget, sheet, rod, gear, bolts, spring, wire, bushing, offcuts,
                sheetBlock, sheetBlockItem,
                boltKeg, boltKegItem,
                rodBundle, rodBundleItem,
                gearCrate, gearCrateItem,
                springCrate, springCrateItem,
                wireSpool, wireSpoolItem
            ));
        }
    }

    private UtilityMetals() {}

    private static DeferredItem<Item> item(String id) {
        return CreateEvenMoreRecipes.ITEMS.registerSimpleItem(id);
    }

    public static void init() {}

    public static MetalSet get(UtilityMetal metal) {
        return SETS.get(metal);
    }

    public static Map<UtilityMetal, MetalSet> all() {
        return SETS;
    }

    public static List<ItemStack> tabItems() {
        if (TAB_ITEMS.isEmpty()) {
            for (UtilityMetal m : UtilityMetal.values()) {
                MetalSet s = SETS.get(m);
                TAB_ITEMS.add(s.ingot().toStack());
                TAB_ITEMS.add(s.nugget().toStack());
                TAB_ITEMS.add(s.sheet().toStack());
                TAB_ITEMS.add(s.sheetBlockItem().toStack());
                TAB_ITEMS.add(s.rod().toStack());
                TAB_ITEMS.add(s.gear().toStack());
                TAB_ITEMS.add(s.bolts().toStack());
                TAB_ITEMS.add(s.spring().toStack());
                TAB_ITEMS.add(s.wire().toStack());
                TAB_ITEMS.add(s.bushing().toStack());
                TAB_ITEMS.add(s.offcuts().toStack());
                TAB_ITEMS.add(s.boltKegItem().toStack());
                TAB_ITEMS.add(s.rodBundleItem().toStack());
                TAB_ITEMS.add(s.gearCrateItem().toStack());
                TAB_ITEMS.add(s.springCrateItem().toStack());
                TAB_ITEMS.add(s.wireSpoolItem().toStack());
            }
        }
        return TAB_ITEMS;
    }
}
