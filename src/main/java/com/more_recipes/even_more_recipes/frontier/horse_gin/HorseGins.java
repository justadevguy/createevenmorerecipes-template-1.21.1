package com.more_recipes.even_more_recipes.frontier.horse_gin;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.frontier.FrontierTier;
import com.simibubi.create.api.stress.BlockStressValues;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/** FR5: registration of the Horse Gin (an animal-powered generator). */
public final class HorseGins {

    public static final DeferredBlock<HorseGinBlock> HORSE_GIN = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "horse_gin", props -> new HorseGinBlock(props, FrontierTier.BASE),
        BlockBehaviour.Properties.ofFullCopy(Blocks.SPRUCE_PLANKS).mapColor(MapColor.WOOD).noOcclusion());
    public static final DeferredItem<BlockItem> HORSE_GIN_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(HORSE_GIN);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<HorseGinBlockEntity>> HORSE_GIN_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("horse_gin",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new HorseGinBlockEntity(HorseGins.HORSE_GIN_BE.get(), pos, state, FrontierTier.BASE),
                HORSE_GIN.get()).build(null));

    public static final DeferredBlock<HorseGinBlock> CALLOY_HORSE_GIN = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "calloy_horse_gin", props -> new HorseGinBlock(props, FrontierTier.CALLOY),
        BlockBehaviour.Properties.ofFullCopy(Blocks.SPRUCE_PLANKS).mapColor(MapColor.COLOR_GRAY).noOcclusion());
    public static final DeferredItem<BlockItem> CALLOY_HORSE_GIN_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(CALLOY_HORSE_GIN);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<HorseGinBlockEntity>> CALLOY_HORSE_GIN_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("calloy_horse_gin",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new HorseGinBlockEntity(HorseGins.CALLOY_HORSE_GIN_BE.get(), pos, state, FrontierTier.CALLOY),
                CALLOY_HORSE_GIN.get()).build(null));

    public static final DeferredBlock<HorseGinBlock> COMPRESSED_HORSE_GIN = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "compressed_horse_gin", props -> new HorseGinBlock(props, FrontierTier.COMPRESSED),
        BlockBehaviour.Properties.ofFullCopy(Blocks.SPRUCE_PLANKS).mapColor(MapColor.COLOR_BROWN).noOcclusion());
    public static final DeferredItem<BlockItem> COMPRESSED_HORSE_GIN_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(COMPRESSED_HORSE_GIN);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<HorseGinBlockEntity>> COMPRESSED_HORSE_GIN_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("compressed_horse_gin",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new HorseGinBlockEntity(HorseGins.COMPRESSED_HORSE_GIN_BE.get(), pos, state, FrontierTier.COMPRESSED),
                COMPRESSED_HORSE_GIN.get()).build(null));

    private HorseGins() {}

    /** Called from {@code Frontier.init()}: loading the class registers everything above. */
    public static void init() {}

    /** In {@code commonSetup}'s {@code enqueueWork}: the medium size class's capacity per RPM, and the RPM (for tooltips). */
    public static void commonSetup() {
        BlockStressValues.CAPACITIES.register(HORSE_GIN.get(), () -> (double) HorseGinBlockEntity.CAPACITY[2]);
        BlockStressValues.RPM.register(HORSE_GIN.get(), new BlockStressValues.GeneratedRpm(HorseGinBlockEntity.RPM, true));
        BlockStressValues.CAPACITIES.register(CALLOY_HORSE_GIN.get(), () -> HorseGinBlockEntity.CAPACITY[2] * 1.5);
        BlockStressValues.RPM.register(CALLOY_HORSE_GIN.get(), new BlockStressValues.GeneratedRpm(HorseGinBlockEntity.RPM + 4, true));
        BlockStressValues.CAPACITIES.register(COMPRESSED_HORSE_GIN.get(), () -> HorseGinBlockEntity.CAPACITY[2] * 2.5);
        BlockStressValues.RPM.register(COMPRESSED_HORSE_GIN.get(), new BlockStressValues.GeneratedRpm(HorseGinBlockEntity.RPM + 8, true));
    }

    public static List<ItemStack> tabItems() {
        return List.of(HORSE_GIN_ITEM.toStack(), CALLOY_HORSE_GIN_ITEM.toStack(), COMPRESSED_HORSE_GIN_ITEM.toStack());
    }
}
