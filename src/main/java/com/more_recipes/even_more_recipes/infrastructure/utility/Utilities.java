package com.more_recipes.even_more_recipes.infrastructure.utility;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.simibubi.create.api.boiler.BoilerHeater;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;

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
 * Infrastructure stage I5, Cast Iron Utilities: the Floor Drain, the Cast Iron Anvil, the Incinerator and the (Bronze)
 * Steam Vent. See {@code guide/systems/infrastructure.md}.
 */
public final class Utilities {

    public static final DeferredBlock<FloorDrainBlock> FLOOR_DRAIN = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "floor_drain", FloorDrainBlock::new,
        BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).mapColor(MapColor.COLOR_GRAY)
            .sound(SoundType.NETHERITE_BLOCK).strength(4.0f, 6.0f).requiresCorrectToolForDrops().dynamicShape());
    public static final DeferredItem<BlockItem> FLOOR_DRAIN_ITEM =
        CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(FLOOR_DRAIN);

    public static final DeferredBlock<CastIronAnvilBlock> CAST_IRON_ANVIL = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "cast_iron_anvil", CastIronAnvilBlock::new,
        BlockBehaviour.Properties.ofFullCopy(Blocks.ANVIL).mapColor(MapColor.COLOR_GRAY));
    public static final DeferredItem<BlockItem> CAST_IRON_ANVIL_ITEM =
        CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(CAST_IRON_ANVIL);

    public static final DeferredBlock<IncineratorBlock> INCINERATOR = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "incinerator", IncineratorBlock::new,
        BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).mapColor(MapColor.COLOR_GRAY)
            .sound(SoundType.NETHERITE_BLOCK).strength(4.0f, 6.0f).requiresCorrectToolForDrops()
            .lightLevel(state -> IncineratorBlock.isLit(state) ? 13 : 0));
    public static final DeferredItem<BlockItem> INCINERATOR_ITEM =
        CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(INCINERATOR);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<IncineratorBlockEntity>> INCINERATOR_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("incinerator",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new IncineratorBlockEntity(Utilities.INCINERATOR_BE.get(), pos, state),
                INCINERATOR.get()).build(null));

    public static final DeferredBlock<SteamVentBlock> STEAM_VENT = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "steam_vent", SteamVentBlock::new,
        BlockBehaviour.Properties.ofFullCopy(Blocks.COPPER_BLOCK).mapColor(MapColor.COLOR_ORANGE)
            .sound(SoundType.COPPER).strength(3.5f, 6.0f).requiresCorrectToolForDrops());
    public static final DeferredItem<BlockItem> STEAM_VENT_ITEM =
        CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(STEAM_VENT);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SteamVentBlockEntity>> STEAM_VENT_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("steam_vent",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new SteamVentBlockEntity(Utilities.STEAM_VENT_BE.get(), pos, state),
                STEAM_VENT.get()).build(null));

    private Utilities() {}

    /** Loading the class adds the blocks, items and block entity types to our registers. */
    public static void init() {}

    /** Common setup, inside {@code enqueueWork}: a burning Incinerator heats a boiler like a Kindled Blaze Burner (1). */
    public static void commonSetup() {
        BoilerHeater.REGISTRY.register(INCINERATOR.get(), (level, pos, state) ->
            IncineratorBlock.isLit(state) ? 1 : BoilerHeater.NO_HEAT);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, INCINERATOR_BE.get(), (be, side) -> be.itemHandler());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, INCINERATOR_BE.get(), (be, side) -> be.fluidHandler());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, STEAM_VENT_BE.get(),
            (be, side) -> side == net.minecraft.core.Direction.UP ? null : be.fluidHandler());
    }

    public static void tabItems(List<ItemStack> items) {
        items.add(new ItemStack(FLOOR_DRAIN_ITEM.get()));
        items.add(new ItemStack(CAST_IRON_ANVIL_ITEM.get()));
        items.add(new ItemStack(INCINERATOR_ITEM.get()));
        items.add(new ItemStack(STEAM_VENT_ITEM.get()));
    }

    /** Create's heat property of the block, as a Basin sees it. */
    static HeatLevel heatOf(net.minecraft.world.level.block.state.BlockState state) {
        return BlazeBurnerBlock.getHeatLevelOf(state);
    }
}
