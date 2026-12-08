package com.more_recipes.even_more_recipes.fluids.mechanics.heater;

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

/** Registration of the Pipe Heater (see {@link PipeHeaterBlockEntity}). */
public final class PipeHeaters {

    public static final DeferredBlock<PipeHeaterBlock> PIPE_HEATER = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "pipe_heater", PipeHeaterBlock::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(3f, 6f).sound(SoundType.NETHERITE_BLOCK)
            .requiresCorrectToolForDrops().noOcclusion()
            .lightLevel(state -> state.getValue(PipeHeaterBlock.LIT) ? 8 : 0));
    public static final DeferredItem<BlockItem> PIPE_HEATER_ITEM =
        CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(PIPE_HEATER);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PipeHeaterBlockEntity>> PIPE_HEATER_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("pipe_heater", () -> BlockEntityType.Builder.of(
            (pos, state) -> new PipeHeaterBlockEntity(PipeHeaters.PIPE_HEATER_BE.get(), pos, state),
            PIPE_HEATER.get()).build(null));

    private PipeHeaters() {}

    /** Called from {@code FluidExpansion.init()}: loading the class adds the block, item and block entity. */
    public static void init() {}

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        // Fuel items from any side (hoppers, funnels); fuel fluid only from the sides off the pipe axis, where a pipe
        // or a hose can reach it without touching the network's own flow.
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, PIPE_HEATER_BE.get(), (be, side) -> be.itemHandler());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, PIPE_HEATER_BE.get(), (be, side) ->
            side == null || side.getAxis() != be.getBlockState().getValue(PipeHeaterBlock.AXIS) ? be.fluidHandler() : null);
    }

    public static List<ItemStack> tabItems() {
        return List.of(PIPE_HEATER_ITEM.toStack());
    }
}
