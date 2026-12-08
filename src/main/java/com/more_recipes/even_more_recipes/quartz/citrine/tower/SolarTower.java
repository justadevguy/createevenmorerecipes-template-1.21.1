package com.more_recipes.even_more_recipes.quartz.citrine.tower;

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
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Q7b: the Solar Tower. Heliostats (mirrors on a post, open sky above) report to a Solar Receiver within 16 blocks
 * horizontally and lower than it; the receiver heats the Basin or boiler on top of it by daylight. Guide: quartz.md.
 */
public final class SolarTower {

    public static final DeferredBlock<SolarReceiverBlock> SOLAR_RECEIVER = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "solar_receiver", SolarReceiverBlock::new,
        BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).mapColor(MapColor.COLOR_ORANGE)
            .sound(SoundType.NETHERITE_BLOCK).requiresCorrectToolForDrops().noOcclusion()
            .lightLevel(SolarReceiverBlock::lightLevel));
    public static final DeferredItem<BlockItem> SOLAR_RECEIVER_ITEM =
        CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(SOLAR_RECEIVER);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SolarReceiverBlockEntity>> SOLAR_RECEIVER_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("solar_receiver",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new SolarReceiverBlockEntity(SolarTower.SOLAR_RECEIVER_BE.get(), pos, state),
                SOLAR_RECEIVER.get()).build(null));

    public static final DeferredBlock<HeliostatBlock> HELIOSTAT = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "heliostat", HeliostatBlock::new,
        BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).mapColor(MapColor.METAL)
            .sound(SoundType.METAL).requiresCorrectToolForDrops().noOcclusion().strength(3.0f, 6.0f));
    public static final DeferredItem<BlockItem> HELIOSTAT_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(HELIOSTAT);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<HeliostatBlockEntity>> HELIOSTAT_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("heliostat",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new HeliostatBlockEntity(SolarTower.HELIOSTAT_BE.get(), pos, state),
                HELIOSTAT.get()).build(null));

    private SolarTower() {}

    /** Called from the mod constructor: loading the class adds the blocks, items and block entities. */
    public static void init() {}

    /** Called from the mod constructor: the receiver heats boilers like a Blaze Burner (Kindled 1, Seething 2). */
    public static void register(IEventBus modEventBus) {
        modEventBus.addListener((FMLCommonSetupEvent event) -> event.enqueueWork(() ->
            BoilerHeater.REGISTRY.register(SOLAR_RECEIVER.get(), (level, pos, state) -> {
                HeatLevel heat = state.getValue(BlazeBurnerBlock.HEAT_LEVEL);
                return heat == HeatLevel.SEETHING ? 2 : heat == HeatLevel.KINDLED ? 1 : BoilerHeater.NO_HEAT;
            })));
    }

    public static List<ItemStack> tabItems() {
        return List.of(HELIOSTAT_ITEM.toStack(), SOLAR_RECEIVER_ITEM.toStack());
    }
}
