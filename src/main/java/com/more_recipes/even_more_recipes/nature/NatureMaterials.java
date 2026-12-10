package com.more_recipes.even_more_recipes.nature;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Nature stage 3: plant materials. Sawdust (Sawmill), Plant Fibre (milling reeds and vines), Wood Pulp (mixed from either),
 * Bioplastic Sheet (pulp and Glycerin), and two blocks: Particle Board (Sawdust and Plant Oil) and Bioplastic Block.
 * None of them is metal and none turns back into a lower step.
 */
public final class NatureMaterials {

    public static final DeferredItem<Item> SAWDUST = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("sawdust");
    public static final DeferredItem<Item> PLANT_FIBRE = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("plant_fibre");
    public static final DeferredItem<Item> WOOD_PULP = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("wood_pulp");
    public static final DeferredItem<Item> BIOPLASTIC_SHEET = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("bioplastic_sheet");

    public static final DeferredBlock<Block> PARTICLE_BOARD = CreateEvenMoreRecipes.BLOCKS.registerSimpleBlock("particle_board",
        BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS).mapColor(MapColor.SAND).strength(1.5f, 3f));
    public static final DeferredItem<BlockItem> PARTICLE_BOARD_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(PARTICLE_BOARD);
    public static final DeferredBlock<Block> BIOPLASTIC_BLOCK = CreateEvenMoreRecipes.BLOCKS.registerSimpleBlock("bioplastic_block",
        BlockBehaviour.Properties.ofFullCopy(Blocks.WHITE_CONCRETE).mapColor(MapColor.COLOR_LIGHT_GREEN).sound(SoundType.COPPER).strength(2f, 4f));
    public static final DeferredItem<BlockItem> BIOPLASTIC_BLOCK_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(BIOPLASTIC_BLOCK);

    private NatureMaterials() {}

    public static void init() {}

    public static List<ItemStack> tabItems() {
        return List.of(SAWDUST.toStack(), PLANT_FIBRE.toStack(), WOOD_PULP.toStack(), BIOPLASTIC_SHEET.toStack(),
            PARTICLE_BOARD_ITEM.toStack(), BIOPLASTIC_BLOCK_ITEM.toStack());
    }
}
