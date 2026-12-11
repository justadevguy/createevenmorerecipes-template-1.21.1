package com.more_recipes.even_more_recipes.fluids2.carbonating;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.fluids2.brewing.Brewing;
import com.more_recipes.even_more_recipes.fluids2.brewing.BrewingRecipe;
import com.more_recipes.even_more_recipes.fluids2.brewing.KettleBlock;
import com.more_recipes.even_more_recipes.fluids2.brewing.KettleBlockEntity;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.api.stress.BlockStressValues;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/** Holder of the Carbonator (Fluid Expansion II X1a): block, item, block entity type and the {@code carbonating} recipe type. */
public final class Carbonating {

    public static final WorkshopRecipeType CARBONATING =
        WorkshopRecipeType.create("carbonating", params -> new BrewingRecipe(Carbonating.CARBONATING, params));

    public static final DeferredBlock<KettleBlock> CARBONATOR = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "carbonator", props -> new KettleBlock(props, false, () -> Carbonating.CARBONATOR_BE.get()),
        properties());
    public static final DeferredItem<BlockItem> CARBONATOR_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(CARBONATOR);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CarbonatorBlockEntity>> CARBONATOR_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("carbonator", () -> BlockEntityType.Builder.of(
            (pos, state) -> new CarbonatorBlockEntity(Carbonating.CARBONATOR_BE.get(), pos, state), CARBONATOR.get()).build(null));

    private Carbonating() {}

    private static net.minecraft.world.level.block.state.BlockBehaviour.Properties properties() {
        return net.minecraft.world.level.block.state.BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_BLUE)
            .strength(3.5f, 6f).sound(net.minecraft.world.level.block.SoundType.METAL).noOcclusion();
    }

    /** Loading the class registers everything above. */
    public static void init() {}

    /** In {@code commonSetup}'s {@code enqueueWork}: 8 SU per RPM and the Kettle's Display Source. */
    public static void commonSetup() {
        BlockStressValues.IMPACTS.register(CARBONATOR.get(), () -> KettleBlockEntity.STRESS_IMPACT);
        DisplaySource.BY_BLOCK.add(CARBONATOR.get(), Brewing.DISPLAY_SOURCE.get());
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        BlockEntityType<CarbonatorBlockEntity> type = CARBONATOR_BE.get();
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, type, (be, side) -> be.fluidHandler());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type, (be, side) -> be.itemHandler());
    }

    public static List<ItemStack> tabItems() {
        return List.of(CARBONATOR_ITEM.toStack());
    }
}
