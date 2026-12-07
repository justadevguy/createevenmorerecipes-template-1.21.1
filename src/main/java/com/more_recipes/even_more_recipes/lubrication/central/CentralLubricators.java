package com.more_recipes.even_more_recipes.lubrication.central;

import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.BLOCKS;
import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES;
import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.ITEMS;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.api.stress.BlockStressValues;
import com.simibubi.create.api.registry.CreateRegistries;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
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

/** Lubrication update: the Central Lubricator. Hooked into {@code Lubrication} with one line per method. */
public final class CentralLubricators {

    public static final DeferredBlock<CentralLubricatorBlock> CENTRAL_LUBRICATOR = BLOCKS.registerBlock(
        "central_lubricator", CentralLubricatorBlock::new,
        BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).mapColor(MapColor.COLOR_GRAY).noOcclusion());
    public static final DeferredItem<BlockItem> CENTRAL_LUBRICATOR_ITEM = ITEMS.registerSimpleBlockItem(CENTRAL_LUBRICATOR);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CentralLubricatorBlockEntity>> CENTRAL_LUBRICATOR_BE =
        BLOCK_ENTITY_TYPES.register("central_lubricator",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new CentralLubricatorBlockEntity(CentralLubricators.CENTRAL_LUBRICATOR_BE.get(), pos, state),
                CENTRAL_LUBRICATOR.get()).build(null));

    public static final DeferredRegister<DisplaySource> DISPLAY_SOURCES =
        DeferredRegister.create(CreateRegistries.DISPLAY_SOURCE, CreateEvenMoreRecipes.MODID);
    public static final DeferredHolder<DisplaySource, CentralLubricatorDisplaySource> DISPLAY_SOURCE =
        DISPLAY_SOURCES.register("central_lubricator", CentralLubricatorDisplaySource::new);

    private CentralLubricators() {}

    /** Loading the class registers its blocks, items and block entities. */
    public static void init() {}

    public static void register(IEventBus modEventBus) {
        DISPLAY_SOURCES.register(modEventBus);
    }

    /** In {@code enqueueWork}. */
    public static void commonSetup() {
        BlockStressValues.IMPACTS.register(CENTRAL_LUBRICATOR.get(), () -> 4);
        DisplaySource.BY_BLOCK.add(CENTRAL_LUBRICATOR.get(), DISPLAY_SOURCE.get());
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        // Every face but the two shaft ends.
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, CENTRAL_LUBRICATOR_BE.get(),
            (be, side) -> side != null && side.getAxis() == be.getBlockState().getValue(CentralLubricatorBlock.AXIS)
                ? null : be.fluidHandler());
    }

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        items.add(CENTRAL_LUBRICATOR_ITEM.toStack());
        return items;
    }
}
