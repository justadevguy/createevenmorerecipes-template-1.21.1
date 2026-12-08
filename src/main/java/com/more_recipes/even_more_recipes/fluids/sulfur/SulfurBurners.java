package com.more_recipes.even_more_recipes.fluids.sulfur;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.simibubi.create.api.boiler.BoilerHeater;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;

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

/** F4a C4: the Sulfur Burner (see {@link SulfurBurnerBlockEntity}). */
public final class SulfurBurners {

    public static final DeferredBlock<SulfurBurnerBlock> SULFUR_BURNER = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "sulfur_burner", SulfurBurnerBlock::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_YELLOW).strength(4f, 8f).sound(SoundType.NETHERITE_BLOCK)
            .requiresCorrectToolForDrops()
            .lightLevel(state -> SulfurBurnerBlock.isLit(state) ? 10 : 0));
    public static final DeferredItem<BlockItem> SULFUR_BURNER_ITEM =
        CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(SULFUR_BURNER);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SulfurBurnerBlockEntity>> SULFUR_BURNER_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("sulfur_burner", () -> BlockEntityType.Builder.of(
            (pos, state) -> new SulfurBurnerBlockEntity(SulfurBurners.SULFUR_BURNER_BE.get(), pos, state),
            SULFUR_BURNER.get()).build(null));

    private SulfurBurners() {}

    public static void init() {}

    /** A boiler counts a lit Sulfur Burner as 1 heat (Heated). */
    public static void commonSetup() {
        BoilerHeater.REGISTRY.register(SULFUR_BURNER.get(), (level, pos, state) ->
            state.getValue(BlazeBurnerBlock.HEAT_LEVEL) == HeatLevel.KINDLED ? 1 : BoilerHeater.NO_HEAT);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, SULFUR_BURNER_BE.get(), (be, side) -> be.fluidHandler());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, SULFUR_BURNER_BE.get(), (be, side) -> be.itemHandler());
    }

    public static List<ItemStack> tabItems() {
        return List.of(SULFUR_BURNER_ITEM.toStack());
    }
}
