package com.more_recipes.even_more_recipes.ironworks.cupola;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Registration of the Cupola Furnace (Iron Works I2) and its recipe type {@code cupola_melting}.
 * Remelts Cast Iron Offcuts/scrap into Molten Cast Iron at <=75% yield (no infinite metal).
 */
public final class Cupolas {

    public static final WorkshopRecipeType CUPOLA_MELTING =
        WorkshopRecipeType.create("cupola_melting", CupolaMeltingRecipe::new);

    public static final DeferredBlock<CupolaFurnaceBlock> CUPOLA_FURNACE = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "cupola_furnace", CupolaFurnaceBlock::new,
        WorkshopMachines.properties(MapColor.COLOR_GRAY).strength(4f, 8f)
            .lightLevel(state -> state.getValue(CupolaFurnaceBlock.LIT) ? 13 : 0));

    public static final DeferredItem<BlockItem> CUPOLA_FURNACE_ITEM =
        CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(CUPOLA_FURNACE);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CupolaFurnaceBlockEntity>> CUPOLA_FURNACE_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("cupola_furnace", () -> BlockEntityType.Builder.of(
            (pos, state) -> new CupolaFurnaceBlockEntity(Cupolas.CUPOLA_FURNACE_BE.get(), pos, state),
            CUPOLA_FURNACE.get()).build(null));

    static {
        WorkshopMachines.armPoint("cupola_furnace", CUPOLA_FURNACE);
    }

    private Cupolas() {}

    public static void init() {}

    public static void register(IEventBus modEventBus) {}

    public static void commonSetup() {}

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, CUPOLA_FURNACE_BE.get(), (be, side) -> be.fluidHandler());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, CUPOLA_FURNACE_BE.get(), (be, side) -> be.itemHandler());
    }

    public static List<ItemStack> tabItems() {
        return List.of(CUPOLA_FURNACE_ITEM.toStack());
    }
}
