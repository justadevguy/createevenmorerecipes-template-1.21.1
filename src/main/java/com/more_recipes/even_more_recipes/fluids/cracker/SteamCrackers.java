package com.more_recipes.even_more_recipes.fluids.cracker;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.fluids.steelb.ChemBlock;

import com.more_recipes.even_more_recipes.util.BlockKit;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/** Holder of the Steam Cracker (S4). Recipe type: {@code ChemRecipe.Kind.STEAM_CRACKING}. */
public final class SteamCrackers {

    public static final DeferredBlock<ChemBlock<SteamCrackerBlockEntity>> CRACKER =
        CreateEvenMoreRecipes.BLOCKS.registerBlock("steam_cracker",
            props -> new ChemBlock<>(props, SteamCrackerBlockEntity.class, () -> SteamCrackers.BE.get()),
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(4f, 8f).sound(SoundType.NETHERITE_BLOCK).noOcclusion());
    public static final DeferredItem<BlockItem> ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(CRACKER);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SteamCrackerBlockEntity>> BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("steam_cracker", () -> BlockEntityType.Builder.of(
            (pos, state) -> new SteamCrackerBlockEntity(SteamCrackers.BE.get(), pos, state, false), CRACKER.get()).build(null));

    public static final BlockKit<ChemBlock<SteamCrackerBlockEntity>, SteamCrackerBlockEntity> COMPRESSED =
        BlockKit.block("compressed_steam_cracker",
                props -> new ChemBlock<>(props, SteamCrackerBlockEntity.class, () -> SteamCrackers.COMPRESSED.type()),
                BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(4f, 8f).sound(SoundType.NETHERITE_BLOCK).noOcclusion())
            .<SteamCrackerBlockEntity>entity((type, pos, state) -> new SteamCrackerBlockEntity(type, pos, state, true))
            .items(be -> be.core().itemHandler).fluids(be -> be.core().fluidHandler);

    private SteamCrackers() {}

    /** Mod constructor: loading the class registers everything. */
    public static void init() {}

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, BE.get(), (be, side) -> be.core().fluidHandler);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, BE.get(), (be, side) -> be.core().itemHandler);
    }

    public static List<ItemStack> tabItems() {
        return List.of(ITEM.toStack(), COMPRESSED.stack());
    }
}
