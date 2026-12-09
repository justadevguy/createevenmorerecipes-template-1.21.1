package com.more_recipes.even_more_recipes.fluids.loading;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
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
 * Fluid Expansion stage F5c, S8: the Fluid Loading Arm, a Water Crane that moves any fluid both ways between a pipe-fed tank
 * and stopped carriages. See {@code guide/systems/fluid-expansion.md}.
 */
public final class FluidLoadingArms {

    public static final DeferredBlock<FluidLoadingArmBlock> FLUID_LOADING_ARM = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "fluid_loading_arm", FluidLoadingArmBlock::new, BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK)
            .mapColor(MapColor.METAL).sound(SoundType.NETHERITE_BLOCK).strength(4.0f, 12.0f).requiresCorrectToolForDrops()
            .noOcclusion());
    public static final DeferredItem<BlockItem> FLUID_LOADING_ARM_ITEM =
        CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(FLUID_LOADING_ARM);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FluidLoadingArmBlockEntity>> FLUID_LOADING_ARM_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("fluid_loading_arm", () -> BlockEntityType.Builder.of(
            (pos, state) -> new FluidLoadingArmBlockEntity(FluidLoadingArms.FLUID_LOADING_ARM_BE.get(), pos, state),
            FLUID_LOADING_ARM.get()).build(null));

    private FluidLoadingArms() {}

    /** Loading the class adds the block, item and block entity type to our registers. */
    public static void init() {}

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, FLUID_LOADING_ARM_BE.get(), (be, side) -> be.tank);
    }

    public static void tabItems(List<ItemStack> items) {
        items.add(new ItemStack(FLUID_LOADING_ARM_ITEM.get()));
    }
}
