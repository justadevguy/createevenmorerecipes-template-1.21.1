package com.more_recipes.even_more_recipes.workshop.soil;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.util.BlockKit;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

/** Sifting Industry chat 8: the Worm Bin and the graded soils (worms, leaf mould and the Soil Grader come from tables). */
public final class SoilLife {

    public static final TagKey<Item> WORMS = TagKey.create(Registries.ITEM,
        ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "worms"));

    public static final BlockKit<WormBinBlock, WormBinBlockEntity> WORM_BIN = BlockKit.block("worm_bin",
            WormBinBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(2f).sound(SoundType.WOOD)
                .noOcclusion())
        .<WormBinBlockEntity>entity(WormBinBlockEntity::new).items(bin -> bin.automation).tab();

    public static final DeferredBlock<GradedSoilBlock> GRADED_LOAM = soil("graded_loam", 0.35f);
    public static final DeferredBlock<GradedSoilBlock> BLACK_EARTH = soil("black_earth", 0.8f);
    public static final DeferredItem<BlockItem> GRADED_LOAM_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(GRADED_LOAM);
    public static final DeferredItem<BlockItem> BLACK_EARTH_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(BLACK_EARTH);

    private SoilLife() {}

    private static DeferredBlock<GradedSoilBlock> soil(String id, float chance) {
        return CreateEvenMoreRecipes.BLOCKS.registerBlock(id, properties -> new GradedSoilBlock(properties, chance),
            BlockBehaviour.Properties.ofFullCopy(Blocks.DIRT).mapColor(MapColor.TERRACOTTA_BROWN));
    }

    public static void init() {}

    public static List<ItemStack> tabItems() {
        return List.of(GRADED_LOAM_ITEM.toStack(), BLACK_EARTH_ITEM.toStack());
    }
}
