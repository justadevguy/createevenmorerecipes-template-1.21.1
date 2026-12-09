package com.more_recipes.even_more_recipes.fluids.glass;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.api.registry.CreateRegistries;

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
import net.neoforged.neoforge.registries.DeferredRegister;

/** Registration of the Glass Tank Furnace (F4b, C6) and its recipe type {@code glass_melting}. */
public final class GlassTankFurnaces {

    /** Create's standard processing JSON, in {@code recipe/glass_melting/}. */
    public static final WorkshopRecipeType MELTING = WorkshopRecipeType.create("glass_melting", GlassMeltingRecipe::new);

    public static final DeferredBlock<GlassTankFurnaceBlock> FURNACE = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "glass_tank_furnace", GlassTankFurnaceBlock::new,
        WorkshopMachines.properties(MapColor.COLOR_BLACK).strength(4f, 8f)
            .lightLevel(state -> state.getValue(GlassTankFurnaceBlock.LIT) ? 13 : 0));
    public static final DeferredItem<BlockItem> FURNACE_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(FURNACE);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<GlassTankFurnaceBlockEntity>> FURNACE_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("glass_tank_furnace", () -> BlockEntityType.Builder.of(
            (pos, state) -> new GlassTankFurnaceBlockEntity(GlassTankFurnaces.FURNACE_BE.get(), pos, state),
            FURNACE.get()).build(null));

    private static final DeferredRegister<DisplaySource> DISPLAY_SOURCES =
        DeferredRegister.create(CreateRegistries.DISPLAY_SOURCE, CreateEvenMoreRecipes.MODID);
    public static final DeferredHolder<DisplaySource, GlassFurnaceDisplaySource> DISPLAY_SOURCE =
        DISPLAY_SOURCES.register("glass_tank_furnace", GlassFurnaceDisplaySource::new);

    static {
        // The arm feeds the input slots.
        WorkshopMachines.armPoint("glass_tank_furnace", FURNACE);
    }

    private GlassTankFurnaces() {}

    public static void init() {}

    public static void register(IEventBus modEventBus) {
        DISPLAY_SOURCES.register(modEventBus);
    }

    /** In {@code enqueueWork}. */
    public static void commonSetup() {
        DisplaySource.BY_BLOCK.add(FURNACE.get(), DISPLAY_SOURCE.get());
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, FURNACE_BE.get(), (be, side) -> be.fluidHandler());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, FURNACE_BE.get(), (be, side) -> be.itemHandler());
    }

    public static List<ItemStack> tabItems() {
        return List.of(FURNACE_ITEM.toStack());
    }
}
