package com.more_recipes.even_more_recipes.fluids.scrubber;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/** F4a C5: the Flue Gas Scrubber (see {@link FlueGasScrubberBlockEntity}). */
public final class Scrubbers {

    public static final DeferredBlock<FlueGasScrubberBlock> SCRUBBER = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "flue_gas_scrubber", FlueGasScrubberBlock::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(4f, 6f).sound(SoundType.NETHERITE_BLOCK)
            .requiresCorrectToolForDrops().noOcclusion().pushReaction(PushReaction.BLOCK));
    public static final DeferredItem<BlockItem> SCRUBBER_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(SCRUBBER);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FlueGasScrubberBlockEntity>> SCRUBBER_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("flue_gas_scrubber", () -> BlockEntityType.Builder.of(
            (pos, state) -> new FlueGasScrubberBlockEntity(Scrubbers.SCRUBBER_BE.get(), pos, state),
            SCRUBBER.get()).build(null));

    private Scrubbers() {}

    public static void init() {}

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, SCRUBBER_BE.get(), (be, side) -> be.fluidHandler());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, SCRUBBER_BE.get(), (be, side) -> be.itemHandler());
    }

    public static List<ItemStack> tabItems() {
        return List.of(SCRUBBER_ITEM.toStack());
    }
}
