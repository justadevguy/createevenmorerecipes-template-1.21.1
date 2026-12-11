package com.more_recipes.even_more_recipes.ironworks.tiers;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.simibubi.create.api.stress.BlockStressValues;
import com.simibubi.create.foundation.item.ItemDescription;
import com.simibubi.create.foundation.item.TooltipModifier;

import net.createmod.catnip.lang.FontHelper.Palette;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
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

/**
 * Registration for Iron Works I10 Tier gaps: Compressed Glass Tank Furnace and Compressed Concrete Mixer.
 */
public final class IronWorksTiers {

    private IronWorksTiers() {}

    public static final DeferredBlock<CompressedGlassTankFurnaceBlock> COMPRESSED_GLASS_TANK_FURNACE =
        CreateEvenMoreRecipes.BLOCKS.register("compressed_glass_tank_furnace",
            () -> new CompressedGlassTankFurnaceBlock(BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .strength(5.0f, 12.0f)
                .sound(SoundType.METAL)
                .requiresCorrectToolForDrops()
                .noOcclusion()));

    public static final DeferredItem<BlockItem> COMPRESSED_GLASS_TANK_FURNACE_ITEM =
        CreateEvenMoreRecipes.ITEMS.register("compressed_glass_tank_furnace",
            () -> new BlockItem(COMPRESSED_GLASS_TANK_FURNACE.get(), new Item.Properties()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CompressedGlassTankFurnaceBlockEntity>> COMPRESSED_GLASS_TANK_FURNACE_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("compressed_glass_tank_furnace",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new CompressedGlassTankFurnaceBlockEntity(
                    IronWorksTiers.COMPRESSED_GLASS_TANK_FURNACE_BE.get(), pos, state),
                COMPRESSED_GLASS_TANK_FURNACE.get()).build(null));

    public static final DeferredBlock<CompressedConcreteMixerBlock> COMPRESSED_CONCRETE_MIXER =
        CreateEvenMoreRecipes.BLOCKS.register("compressed_concrete_mixer",
            () -> new CompressedConcreteMixerBlock(BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .strength(5.0f, 12.0f)
                .sound(SoundType.METAL)
                .requiresCorrectToolForDrops()
                .noOcclusion()));

    public static final DeferredItem<BlockItem> COMPRESSED_CONCRETE_MIXER_ITEM =
        CreateEvenMoreRecipes.ITEMS.register("compressed_concrete_mixer",
            () -> new BlockItem(COMPRESSED_CONCRETE_MIXER.get(), new Item.Properties()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CompressedConcreteMixerBlockEntity>> COMPRESSED_CONCRETE_MIXER_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("compressed_concrete_mixer",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new CompressedConcreteMixerBlockEntity(
                    IronWorksTiers.COMPRESSED_CONCRETE_MIXER_BE.get(), pos, state),
                COMPRESSED_CONCRETE_MIXER.get()).build(null));

    public static void init() {
        // Class-loading triggers static DeferredRegister registrations
    }

    public static void commonSetup() {
        BlockStressValues.IMPACTS.register(COMPRESSED_CONCRETE_MIXER.get(),
            () -> CompressedConcreteMixerBlockEntity.STRESS_IMPACT);
        TooltipModifier.REGISTRY.register(COMPRESSED_GLASS_TANK_FURNACE_ITEM.get(),
            new ItemDescription.Modifier(COMPRESSED_GLASS_TANK_FURNACE_ITEM.get(), Palette.STANDARD_CREATE));
        TooltipModifier.REGISTRY.register(COMPRESSED_CONCRETE_MIXER_ITEM.get(),
            new ItemDescription.Modifier(COMPRESSED_CONCRETE_MIXER_ITEM.get(), Palette.STANDARD_CREATE));
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, COMPRESSED_GLASS_TANK_FURNACE_BE.get(),
            (be, side) -> be.inputInv);
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, COMPRESSED_GLASS_TANK_FURNACE_BE.get(),
            (be, side) -> be.tank);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, COMPRESSED_CONCRETE_MIXER_BE.get(),
            (be, side) -> be.itemHandler());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, COMPRESSED_CONCRETE_MIXER_BE.get(),
            (be, side) -> be.fluidHandler(side));
    }

    public static List<ItemStack> tabItems() {
        return List.of(
            new ItemStack(COMPRESSED_GLASS_TANK_FURNACE_ITEM.get()),
            new ItemStack(COMPRESSED_CONCRETE_MIXER_ITEM.get())
        );
    }
}
