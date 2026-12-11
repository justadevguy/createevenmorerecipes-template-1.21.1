package com.more_recipes.even_more_recipes.fluids2.charge;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.fluids2.brewing.Brewing;
import com.more_recipes.even_more_recipes.fluids2.brewing.ChemRecipe;
import com.more_recipes.even_more_recipes.fluids2.brewing.KettleBlock;
import com.more_recipes.even_more_recipes.fluids2.brewing.KettleBlockEntity;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType;
import com.simibubi.create.api.behaviour.display.DisplaySource;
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

/** Holder of the Charge Loader (Fluid Expansion II X5, Line 12): block, item, block entity type and the {@code charge_loading} recipe type. */
public final class ChargeLoading {

    public static final WorkshopRecipeType CHARGE_LOADING =
        WorkshopRecipeType.create("charge_loading", params -> new ChemRecipe(ChargeLoading.CHARGE_LOADING, params, false));

    public static final DeferredBlock<KettleBlock> CHARGE_LOADER = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "charge_loader", props -> new KettleBlock(props, false, () -> ChargeLoading.CHARGE_LOADER_BE.get()),
        BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(3.5f, 6f)
            .sound(SoundType.METAL).noOcclusion());
    public static final DeferredItem<BlockItem> CHARGE_LOADER_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(CHARGE_LOADER);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ChargeLoaderBlockEntity>> CHARGE_LOADER_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("charge_loader", () -> BlockEntityType.Builder.of(
            (pos, state) -> new ChargeLoaderBlockEntity(ChargeLoading.CHARGE_LOADER_BE.get(), pos, state), CHARGE_LOADER.get()).build(null));

    private ChargeLoading() {}

    /** Loading the class registers everything above. */
    public static void init() {}

    public static void commonSetup() {
        BlockStressValues.IMPACTS.register(CHARGE_LOADER.get(), () -> KettleBlockEntity.STRESS_IMPACT);
        DisplaySource.BY_BLOCK.add(CHARGE_LOADER.get(), Brewing.DISPLAY_SOURCE.get());
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        BlockEntityType<ChargeLoaderBlockEntity> type = CHARGE_LOADER_BE.get();
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, type, (be, side) -> be.fluidHandler());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type, (be, side) -> be.itemHandler());
    }

    public static List<ItemStack> tabItems() {
        return List.of(CHARGE_LOADER_ITEM.toStack());
    }
}
