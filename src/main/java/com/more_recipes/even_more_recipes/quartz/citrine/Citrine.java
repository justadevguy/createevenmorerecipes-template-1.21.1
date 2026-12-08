package com.more_recipes.even_more_recipes.quartz.citrine;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.infrastructure.signals.Signals;
import com.simibubi.create.api.boiler.BoilerHeater;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Quartz update stage Q7a (Citrine): the Photocell, the Solar Concentrator (a sun-fed heater) and the Citrine Lens
 * that turns an Infrastructure Floodlight into a beam (see {@code guide/systems/quartz.md}).
 */
public final class Citrine {

    public static final DeferredBlock<PhotocellBlock> PHOTOCELL = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "photocell", PhotocellBlock::new,
        BlockBehaviour.Properties.ofFullCopy(Blocks.DAYLIGHT_DETECTOR).mapColor(MapColor.COLOR_YELLOW)
            .sound(SoundType.GLASS).strength(0.6f).noOcclusion());
    public static final DeferredItem<BlockItem> PHOTOCELL_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(PHOTOCELL);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PhotocellBlockEntity>> PHOTOCELL_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("photocell",
            () -> BlockEntityType.Builder.of((pos, state) -> new PhotocellBlockEntity(Citrine.PHOTOCELL_BE.get(), pos, state),
                PHOTOCELL.get()).build(null));

    public static final DeferredBlock<SolarConcentratorBlock> SOLAR_CONCENTRATOR = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "solar_concentrator", SolarConcentratorBlock::new,
        BlockBehaviour.Properties.ofFullCopy(Blocks.COPPER_BLOCK).mapColor(MapColor.COLOR_YELLOW)
            .sound(SoundType.NETHERITE_BLOCK).requiresCorrectToolForDrops()
            .lightLevel(state -> SolarConcentratorBlock.isLit(state) ? 9 : 0));
    public static final DeferredItem<BlockItem> SOLAR_CONCENTRATOR_ITEM =
        CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(SOLAR_CONCENTRATOR);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SolarConcentratorBlockEntity>> SOLAR_CONCENTRATOR_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("solar_concentrator",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new SolarConcentratorBlockEntity(Citrine.SOLAR_CONCENTRATOR_BE.get(), pos, state),
                SOLAR_CONCENTRATOR.get()).build(null));

    public static final DeferredItem<CitrineLensItem> CITRINE_LENS = CreateEvenMoreRecipes.ITEMS.registerItem(
        "citrine_lens", CitrineLensItem::new, new Item.Properties().stacksTo(16));

    /** The Floodlight's block entity: it holds the fitted lens and the light blocks of its beam. */
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FloodlightLensBlockEntity>> FLOODLIGHT_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("floodlight",
            () -> BlockEntityType.Builder.of((pos, state) -> new FloodlightLensBlockEntity(Citrine.FLOODLIGHT_BE.get(), pos, state),
                Signals.FLOODLIGHT.get()).build(null));

    private Citrine() {}

    /** Loading the class adds the blocks, items and block entity types to our registers. */
    public static void init() {}

    /** Common setup, inside {@code enqueueWork}: a lit Solar Concentrator heats a boiler like a Kindled Blaze Burner. */
    public static void commonSetup() {
        BoilerHeater.REGISTRY.register(SOLAR_CONCENTRATOR.get(),
            (level, pos, state) -> state.getValue(BlazeBurnerBlock.HEAT_LEVEL) == HeatLevel.KINDLED ? 1 : BoilerHeater.NO_HEAT);
    }

    public static List<ItemStack> tabItems() {
        return List.of(new ItemStack(PHOTOCELL_ITEM.get()), new ItemStack(SOLAR_CONCENTRATOR_ITEM.get()),
            new ItemStack(CITRINE_LENS.get()));
    }
}
