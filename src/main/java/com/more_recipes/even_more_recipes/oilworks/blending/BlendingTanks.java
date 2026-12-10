package com.more_recipes.even_more_recipes.oilworks.blending;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.compressed_kinetics.CompressedMachine;
import com.more_recipes.even_more_recipes.fluids.steelb.ChemKineticBlock;
import com.more_recipes.even_more_recipes.fluids.steelb.ChemRecipe;
import com.more_recipes.even_more_recipes.oilworks.units.OilUnitRows;
import com.more_recipes.even_more_recipes.parallel.ParallelTier;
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

/** Holder of the Fuel Blending Tank, its Compressed tier and the Parallel / Routed rows (Oil Works S1). */
public final class BlendingTanks {

    public static final DeferredBlock<ChemKineticBlock<BlendingTankBlockEntity>> BLOCK =
        CreateEvenMoreRecipes.BLOCKS.registerBlock("fuel_blending_tank",
            props -> new ChemKineticBlock<>(props, BlendingTankBlockEntity.class, () -> BlendingTanks.BE.get()),
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_YELLOW).strength(4f, 8f)
                .sound(SoundType.NETHERITE_BLOCK).noOcclusion());
    public static final DeferredItem<BlockItem> ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(BLOCK);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BlendingTankBlockEntity>> BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("fuel_blending_tank", () -> BlockEntityType.Builder.of(
            (pos, state) -> new BlendingTankBlockEntity(BlendingTanks.BE.get(), pos, state, false), BLOCK.get()).build(null));

    public static final DeferredBlock<ChemKineticBlock<BlendingTankBlockEntity>> COMPRESSED_BLOCK =
        CreateEvenMoreRecipes.BLOCKS.registerBlock("compressed_fuel_blending_tank",
            props -> new ChemKineticBlock<>(props, BlendingTankBlockEntity.class, () -> BlendingTanks.COMPRESSED_BE.get()),
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_YELLOW).strength(5f, 10f)
                .sound(SoundType.NETHERITE_BLOCK).noOcclusion());
    public static final DeferredItem<BlockItem> COMPRESSED_ITEM =
        CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(COMPRESSED_BLOCK);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BlendingTankBlockEntity>> COMPRESSED_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("compressed_fuel_blending_tank", () -> BlockEntityType.Builder.of(
            (pos, state) -> new BlendingTankBlockEntity(BlendingTanks.COMPRESSED_BE.get(), pos, state, true), COMPRESSED_BLOCK.get()).build(null));

    /** Parallel and Routed rows of three machines (lanes have no item and no loot). */
    public static final OilUnitRows.Row PARALLEL = OilUnitRows.row("parallel_fuel_blending_tank", ParallelTier.PARALLEL,
        MapColor.COLOR_RED, ChemRecipe.Kind.FUEL_BLENDING, BlendingTankBlockEntity.LAYOUT);
    public static final OilUnitRows.Row ROUTED = OilUnitRows.row("routed_fuel_blending_tank", ParallelTier.ROUTED,
        MapColor.COLOR_MAGENTA, ChemRecipe.Kind.FUEL_BLENDING, BlendingTankBlockEntity.LAYOUT);

    private BlendingTanks() {}

    public static void init() {}

    public static void commonSetup() {
        BlockStressValues.IMPACTS.register(BLOCK.get(), () -> BlendingTankBlockEntity.STRESS);
        double compressedImpact = BlendingTankBlockEntity.STRESS * CompressedMachine.STRESS_MULTIPLIER;
        BlockStressValues.IMPACTS.register(COMPRESSED_BLOCK.get(), () -> compressedImpact);
        OilUnitRows.registerStress(PARALLEL, ParallelTier.PARALLEL, BlendingTankBlockEntity.STRESS);
        OilUnitRows.registerStress(ROUTED, ParallelTier.ROUTED, BlendingTankBlockEntity.STRESS);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        for (BlockEntityType<BlendingTankBlockEntity> type : List.of(BE.get(), COMPRESSED_BE.get())) {
            event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, type, (be, side) -> be.core().fluidHandler);
            event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type, (be, side) -> be.core().itemHandler);
        }
        OilUnitRows.registerCapabilities(event, PARALLEL);
        OilUnitRows.registerCapabilities(event, ROUTED);
    }

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>(List.of(ITEM.toStack(), COMPRESSED_ITEM.toStack()));
        items.addAll(OilUnitRows.tabItems(PARALLEL, ROUTED));
        return items;
    }
}
