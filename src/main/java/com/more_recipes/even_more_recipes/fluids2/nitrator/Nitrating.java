package com.more_recipes.even_more_recipes.fluids2.nitrator;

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

/** Holder of the Nitrator (Fluid Expansion II X5, Line 8): block, item, block entity type and the {@code nitrating} recipe type. */
public final class Nitrating {

    public static final WorkshopRecipeType NITRATING =
        WorkshopRecipeType.create("nitrating", params -> new ChemRecipe(Nitrating.NITRATING, params, false));

    public static final DeferredBlock<KettleBlock> NITRATOR = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "nitrator", props -> new KettleBlock(props, false, () -> Nitrating.NITRATOR_BE.get()),
        BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_GREEN).strength(3.5f, 6f)
            .sound(SoundType.METAL).noOcclusion());
    public static final DeferredItem<BlockItem> NITRATOR_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(NITRATOR);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<NitratorBlockEntity>> NITRATOR_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("nitrator", () -> BlockEntityType.Builder.of(
            (pos, state) -> new NitratorBlockEntity(Nitrating.NITRATOR_BE.get(), pos, state), NITRATOR.get()).build(null));

    private Nitrating() {}

    /** Loading the class registers everything above. */
    public static void init() {}

    public static void commonSetup() {
        BlockStressValues.IMPACTS.register(NITRATOR.get(), () -> KettleBlockEntity.STRESS_IMPACT);
        DisplaySource.BY_BLOCK.add(NITRATOR.get(), Brewing.DISPLAY_SOURCE.get());
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        BlockEntityType<NitratorBlockEntity> type = NITRATOR_BE.get();
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, type, (be, side) -> be.fluidHandler());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type, (be, side) -> be.itemHandler());
    }

    public static List<ItemStack> tabItems() {
        return List.of(NITRATOR_ITEM.toStack());
    }
}
