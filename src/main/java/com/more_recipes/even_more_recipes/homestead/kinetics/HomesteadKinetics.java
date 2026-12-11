package com.more_recipes.even_more_recipes.homestead.kinetics;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.simibubi.create.api.stress.BlockStressValues;
import com.simibubi.create.foundation.data.BlockStateGen;
import com.simibubi.create.foundation.data.SharedProperties;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * H2 Rustic Kinetics: Counterweight Winch, Undershot Paddle Wheel, Canvas Windmill Sail,
 * Wind Vane, and Rope Drive Pulley.
 */
public final class HomesteadKinetics {

    private HomesteadKinetics() {}

    public static final DeferredBlock<CounterweightWinchBlock> COUNTERWEIGHT_WINCH =
        CreateEvenMoreRecipes.BLOCKS.register("counterweight_winch",
            () -> new CounterweightWinchBlock(BlockBehaviour.Properties.of()
                .mapColor(MapColor.WOOD).strength(2.5f).sound(SoundType.WOOD).noOcclusion()));
    public static final DeferredItem<BlockItem> COUNTERWEIGHT_WINCH_ITEM =
        CreateEvenMoreRecipes.ITEMS.register("counterweight_winch",
            () -> new BlockItem(COUNTERWEIGHT_WINCH.get(), new Item.Properties()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CounterweightWinchBlockEntity>> COUNTERWEIGHT_WINCH_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("counterweight_winch",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new CounterweightWinchBlockEntity(HomesteadKinetics.COUNTERWEIGHT_WINCH_BE.get(), pos, state),
                COUNTERWEIGHT_WINCH.get()).build(null));

    public static final DeferredBlock<UndershotPaddleWheelBlock> UNDERSHOT_PADDLE_WHEEL =
        CreateEvenMoreRecipes.BLOCKS.register("undershot_paddle_wheel",
            () -> new UndershotPaddleWheelBlock(BlockBehaviour.Properties.of()
                .mapColor(MapColor.WOOD).strength(2.0f).sound(SoundType.WOOD).noOcclusion()));
    public static final DeferredItem<BlockItem> UNDERSHOT_PADDLE_WHEEL_ITEM =
        CreateEvenMoreRecipes.ITEMS.register("undershot_paddle_wheel",
            () -> new BlockItem(UNDERSHOT_PADDLE_WHEEL.get(), new Item.Properties()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<UndershotPaddleWheelBlockEntity>> UNDERSHOT_PADDLE_WHEEL_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("undershot_paddle_wheel",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new UndershotPaddleWheelBlockEntity(HomesteadKinetics.UNDERSHOT_PADDLE_WHEEL_BE.get(), pos, state),
                UNDERSHOT_PADDLE_WHEEL.get()).build(null));

    public static final DeferredBlock<CanvasSailBlock> CANVAS_WINDMILL_SAIL =
        CreateEvenMoreRecipes.BLOCKS.register("canvas_windmill_sail",
            () -> new CanvasSailBlock(BlockBehaviour.Properties.of()
                .mapColor(MapColor.WOOL).strength(1.0f).sound(SoundType.WOOL).noOcclusion()));
    public static final DeferredItem<BlockItem> CANVAS_WINDMILL_SAIL_ITEM =
        CreateEvenMoreRecipes.ITEMS.register("canvas_windmill_sail",
            () -> new BlockItem(CANVAS_WINDMILL_SAIL.get(), new Item.Properties()));

    public static final DeferredBlock<WindVaneBlock> WIND_VANE =
        CreateEvenMoreRecipes.BLOCKS.register("wind_vane",
            () -> new WindVaneBlock(BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL).strength(1.5f).sound(SoundType.COPPER).noOcclusion()));
    public static final DeferredItem<BlockItem> WIND_VANE_ITEM =
        CreateEvenMoreRecipes.ITEMS.register("wind_vane",
            () -> new BlockItem(WIND_VANE.get(), new Item.Properties()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WindVaneBlockEntity>> WIND_VANE_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("wind_vane",
            () -> BlockEntityType.Builder.of(WindVaneBlockEntity::new, WIND_VANE.get()).build(null));

    public static final DeferredBlock<RopeDrivePulleyBlock> ROPE_DRIVE_PULLEY =
        CreateEvenMoreRecipes.BLOCKS.register("rope_drive_pulley",
            () -> new RopeDrivePulleyBlock(BlockBehaviour.Properties.of()
                .mapColor(MapColor.WOOD).strength(2.0f).sound(SoundType.WOOD).noOcclusion()));
    public static final DeferredItem<BlockItem> ROPE_DRIVE_PULLEY_ITEM =
        CreateEvenMoreRecipes.ITEMS.register("rope_drive_pulley",
            () -> new BlockItem(ROPE_DRIVE_PULLEY.get(), new Item.Properties()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RopeDrivePulleyBlockEntity>> ROPE_DRIVE_PULLEY_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("rope_drive_pulley",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new RopeDrivePulleyBlockEntity(HomesteadKinetics.ROPE_DRIVE_PULLEY_BE.get(), pos, state),
                ROPE_DRIVE_PULLEY.get()).build(null));

    public static void init() {}

    public static void commonSetup() {
        BlockStressValues.IMPACTS.register(COUNTERWEIGHT_WINCH.get(), () -> 4.0);
        BlockStressValues.CAPACITIES.register(COUNTERWEIGHT_WINCH.get(), () -> 16.0);
        BlockStressValues.CAPACITIES.register(UNDERSHOT_PADDLE_WHEEL.get(), () -> 16.0);
        BlockStressValues.IMPACTS.register(ROPE_DRIVE_PULLEY.get(), () -> 1.0);
    }

    public static void tabItems(List<ItemStack> items) {
        items.add(COUNTERWEIGHT_WINCH_ITEM.toStack());
        items.add(UNDERSHOT_PADDLE_WHEEL_ITEM.toStack());
        items.add(CANVAS_WINDMILL_SAIL_ITEM.toStack());
        items.add(WIND_VANE_ITEM.toStack());
        items.add(ROPE_DRIVE_PULLEY_ITEM.toStack());
    }
}
