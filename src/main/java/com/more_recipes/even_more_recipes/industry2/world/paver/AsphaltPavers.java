package com.more_recipes.even_more_recipes.industry2.world.paver;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.industry.asphalt.Asphalts;
import com.simibubi.create.api.stress.BlockStressValues;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Registration of the Asphalt Paver and Rolled Asphalt (block, slab, stairs: speed factor 1.5, made by pressing Asphalt).
 * The road markings are Oil Works' ({@code road_marking_white / yellow}), not duplicated here.
 */
public final class AsphaltPavers {

    /** Walking speed factor of Rolled Asphalt (plain Asphalt is {@link Asphalts#SPEED_FACTOR}). */
    public static final float ROLLED_SPEED_FACTOR = 1.5f;

    public static final DeferredBlock<AsphaltPaverBlock> ASPHALT_PAVER = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "asphalt_paver", AsphaltPaverBlock::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(3.5f, 6f).sound(SoundType.METAL).noOcclusion());
    public static final DeferredItem<BlockItem> ASPHALT_PAVER_ITEM =
        CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(ASPHALT_PAVER);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AsphaltPaverBlockEntity>> ASPHALT_PAVER_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("asphalt_paver", () -> BlockEntityType.Builder.of(
            (pos, state) -> new AsphaltPaverBlockEntity(AsphaltPavers.ASPHALT_PAVER_BE.get(), pos, state),
            ASPHALT_PAVER.get()).build(null));

    private static BlockBehaviour.Properties rolled() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(2.5f, 7.0f).sound(SoundType.STONE)
            .requiresCorrectToolForDrops().speedFactor(ROLLED_SPEED_FACTOR);
    }

    public static final DeferredBlock<Block> ROLLED_ASPHALT = CreateEvenMoreRecipes.BLOCKS.registerBlock("rolled_asphalt", Block::new, rolled());
    public static final DeferredBlock<SlabBlock> ROLLED_ASPHALT_SLAB = CreateEvenMoreRecipes.BLOCKS.registerBlock("rolled_asphalt_slab",
        SlabBlock::new, rolled());
    public static final DeferredBlock<StairBlock> ROLLED_ASPHALT_STAIRS = CreateEvenMoreRecipes.BLOCKS.registerBlock("rolled_asphalt_stairs",
        props -> new StairBlock(ROLLED_ASPHALT.get().defaultBlockState(), props), rolled());
    public static final DeferredItem<BlockItem> ROLLED_ASPHALT_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(ROLLED_ASPHALT);
    public static final DeferredItem<BlockItem> ROLLED_ASPHALT_SLAB_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(ROLLED_ASPHALT_SLAB);
    public static final DeferredItem<BlockItem> ROLLED_ASPHALT_STAIRS_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(ROLLED_ASPHALT_STAIRS);

    /** The block the paver lays (and its item, the only thing its buffer takes). */
    public static final DeferredBlock<Block> ASPHALT = Asphalts.ASPHALT;
    public static final DeferredItem<BlockItem> ASPHALT_ITEM = Asphalts.ASPHALT_ITEM;

    private AsphaltPavers() {}

    public static void init() {}

    public static void commonSetup() {
        BlockStressValues.IMPACTS.register(ASPHALT_PAVER.get(), () -> AsphaltPaverBlockEntity.STRESS_IMPACT);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ASPHALT_PAVER_BE.get(), (be, side) -> be.inventory);
    }

    public static List<ItemStack> tabItems() {
        return List.of(ASPHALT_PAVER_ITEM.toStack(), ROLLED_ASPHALT_ITEM.toStack(), ROLLED_ASPHALT_SLAB_ITEM.toStack(),
            ROLLED_ASPHALT_STAIRS_ITEM.toStack());
    }
}
