package com.more_recipes.even_more_recipes.travel.rope;

import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.BLOCKS;
import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES;
import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.ITEMS;

import java.util.List;

import com.more_recipes.even_more_recipes.travel.Travel;
import com.simibubi.create.api.stress.BlockStressValues;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/** Ropeways (guide/systems/fast-travel.md, chat 3): the Drive Station, Support Tower and the four carriers. */
public final class Ropeways {

    public static final String TEXT = "createevenmorerecipes.ropeway.";
    public static final double DRIVE_STRESS = 8;

    private static BlockBehaviour.Properties props() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).sound(SoundType.COPPER).strength(2.0f, 6.0f)
            .noOcclusion().requiresCorrectToolForDrops();
    }

    public static final DeferredBlock<RopewayDriveBlock> DRIVE =
        BLOCKS.registerBlock("ropeway_drive_station", RopewayDriveBlock::new, props());
    public static final DeferredBlock<SupportTowerBlock> TOWER =
        BLOCKS.registerBlock("support_tower", SupportTowerBlock::new, props());

    public static final DeferredBlock<CompressedRopewayDriveBlock> COMPRESSED_DRIVE =
        BLOCKS.registerBlock("compressed_ropeway_drive_station", CompressedRopewayDriveBlock::new, props());
    public static final DeferredBlock<RopewayMidStationBlock> MID_STATION =
        BLOCKS.registerBlock("ropeway_mid_station", RopewayMidStationBlock::new, props());

    public static final DeferredItem<BlockItem> COMPRESSED_DRIVE_ITEM = ITEMS.registerSimpleBlockItem(COMPRESSED_DRIVE);
    public static final DeferredItem<BlockItem> MID_STATION_ITEM = ITEMS.registerSimpleBlockItem(MID_STATION);
    public static final DeferredItem<BlockItem> DRIVE_ITEM = ITEMS.registerSimpleBlockItem(DRIVE);
    public static final DeferredItem<BlockItem> TOWER_ITEM = ITEMS.registerSimpleBlockItem(TOWER);

    public static final DeferredItem<CarrierItem> CHAIRLIFT = carrier(CarrierTier.CHAIRLIFT);
    public static final DeferredItem<CarrierItem> GONDOLA = carrier(CarrierTier.GONDOLA);
    public static final DeferredItem<CarrierItem> CARGO_BUCKET = carrier(CarrierTier.CARGO_BUCKET);
    public static final DeferredItem<CarrierItem> EXPRESS_GONDOLA = carrier(CarrierTier.EXPRESS);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RopewayDriveBlockEntity>> DRIVE_BE =
        BLOCK_ENTITY_TYPES.register("ropeway_drive_station", () -> BlockEntityType.Builder.of(
            (pos, state) -> new RopewayDriveBlockEntity(Ropeways.DRIVE_BE.get(), pos, state), DRIVE.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RopewayDriveBlockEntity>> COMPRESSED_DRIVE_BE =
        BLOCK_ENTITY_TYPES.register("compressed_ropeway_drive_station", () -> BlockEntityType.Builder.of(
            (pos, state) -> new RopewayDriveBlockEntity(Ropeways.COMPRESSED_DRIVE_BE.get(), pos, state),
            COMPRESSED_DRIVE.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SupportTowerBlockEntity>> TOWER_BE =
        BLOCK_ENTITY_TYPES.register("support_tower", () -> BlockEntityType.Builder.of(
            (pos, state) -> new SupportTowerBlockEntity(Ropeways.TOWER_BE.get(), pos, state), TOWER.get(), MID_STATION.get())
            .build(null));

    public static final DeferredHolder<EntityType<?>, EntityType<RopewayCarEntity>> CAR =
        Travel.ENTITIES.register("ropeway_car", () -> EntityType.Builder.<RopewayCarEntity>of(RopewayCarEntity::new,
                MobCategory.MISC)
            .sized(0.6f, 0.1f)
            .clientTrackingRange(10)
            .updateInterval(20)
            .build("ropeway_car"));

    private Ropeways() {}

    private static DeferredItem<CarrierItem> carrier(CarrierTier tier) {
        return ITEMS.registerItem(tier.id, props -> new CarrierItem(props, tier), new Item.Properties().stacksTo(16));
    }

    /** Loading the class here adds its blocks, items and block entity types to our registers in time. */
    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(Ropeways::registerCapabilities);
    }

    private static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, DRIVE_BE.get(), (be, side) -> be.exposed());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, COMPRESSED_DRIVE_BE.get(), (be, side) -> be.exposed());
    }

    public static void commonSetup() {
        BlockStressValues.IMPACTS.register(DRIVE.get(), () -> DRIVE_STRESS);
        BlockStressValues.IMPACTS.register(COMPRESSED_DRIVE.get(), () -> DRIVE_STRESS * 2);
    }

    public static List<DeferredItem<? extends Item>> tabItems() {
        return List.of(DRIVE_ITEM, COMPRESSED_DRIVE_ITEM, TOWER_ITEM, MID_STATION_ITEM, CHAIRLIFT, GONDOLA, CARGO_BUCKET, EXPRESS_GONDOLA);
    }
}
