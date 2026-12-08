package com.more_recipes.even_more_recipes.fluids.polymerizer;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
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

/** Holder of the Polymerizer (S5). Recipe type: {@code ChemRecipe.Kind.POLYMERIZING}. */
public final class Polymerizers {

    public static final DeferredBlock<ChemKineticBlock<PolymerizerBlockEntity>> POLYMERIZER =
        CreateEvenMoreRecipes.BLOCKS.registerBlock("polymerizer",
            props -> new ChemKineticBlock<>(props, PolymerizerBlockEntity.class, () -> Polymerizers.BE.get()),
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_GRAY).strength(4f, 8f).sound(SoundType.NETHERITE_BLOCK).noOcclusion());
    public static final DeferredItem<BlockItem> ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(POLYMERIZER);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PolymerizerBlockEntity>> BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("polymerizer", () -> BlockEntityType.Builder.of(
            (pos, state) -> new PolymerizerBlockEntity(Polymerizers.BE.get(), pos, state, false), POLYMERIZER.get()).build(null));

    private Polymerizers() {}

    /** Mod constructor: loading the class registers everything. */
    public static void init() {}

    public static void commonSetup() {
        BlockStressValues.IMPACTS.register(POLYMERIZER.get(), () -> PolymerizerBlockEntity.STRESS);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, BE.get(), (be, side) -> be.core().fluidHandler);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, BE.get(), (be, side) -> be.core().itemHandler);
    }

    public static List<ItemStack> tabItems() {
        return List.of(ITEM.toStack());
    }
}
