package com.more_recipes.even_more_recipes.ironworks.boiler;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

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
 * I9: Pressure Cooker Boiler — between Bronze and Steel boilers; corrosion explosion on acid.
 */
public final class PressureCookerBoilers {

    public static final DeferredBlock<PressureCookerBoilerBlock> PRESSURE_COOKER_BOILER =
        CreateEvenMoreRecipes.BLOCKS.register(
            "pressure_cooker_boiler",
            () -> new PressureCookerBoilerBlock(BlockBehaviour.Properties.of()
                .mapColor(MapColor.COLOR_GRAY)
                .strength(4.0f, 8.0f)
                .sound(SoundType.METAL)
                .requiresCorrectToolForDrops()
                .noOcclusion()));

    public static final DeferredItem<BlockItem> PRESSURE_COOKER_BOILER_ITEM =
        CreateEvenMoreRecipes.ITEMS.register(
            "pressure_cooker_boiler",
            () -> new BlockItem(PRESSURE_COOKER_BOILER.get(), new Item.Properties()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PressureCookerBoilerBlockEntity>> PRESSURE_COOKER_BOILER_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register(
            "pressure_cooker_boiler",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new PressureCookerBoilerBlockEntity(PressureCookerBoilers.PRESSURE_COOKER_BOILER_BE.get(), pos, state),
                PRESSURE_COOKER_BOILER.get()).build(null));

    private PressureCookerBoilers() {}

    public static void init() {}

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, PRESSURE_COOKER_BOILER_BE.get(),
            (be, side) -> be.fluidHandler());
    }

    public static List<ItemStack> tabItems() {
        return List.of(new ItemStack(PRESSURE_COOKER_BOILER_ITEM.get()));
    }
}
