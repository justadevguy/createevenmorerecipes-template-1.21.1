package com.more_recipes.even_more_recipes.fluids.sprayer;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.simibubi.create.api.behaviour.movement.MovementBehaviour;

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

/** Holder of the Liquid Sprayer / Contraption Paver. */
public final class LiquidSprayers {

    public static final DeferredBlock<LiquidSprayerBlock> LIQUID_SPRAYER =
        CreateEvenMoreRecipes.BLOCKS.registerBlock("liquid_sprayer", LiquidSprayerBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(3.0f, 6.0f)
                .sound(SoundType.METAL).noOcclusion());
    public static final DeferredItem<BlockItem> ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(LIQUID_SPRAYER);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<LiquidSprayerBlockEntity>> BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("liquid_sprayer", () -> BlockEntityType.Builder.of(
            (pos, state) -> new LiquidSprayerBlockEntity(LiquidSprayers.BE.get(), pos, state), LIQUID_SPRAYER.get()).build(null));

    private LiquidSprayers() {}

    public static void init() {}

    public static void commonSetup() {
        MovementBehaviour.REGISTRY.register(LIQUID_SPRAYER.get(), new LiquidSprayerMovementBehaviour());
        // Bitumen and Varnish work on solid blocks: a block touching the nozzle must not be pulled in by a piston pushing along it.
        com.simibubi.create.api.contraption.BlockMovementChecks.registerNotSupportiveCheck((state, direction) ->
            state.is(LIQUID_SPRAYER.get()) && state.getValue(LiquidSprayerBlock.FACING) == direction
                ? com.simibubi.create.api.contraption.BlockMovementChecks.CheckResult.SUCCESS
                : com.simibubi.create.api.contraption.BlockMovementChecks.CheckResult.PASS);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, BE.get(), LiquidSprayerBlockEntity::fluidHandler);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, BE.get(), (be, side) -> be.itemHandler());
    }

    public static List<ItemStack> tabItems() {
        return List.of(ITEM.toStack());
    }
}
