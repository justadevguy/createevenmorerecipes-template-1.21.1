package com.more_recipes.even_more_recipes.fluids2.hydrolyzer;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.fluids2.agro.AgroRecipe;
import com.more_recipes.even_more_recipes.fluids2.brewing.Brewing;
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
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/** Holder of the Hydrolyzer (Fluid Expansion II X4, Line 6): block, item, block entity type and the {@code hydrolyzing} type. */
public final class Hydrolysis {

    public static final WorkshopRecipeType HYDROLYZING =
        WorkshopRecipeType.create("hydrolyzing", params -> new AgroRecipe(Hydrolysis.HYDROLYZING, params, true, false));

    public static final DeferredBlock<KettleBlock> HYDROLYZER = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "hydrolyzer", props -> new KettleBlock(props, false, () -> Hydrolysis.HYDROLYZER_BE.get()),
        BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).strength(3.5f, 6f).sound(SoundType.METAL).noOcclusion());
    public static final DeferredItem<BlockItem> HYDROLYZER_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(HYDROLYZER);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<HydrolyzerBlockEntity>> HYDROLYZER_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("hydrolyzer", () -> BlockEntityType.Builder.of(
            (pos, state) -> new HydrolyzerBlockEntity(Hydrolysis.HYDROLYZER_BE.get(), pos, state), HYDROLYZER.get()).build(null));

    private Hydrolysis() {}

    /** Loading the class registers everything above. */
    public static void init() {}

    public static void commonSetup() {
        BlockStressValues.IMPACTS.register(HYDROLYZER.get(), () -> KettleBlockEntity.STRESS_IMPACT);
        DisplaySource.BY_BLOCK.add(HYDROLYZER.get(), Brewing.DISPLAY_SOURCE.get());
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        Brewing.registerKettle(event, HYDROLYZER_BE.get());
    }

    public static List<BlockEntityType<? extends KettleBlockEntity>> shaftTypes() {
        return List.of(HYDROLYZER_BE.get());
    }

    public static List<ItemStack> tabItems() {
        return List.of(HYDROLYZER_ITEM.toStack());
    }
}
