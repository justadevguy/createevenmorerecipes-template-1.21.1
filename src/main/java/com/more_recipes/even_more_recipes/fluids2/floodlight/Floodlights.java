package com.more_recipes.even_more_recipes.fluids2.floodlight;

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

/** Holder of the Xenon Floodlight (Fluid Expansion II X3): block, item, block entity type and its Xenon tank capability. */
public final class Floodlights {

    public static final DeferredBlock<FloodlightBlock> FLOODLIGHT = CreateEvenMoreRecipes.BLOCKS.registerBlock("xenon_floodlight",
        FloodlightBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_GRAY).strength(4.0f, 6.0f)
            .sound(SoundType.METAL).requiresCorrectToolForDrops().noOcclusion().lightLevel(s -> s.getValue(FloodlightBlock.LIT) ? 15 : 0));
    public static final DeferredItem<BlockItem> FLOODLIGHT_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(FLOODLIGHT);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FloodlightBlockEntity>> FLOODLIGHT_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("xenon_floodlight", () -> BlockEntityType.Builder.of(
            (pos, state) -> new FloodlightBlockEntity(Floodlights.FLOODLIGHT_BE.get(), pos, state), FLOODLIGHT.get()).build(null));

    private Floodlights() {}

    public static void init() {}

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, FLOODLIGHT_BE.get(), FloodlightBlockEntity::fluidHandler);
    }

    public static List<ItemStack> tabItems() {
        return List.of(new ItemStack(FLOODLIGHT_ITEM.get()));
    }
}
