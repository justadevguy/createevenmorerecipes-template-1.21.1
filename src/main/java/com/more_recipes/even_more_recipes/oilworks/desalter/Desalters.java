package com.more_recipes.even_more_recipes.oilworks.desalter;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.compressed_kinetics.CompressedMachine;
import com.more_recipes.even_more_recipes.fluids.steelb.ChemKineticBlock;
import com.simibubi.create.api.stress.BlockStressValues;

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

/** Holder of the Desalter and its Compressed tier (Oil Works S1). */
public final class Desalters {

    public static final DeferredBlock<ChemKineticBlock<DesalterBlockEntity>> BLOCK =
        CreateEvenMoreRecipes.BLOCKS.registerBlock("desalter",
            props -> new ChemKineticBlock<>(props, DesalterBlockEntity.class, () -> Desalters.BE.get()),
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_BLUE).strength(4f, 8f)
                .sound(SoundType.NETHERITE_BLOCK).noOcclusion());
    public static final DeferredItem<BlockItem> ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(BLOCK);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DesalterBlockEntity>> BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("desalter", () -> BlockEntityType.Builder.of(
            (pos, state) -> new DesalterBlockEntity(Desalters.BE.get(), pos, state, false), BLOCK.get()).build(null));

    public static final DeferredBlock<ChemKineticBlock<DesalterBlockEntity>> COMPRESSED_BLOCK =
        CreateEvenMoreRecipes.BLOCKS.registerBlock("compressed_desalter",
            props -> new ChemKineticBlock<>(props, DesalterBlockEntity.class, () -> Desalters.COMPRESSED_BE.get()),
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_BLUE).strength(5f, 10f)
                .sound(SoundType.NETHERITE_BLOCK).noOcclusion());
    public static final DeferredItem<BlockItem> COMPRESSED_ITEM =
        CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(COMPRESSED_BLOCK);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DesalterBlockEntity>> COMPRESSED_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("compressed_desalter", () -> BlockEntityType.Builder.of(
            (pos, state) -> new DesalterBlockEntity(Desalters.COMPRESSED_BE.get(), pos, state, true), COMPRESSED_BLOCK.get()).build(null));

    private Desalters() {}

    public static void init() {}

    public static void commonSetup() {
        BlockStressValues.IMPACTS.register(BLOCK.get(), () -> DesalterBlockEntity.STRESS);
        double compressedImpact = DesalterBlockEntity.STRESS * CompressedMachine.STRESS_MULTIPLIER;
        BlockStressValues.IMPACTS.register(COMPRESSED_BLOCK.get(), () -> compressedImpact);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        for (BlockEntityType<DesalterBlockEntity> type : List.of(BE.get(), COMPRESSED_BE.get())) {
            event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, type, (be, side) -> be.core().fluidHandler);
            event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type, (be, side) -> be.core().itemHandler);
        }
    }

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>(List.of(ITEM.toStack(), COMPRESSED_ITEM.toStack()));
        return items;
    }
}
