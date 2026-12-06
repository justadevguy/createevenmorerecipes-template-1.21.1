package com.more_recipes.even_more_recipes.foundry.pyrometer;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.api.registry.CreateRegistries;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Foundry stage F10: the Pyrometer, a dial plate that reads a {@code TemperatureSource} (see {@code guide/systems/foundry.md}). */
public final class Pyrometers {

    public static final DeferredBlock<PyrometerBlock> PYROMETER = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "pyrometer", PyrometerBlock::new,
        BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).mapColor(MapColor.COLOR_GRAY)
            .sound(SoundType.NETHERITE_BLOCK).strength(1.5f, 6.0f).noOcclusion()
            .lightLevel(state -> PyrometerBlock.LIGHT[state.getValue(PyrometerBlock.BAND)]));
    public static final DeferredItem<BlockItem> PYROMETER_ITEM =
        CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(PYROMETER);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PyrometerBlockEntity>> PYROMETER_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("pyrometer",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new PyrometerBlockEntity(Pyrometers.PYROMETER_BE.get(), pos, state),
                PYROMETER.get()).build(null));

    public static final DeferredRegister<DisplaySource> DISPLAY_SOURCES =
        DeferredRegister.create(CreateRegistries.DISPLAY_SOURCE, CreateEvenMoreRecipes.MODID);
    public static final DeferredHolder<DisplaySource, PyrometerDisplaySource> PYROMETER_DISPLAY_SOURCE =
        DISPLAY_SOURCES.register("pyrometer", PyrometerDisplaySource::new);

    private Pyrometers() {}

    /** Loading the class adds the block, item and block entity type to our registers. */
    public static void init() {}

    public static void register(IEventBus modEventBus) {
        DISPLAY_SOURCES.register(modEventBus);
    }

    /** Common setup, inside {@code enqueueWork}. */
    public static void commonSetup() {
        DisplaySource.BY_BLOCK.add(PYROMETER.get(), PYROMETER_DISPLAY_SOURCE.get());
    }

    public static void tabItems(List<ItemStack> items) {
        items.add(new ItemStack(PYROMETER_ITEM.get()));
    }
}
