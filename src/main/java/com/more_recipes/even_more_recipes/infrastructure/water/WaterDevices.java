package com.more_recipes.even_more_recipes.infrastructure.water;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/** Infrastructure stage I3: Faucet, Sprinkler, Steel Sprinkler, Fire Hydrant (see {@code guide/systems/infrastructure.md}). */
public final class WaterDevices {

    private static BlockBehaviour.Properties metal(MapColor color, SoundType sound) {
        return BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).mapColor(color).sound(sound)
            .strength(1.5f, 6.0f).noOcclusion();
    }

    public static final DeferredBlock<FaucetBlock> FAUCET = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "faucet", FaucetBlock::new, metal(MapColor.COLOR_ORANGE, SoundType.COPPER));
    public static final DeferredBlock<SprinklerBlock> SPRINKLER = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "sprinkler", p -> new SprinklerBlock(p, SprinklerTier.BRONZE, () -> WaterDevices.SPRINKLER_BE.get()),
        metal(MapColor.COLOR_ORANGE, SoundType.COPPER));
    public static final DeferredBlock<SprinklerBlock> STEEL_SPRINKLER = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "steel_sprinkler", p -> new SprinklerBlock(p, SprinklerTier.STEEL, () -> WaterDevices.STEEL_SPRINKLER_BE.get()),
        metal(MapColor.COLOR_GRAY, SoundType.NETHERITE_BLOCK));
    public static final DeferredBlock<FireHydrantBlock> FIRE_HYDRANT = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "fire_hydrant", FireHydrantBlock::new, metal(MapColor.COLOR_RED, SoundType.NETHERITE_BLOCK).strength(2.0f, 8.0f));

    public static final DeferredItem<BlockItem> FAUCET_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(FAUCET);
    public static final DeferredItem<BlockItem> SPRINKLER_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(SPRINKLER);
    public static final DeferredItem<BlockItem> STEEL_SPRINKLER_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(STEEL_SPRINKLER);
    public static final DeferredItem<BlockItem> FIRE_HYDRANT_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(FIRE_HYDRANT);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FaucetBlockEntity>> FAUCET_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("faucet", () -> BlockEntityType.Builder.of(
            (pos, state) -> new FaucetBlockEntity(WaterDevices.FAUCET_BE.get(), pos, state), FAUCET.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SprinklerBlockEntity>> SPRINKLER_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("sprinkler", () -> BlockEntityType.Builder.of(
            (pos, state) -> new SprinklerBlockEntity(WaterDevices.SPRINKLER_BE.get(), pos, state), SPRINKLER.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SprinklerBlockEntity>> STEEL_SPRINKLER_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("steel_sprinkler", () -> BlockEntityType.Builder.of(
            (pos, state) -> new SprinklerBlockEntity(WaterDevices.STEEL_SPRINKLER_BE.get(), pos, state), STEEL_SPRINKLER.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FireHydrantBlockEntity>> FIRE_HYDRANT_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("fire_hydrant", () -> BlockEntityType.Builder.of(
            (pos, state) -> new FireHydrantBlockEntity(WaterDevices.FIRE_HYDRANT_BE.get(), pos, state), FIRE_HYDRANT.get()).build(null));

    private WaterDevices() {}

    /** Loading the class adds the blocks, items and block entity types to our registers. */
    public static void init() {}

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, SPRINKLER_BE.get(), (be, side) -> be.fluidHandler());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, STEEL_SPRINKLER_BE.get(), (be, side) -> be.fluidHandler());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, FIRE_HYDRANT_BE.get(), (be, side) -> be.fluidHandlerOn(side));
    }

    public static void tabItems(List<ItemStack> items) {
        items.add(FAUCET_ITEM.toStack());
        items.add(SPRINKLER_ITEM.toStack());
        items.add(STEEL_SPRINKLER_ITEM.toStack());
        items.add(FIRE_HYDRANT_ITEM.toStack());
    }
}
