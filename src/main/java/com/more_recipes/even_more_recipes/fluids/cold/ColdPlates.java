package com.more_recipes.even_more_recipes.fluids.cold;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.api.registry.CreateRegistries;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Registration of the Cold Plate (see {@link ColdPlateBlockEntity}). */
public final class ColdPlates {

    public static final DeferredBlock<ColdPlateBlock> COLD_PLATE = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "cold_plate", ColdPlateBlock::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_BLUE).strength(4f, 8f).sound(SoundType.NETHERITE_BLOCK)
            .requiresCorrectToolForDrops());
    public static final DeferredItem<BlockItem> COLD_PLATE_ITEM =
        CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(COLD_PLATE);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ColdPlateBlockEntity>> COLD_PLATE_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("cold_plate", () -> BlockEntityType.Builder.of(
            (pos, state) -> new ColdPlateBlockEntity(ColdPlates.COLD_PLATE_BE.get(), pos, state),
            COLD_PLATE.get()).build(null));

    private static final DeferredRegister<DisplaySource> DISPLAY_SOURCES =
        DeferredRegister.create(CreateRegistries.DISPLAY_SOURCE, CreateEvenMoreRecipes.MODID);
    /** The Cold Plate: status, the cold it gives and its two tanks. */
    public static final DeferredHolder<DisplaySource, ColdPlateDisplaySource> DISPLAY_SOURCE =
        DISPLAY_SOURCES.register("cold_plate", ColdPlateDisplaySource::new);

    private ColdPlates() {}

    /** Called from {@code FluidExpansion.init()}: loading the class adds the block, item and block entity. */
    public static void init() {}

    public static void register(IEventBus modEventBus) {
        DISPLAY_SOURCES.register(modEventBus);
    }

    /** In {@code commonSetup}'s {@code enqueueWork}. */
    public static void commonSetup() {
        DisplaySource.BY_BLOCK.add(COLD_PLATE.get(), DISPLAY_SOURCE.get());
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, COLD_PLATE_BE.get(), (be, side) -> be.fluidHandler());
    }

    public static List<ItemStack> tabItems() {
        return List.of(COLD_PLATE_ITEM.toStack());
    }
}
