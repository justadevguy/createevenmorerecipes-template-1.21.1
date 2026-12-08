package com.more_recipes.even_more_recipes.fluids.decor;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Fluid Expansion F11c: Plastic Blocks and Panels in the 16 dye colours, Bakelite Tiles, and the Salt decor (Salt Block,
 * Salt Bricks with slab / stairs / wall, Salt Lamp). Ids mirror {@code tools/fluids/gen_plastic.py} and
 * {@code tools/fluids/gen_salt_decor.py}, which write every asset, tag and recipe.
 */
public final class PlasticSaltDecor {

    private static final List<DeferredItem<? extends Item>> TAB = new ArrayList<>();

    private static <B extends Block> DeferredBlock<B> reg(String id, Function<BlockBehaviour.Properties, B> factory,
                                                          BlockBehaviour.Properties properties) {
        DeferredBlock<B> block = CreateEvenMoreRecipes.BLOCKS.registerBlock(id, factory, properties);
        TAB.add(CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(block));
        return block;
    }

    private static BlockBehaviour.Properties plastic(DyeColor colour) {
        return BlockBehaviour.Properties.of().mapColor(colour.getMapColor()).strength(1.0f, 3.0f).sound(SoundType.STONE);
    }

    private static BlockBehaviour.Properties salt() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.SNOW).strength(1.0f, 2.0f).sound(SoundType.CALCITE);
    }

    public static final List<DeferredBlock<Block>> PLASTIC_BLOCKS = new ArrayList<>();
    public static final List<DeferredBlock<PlasticPanelBlock>> PLASTIC_PANELS = new ArrayList<>();

    static {
        for (DyeColor colour : DyeColor.values()) {
            PLASTIC_BLOCKS.add(reg(colour.getName() + "_plastic_block", Block::new, plastic(colour)));
        }
        for (DyeColor colour : DyeColor.values()) {
            PLASTIC_PANELS.add(reg(colour.getName() + "_plastic_panel", PlasticPanelBlock::new, plastic(colour).noOcclusion()));
        }
    }

    public static final DeferredBlock<Block> BAKELITE_TILES = reg("bakelite_tiles", Block::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BROWN).strength(1.5f, 4.0f).sound(SoundType.STONE));

    public static final DeferredBlock<Block> SALT_BLOCK = reg("salt_block", Block::new, salt());
    public static final DeferredBlock<Block> SALT_BRICKS = reg("salt_bricks", Block::new, salt());
    public static final DeferredBlock<SlabBlock> SALT_BRICK_SLAB = reg("salt_brick_slab", SlabBlock::new, salt());
    public static final DeferredBlock<StairBlock> SALT_BRICK_STAIRS = reg("salt_brick_stairs",
        p -> new StairBlock(SALT_BRICKS.get().defaultBlockState(), p), salt());
    public static final DeferredBlock<WallBlock> SALT_BRICK_WALL = reg("salt_brick_wall", WallBlock::new, salt());
    public static final DeferredBlock<SaltLampBlock> SALT_LAMP = reg("salt_lamp", SaltLampBlock::new,
        salt().noOcclusion().lightLevel(state -> 12));

    private PlasticSaltDecor() {}

    /** Forces class loading, so the registrations above run during the mod constructor. */
    public static void init() {}

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        for (DeferredItem<? extends Item> item : TAB)
            items.add(item.toStack());
        return items;
    }
}
