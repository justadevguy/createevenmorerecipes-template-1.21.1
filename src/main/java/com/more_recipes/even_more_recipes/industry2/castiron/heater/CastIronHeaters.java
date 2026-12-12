package com.more_recipes.even_more_recipes.industry2.castiron.heater;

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

/** Industry II B: the Cast Iron Heat Exchanger, a solid-fuel heater that only gives Heated. */
public final class CastIronHeaters {

    public static final DeferredBlock<CastIronHeatExchangerBlock> HEAT_EXCHANGER = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "cast_iron_heat_exchanger", CastIronHeatExchangerBlock::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(4f, 8f).sound(SoundType.NETHERITE_BLOCK)
            .requiresCorrectToolForDrops().lightLevel(state -> CastIronHeatExchangerBlock.isLit(state) ? 10 : 0));
    public static final DeferredItem<BlockItem> HEAT_EXCHANGER_ITEM =
        CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(HEAT_EXCHANGER);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CastIronHeatExchangerBlockEntity>> HEAT_EXCHANGER_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("cast_iron_heat_exchanger", () -> BlockEntityType.Builder.of(
            (pos, state) -> new CastIronHeatExchangerBlockEntity(CastIronHeaters.HEAT_EXCHANGER_BE.get(), pos, state),
            HEAT_EXCHANGER.get()).build(null));

    private CastIronHeaters() {}

    public static void init() {}

    public static void commonSetup() {
        BoilerHeater.REGISTRY.register(HEAT_EXCHANGER.get(), (level, pos, state) ->
            state.getValue(BlazeBurnerBlock.HEAT_LEVEL) == HeatLevel.KINDLED ? 1 : BoilerHeater.NO_HEAT);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, HEAT_EXCHANGER_BE.get(), (be, side) -> be.itemHandler());
    }

    public static List<ItemStack> tabItems() {
        return List.of(HEAT_EXCHANGER_ITEM.toStack());
    }
}
