package com.more_recipes.even_more_recipes.fluids.utility;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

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

/** Holder for the Multi-Gas Discharge Lamp, Greenhouse Diffuser, and Cryo Diffuser. */
public final class FluidUtilities {

    public static final DeferredBlock<DischargeLampBlock> DISCHARGE_LAMP =
        CreateEvenMoreRecipes.BLOCKS.registerBlock("discharge_lamp", DischargeLampBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_GRAY).strength(2.0f).sound(SoundType.LANTERN)
                .noOcclusion().lightLevel(state -> state.getValue(DischargeLampBlock.LIT) ? 15 : 0));
    public static final DeferredItem<BlockItem> DISCHARGE_LAMP_ITEM =
        CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(DISCHARGE_LAMP);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DischargeLampBlockEntity>> DISCHARGE_LAMP_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("discharge_lamp", () -> BlockEntityType.Builder.of(
            (pos, state) -> new DischargeLampBlockEntity(FluidUtilities.DISCHARGE_LAMP_BE.get(), pos, state),
            DISCHARGE_LAMP.get()).build(null));

    public static final DeferredBlock<GreenhouseDiffuserBlock> GREENHOUSE_DIFFUSER =
        CreateEvenMoreRecipes.BLOCKS.registerBlock("greenhouse_diffuser", GreenhouseDiffuserBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GREEN).strength(3.0f, 6.0f)
                .sound(SoundType.METAL).noOcclusion());
    public static final DeferredItem<BlockItem> GREENHOUSE_DIFFUSER_ITEM =
        CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(GREENHOUSE_DIFFUSER);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<GreenhouseDiffuserBlockEntity>> GREENHOUSE_DIFFUSER_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("greenhouse_diffuser", () -> BlockEntityType.Builder.of(
            (pos, state) -> new GreenhouseDiffuserBlockEntity(FluidUtilities.GREENHOUSE_DIFFUSER_BE.get(), pos, state),
            GREENHOUSE_DIFFUSER.get()).build(null));

    public static final DeferredBlock<CryoDiffuserBlock> CRYO_DIFFUSER =
        CreateEvenMoreRecipes.BLOCKS.registerBlock("cryo_diffuser", CryoDiffuserBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.ICE).strength(3.0f, 6.0f)
                .sound(SoundType.METAL).noOcclusion());
    public static final DeferredItem<BlockItem> CRYO_DIFFUSER_ITEM =
        CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(CRYO_DIFFUSER);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CryoDiffuserBlockEntity>> CRYO_DIFFUSER_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("cryo_diffuser", () -> BlockEntityType.Builder.of(
            (pos, state) -> new CryoDiffuserBlockEntity(FluidUtilities.CRYO_DIFFUSER_BE.get(), pos, state),
            CRYO_DIFFUSER.get()).build(null));

    private FluidUtilities() {}

    public static void init() {}

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, DISCHARGE_LAMP_BE.get(), (be, s) -> be.fluidHandler());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, GREENHOUSE_DIFFUSER_BE.get(), (be, s) -> be.fluidHandler());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, CRYO_DIFFUSER_BE.get(), (be, s) -> be.fluidHandler());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, CRYO_DIFFUSER_BE.get(), (be, s) -> be.itemHandler());
    }

    public static List<ItemStack> tabItems() {
        return List.of(DISCHARGE_LAMP_ITEM.toStack(), GREENHOUSE_DIFFUSER_ITEM.toStack(), CRYO_DIFFUSER_ITEM.toStack());
    }
}
