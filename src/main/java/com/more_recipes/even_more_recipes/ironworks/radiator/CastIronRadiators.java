package com.more_recipes.even_more_recipes.ironworks.radiator;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.simibubi.create.api.boiler.BoilerHeater;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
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
 * I8: Cast Iron Radiator — heat sink to Heated block, warms nearby area.
 */
public final class CastIronRadiators {

    public static final DeferredBlock<CastIronRadiatorBlock> CAST_IRON_RADIATOR = CreateEvenMoreRecipes.BLOCKS.register(
        "cast_iron_radiator",
        () -> new CastIronRadiatorBlock(BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_GRAY)
            .strength(3.5f, 6.0f)
            .sound(SoundType.METAL)
            .requiresCorrectToolForDrops()
            .lightLevel(state -> state.getValue(CastIronRadiatorBlock.LIT) ? 7 : 0)));

    public static final DeferredItem<BlockItem> CAST_IRON_RADIATOR_ITEM = CreateEvenMoreRecipes.ITEMS.register(
        "cast_iron_radiator",
        () -> new BlockItem(CAST_IRON_RADIATOR.get(), new Item.Properties()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CastIronRadiatorBlockEntity>> CAST_IRON_RADIATOR_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register(
            "cast_iron_radiator",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new CastIronRadiatorBlockEntity(CastIronRadiators.CAST_IRON_RADIATOR_BE.get(), pos, state),
                CAST_IRON_RADIATOR.get()).build(null));

    private CastIronRadiators() {}

    public static void init() {}

    public static void commonSetup() {
        BoilerHeater.REGISTRY.register(CAST_IRON_RADIATOR.get(), (level, pos, state) ->
            state.getValue(CastIronRadiatorBlock.LIT) ? 1.0f : 0.0f);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, CAST_IRON_RADIATOR_BE.get(),
            (be, side) -> be.fluidHandler());
    }

    public static List<ItemStack> tabItems() {
        return List.of(new ItemStack(CAST_IRON_RADIATOR_ITEM.get()));
    }
}
