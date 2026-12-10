package com.more_recipes.even_more_recipes.oilworks.fcc;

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

/** Holder of the Fluid Catalytic Cracker, its Compressed tier and the Parallel / Routed rows (Oil Works S1). */
public final class CatalyticCrackers {

    public static final DeferredBlock<ChemKineticBlock<CatalyticCrackerBlockEntity>> BLOCK =
        CreateEvenMoreRecipes.BLOCKS.registerBlock("fluid_catalytic_cracker",
            props -> new ChemKineticBlock<>(props, CatalyticCrackerBlockEntity.class, () -> CatalyticCrackers.BE.get()),
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).strength(4f, 8f)
                .sound(SoundType.NETHERITE_BLOCK).noOcclusion());
    public static final DeferredItem<BlockItem> ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(BLOCK);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CatalyticCrackerBlockEntity>> BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("fluid_catalytic_cracker", () -> BlockEntityType.Builder.of(
            (pos, state) -> new CatalyticCrackerBlockEntity(CatalyticCrackers.BE.get(), pos, state, false), BLOCK.get()).build(null));

    public static final DeferredBlock<ChemKineticBlock<CatalyticCrackerBlockEntity>> COMPRESSED_BLOCK =
        CreateEvenMoreRecipes.BLOCKS.registerBlock("compressed_fluid_catalytic_cracker",
            props -> new ChemKineticBlock<>(props, CatalyticCrackerBlockEntity.class, () -> CatalyticCrackers.COMPRESSED_BE.get()),
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).strength(5f, 10f)
                .sound(SoundType.NETHERITE_BLOCK).noOcclusion());
    public static final DeferredItem<BlockItem> COMPRESSED_ITEM =
        CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(COMPRESSED_BLOCK);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CatalyticCrackerBlockEntity>> COMPRESSED_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("compressed_fluid_catalytic_cracker", () -> BlockEntityType.Builder.of(
            (pos, state) -> new CatalyticCrackerBlockEntity(CatalyticCrackers.COMPRESSED_BE.get(), pos, state, true), COMPRESSED_BLOCK.get()).build(null));

    /** Parallel and Routed rows of three machines (lanes have no item and no loot). */
    public static final OilUnitRows.Row PARALLEL = OilUnitRows.row("parallel_fluid_catalytic_cracker", ParallelTier.PARALLEL,
        MapColor.COLOR_RED, ChemRecipe.Kind.CATALYTIC_CRACKING, CatalyticCrackerBlockEntity.LAYOUT);
    public static final OilUnitRows.Row ROUTED = OilUnitRows.row("routed_fluid_catalytic_cracker", ParallelTier.ROUTED,
        MapColor.COLOR_MAGENTA, ChemRecipe.Kind.CATALYTIC_CRACKING, CatalyticCrackerBlockEntity.LAYOUT);

    private CatalyticCrackers() {}

    public static void init() {}

    public static void commonSetup() {
        BlockStressValues.IMPACTS.register(BLOCK.get(), () -> CatalyticCrackerBlockEntity.STRESS);
        double compressedImpact = CatalyticCrackerBlockEntity.STRESS * CompressedMachine.STRESS_MULTIPLIER;
        BlockStressValues.IMPACTS.register(COMPRESSED_BLOCK.get(), () -> compressedImpact);
        OilUnitRows.registerStress(PARALLEL, ParallelTier.PARALLEL, CatalyticCrackerBlockEntity.STRESS);
        OilUnitRows.registerStress(ROUTED, ParallelTier.ROUTED, CatalyticCrackerBlockEntity.STRESS);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        for (BlockEntityType<CatalyticCrackerBlockEntity> type : List.of(BE.get(), COMPRESSED_BE.get())) {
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
