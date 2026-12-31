package com.more_recipes.even_more_recipes.travel.walk;

import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.BLOCKS;
import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES;
import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.ITEMS;

import java.util.List;
import java.util.Map;

import com.more_recipes.even_more_recipes.travel.Travel;
import com.simibubi.create.api.stress.BlockStressValues;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/** Fast Travel chat 8: walkways, escalator, paternoster, passenger tube, slide pole and spiral chute. */
public final class Walks {

    public static final String TEXT = "createevenmorerecipes.walk.";

    private static BlockBehaviour.Properties props() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).sound(SoundType.COPPER).strength(2.0f, 6.0f)
            .noOcclusion().requiresCorrectToolForDrops();
    }

    public static final DeferredBlock<WalkwayBlock> WALKWAY =
        BLOCKS.registerBlock("moving_walkway", p -> new WalkwayBlock(p, 320, 0.4), props());
    public static final DeferredBlock<WalkwayBlock> EXPRESS_WALKWAY =
        BLOCKS.registerBlock("express_walkway", p -> new WalkwayBlock(p, 160, 0.8), props());
    public static final DeferredBlock<EscalatorBlock> ESCALATOR =
        BLOCKS.registerBlock("escalator", p -> new EscalatorBlock(p, 320, 0.3), props());
    public static final DeferredBlock<PaternosterBlock> PATERNOSTER =
        BLOCKS.registerBlock("paternoster_lift", PaternosterBlock::new, props());
    public static final DeferredBlock<PassengerTubeBlock> TUBE = BLOCKS.registerBlock("passenger_tube",
        PassengerTubeBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.NONE).sound(SoundType.GLASS)
            .strength(1.0f, 3.0f).noOcclusion().isSuffocating((s, l, p) -> false).isViewBlocking((s, l, p) -> false));
    public static final DeferredBlock<TubeStationBlock> TUBE_STATION =
        BLOCKS.registerBlock("tube_station", TubeStationBlock::new, props());
    public static final DeferredBlock<SlidePoleBlock> POLE =
        BLOCKS.registerBlock("slide_pole", SlidePoleBlock::new, props());
    public static final DeferredBlock<SpiralChuteBlock> CHUTE =
        BLOCKS.registerBlock("spiral_chute", SpiralChuteBlock::new, props());

    private static final List<DeferredItem<BlockItem>> BLOCK_ITEMS = List.of(
        ITEMS.registerSimpleBlockItem(WALKWAY), ITEMS.registerSimpleBlockItem(EXPRESS_WALKWAY),
        ITEMS.registerSimpleBlockItem(ESCALATOR), ITEMS.registerSimpleBlockItem(PATERNOSTER),
        ITEMS.registerSimpleBlockItem(TUBE), ITEMS.registerSimpleBlockItem(TUBE_STATION),
        ITEMS.registerSimpleBlockItem(POLE), ITEMS.registerSimpleBlockItem(CHUTE));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FlowBlockEntity>> WALKWAY_BE =
        BLOCK_ENTITY_TYPES.register("moving_walkway", () -> BlockEntityType.Builder.of(
            (pos, state) -> new FlowBlockEntity(Walks.WALKWAY_BE.get(), pos, state),
            WALKWAY.get(), EXPRESS_WALKWAY.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FlowBlockEntity>> ESCALATOR_BE =
        BLOCK_ENTITY_TYPES.register("escalator", () -> BlockEntityType.Builder.<FlowBlockEntity>of(
            (pos, state) -> new EscalatorBlockEntity(Walks.ESCALATOR_BE.get(), pos, state), ESCALATOR.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FlowBlockEntity>> PATERNOSTER_BE =
        BLOCK_ENTITY_TYPES.register("paternoster_lift", () -> BlockEntityType.Builder.of(
            (pos, state) -> new FlowBlockEntity(Walks.PATERNOSTER_BE.get(), pos, state), PATERNOSTER.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TubeStationBlockEntity>> TUBE_STATION_BE =
        BLOCK_ENTITY_TYPES.register("tube_station", () -> BlockEntityType.Builder.of(
            (pos, state) -> new TubeStationBlockEntity(Walks.TUBE_STATION_BE.get(), pos, state), TUBE_STATION.get())
            .build(null));

    public static final DeferredHolder<EntityType<?>, EntityType<TubeRideEntity>> TUBE_RIDE =
        Travel.ENTITIES.register("tube_ride", () -> EntityType.Builder.<TubeRideEntity>of(TubeRideEntity::new, MobCategory.MISC)
            .sized(0.6f, 0.1f)
            .clientTrackingRange(10)
            .updateInterval(20)
            .build("tube_ride"));

    private Walks() {}

    /** Loading the class adds the blocks, items and entity to our registers. */
    public static void init() {}

    public static void commonSetup() {
        Map<DeferredBlock<? extends Block>, Double> stress = Map.of(WALKWAY, 1.0, EXPRESS_WALKWAY, 4.0, ESCALATOR, 2.0,
            PATERNOSTER, 2.0, TUBE_STATION, 8.0);
        stress.forEach((block, impact) -> BlockStressValues.IMPACTS.register(block.get(), () -> impact));
    }

    public static List<DeferredItem<? extends Item>> tabItems() {
        return List.copyOf(BLOCK_ITEMS);
    }
}
