package com.more_recipes.even_more_recipes.industry.exchanger;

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

/** Registration of the Heat Exchanger (see {@link HeatExchangerBlockEntity}). */
public final class HeatExchangers {

    public static final DeferredBlock<HeatExchangerBlock> HEAT_EXCHANGER = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "heat_exchanger", HeatExchangerBlock::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(4f, 8f).sound(SoundType.NETHERITE_BLOCK)
            .requiresCorrectToolForDrops()
            .lightLevel(state -> HeatExchangerBlock.heatOf(state) == HeatLevel.SEETHING ? 13
                : HeatExchangerBlock.isLit(state) ? 10 : 0));
    public static final DeferredItem<BlockItem> HEAT_EXCHANGER_ITEM =
        CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(HEAT_EXCHANGER);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<HeatExchangerBlockEntity>> HEAT_EXCHANGER_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("heat_exchanger", () -> BlockEntityType.Builder.of(
            (pos, state) -> new HeatExchangerBlockEntity(HeatExchangers.HEAT_EXCHANGER_BE.get(), pos, state),
            HEAT_EXCHANGER.get()).build(null));

    private HeatExchangers() {}

    /** Called from the mod constructor: loading the class adds the block, item and block entity. */
    public static void init() {}

    /** In {@code commonSetup}'s {@code enqueueWork}: a boiler counts a Heated fuel (lava) as 1 and a Superheated one (Molten Blaze) as 2 heat. */
    public static void commonSetup() {
        BoilerHeater.REGISTRY.register(HEAT_EXCHANGER.get(), (level, pos, state) -> {
            HeatLevel heat = state.getValue(BlazeBurnerBlock.HEAT_LEVEL);
            return heat == HeatLevel.SEETHING ? 2 : heat == HeatLevel.KINDLED ? 1 : BoilerHeater.NO_HEAT;
        });
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        // Fuel: fill only, only fuels of the HeatExchangerFuel table (the tank's validator). Items: take only.
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, HEAT_EXCHANGER_BE.get(), (be, side) -> be.fluidHandler());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, HEAT_EXCHANGER_BE.get(), (be, side) -> be.itemHandler());
    }

    public static List<ItemStack> tabItems() {
        return List.of(HEAT_EXCHANGER_ITEM.toStack());
    }
}
