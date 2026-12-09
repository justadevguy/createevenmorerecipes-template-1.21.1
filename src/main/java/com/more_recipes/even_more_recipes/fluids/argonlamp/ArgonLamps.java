package com.more_recipes.even_more_recipes.fluids.argonlamp;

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

/**
 * Fluid Expansion stage F6b: the Argon Lamp, a Bronze-caged lamp with a violet glow that burns Argon from pipes (floor, wall or
 * ceiling like the Gas Lamp). See {@code guide/systems/fluid-expansion.md}.
 */
public final class ArgonLamps {

    public static final DeferredBlock<ArgonLampBlock> ARGON_LAMP = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "argon_lamp", ArgonLampBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PURPLE).strength(3.0f, 6.0f)
            .sound(SoundType.METAL).requiresCorrectToolForDrops().noOcclusion()
            .lightLevel(state -> state.getValue(ArgonLampBlock.LIT) ? 15 : 0));
    public static final DeferredItem<BlockItem> ARGON_LAMP_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(ARGON_LAMP);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ArgonLampBlockEntity>> ARGON_LAMP_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("argon_lamp", () -> BlockEntityType.Builder.of(
            (pos, state) -> new ArgonLampBlockEntity(ArgonLamps.ARGON_LAMP_BE.get(), pos, state), ARGON_LAMP.get()).build(null));

    private ArgonLamps() {}

    /** Loading the class adds the block, item and block entity type to our registers. */
    public static void init() {}

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, ARGON_LAMP_BE.get(), (be, side) -> be.fluidHandler());
    }

    public static List<ItemStack> tabItems() {
        return List.of(new ItemStack(ARGON_LAMP_ITEM.get()));
    }
}
