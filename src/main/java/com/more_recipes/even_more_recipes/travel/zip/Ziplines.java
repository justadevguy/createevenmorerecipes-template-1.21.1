package com.more_recipes.even_more_recipes.travel.zip;

import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.BLOCKS;
import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES;
import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.ITEMS;

import java.util.List;

import com.more_recipes.even_more_recipes.travel.Travel;
import com.simibubi.create.api.stress.BlockStressValues;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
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

/** Ziplines (guide/systems/fast-travel.md, chat 2): anchors, cables, the winch, brake, package runner and rides. */
public final class Ziplines {

    public static final String TEXT = "createevenmorerecipes.zipline.";
    public static final double WINCH_STRESS = 4;

    private static BlockBehaviour.Properties props() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).sound(SoundType.COPPER).strength(2.0f, 6.0f)
            .noOcclusion().requiresCorrectToolForDrops();
    }

    public static final DeferredBlock<CableAnchorBlock> ANCHOR =
        BLOCKS.registerBlock("cable_anchor", CableAnchorBlock::new, props());
    public static final DeferredBlock<CableWinchBlock> WINCH =
        BLOCKS.registerBlock("motorised_winch", CableWinchBlock::new, props());
    public static final DeferredBlock<ArrivalBrakeBlock> BRAKE =
        BLOCKS.registerBlock("arrival_brake", ArrivalBrakeBlock::new, props());
    public static final DeferredBlock<PackageRunnerBlock> RUNNER =
        BLOCKS.registerBlock("package_runner", PackageRunnerBlock::new, props());

    public static final DeferredBlock<CableJunctionBlock> JUNCTION =
        BLOCKS.registerBlock("cable_junction", CableJunctionBlock::new, props());
    public static final DeferredItem<BlockItem> JUNCTION_ITEM = ITEMS.registerSimpleBlockItem(JUNCTION);
    public static final DeferredItem<BlockItem> ANCHOR_ITEM = ITEMS.registerSimpleBlockItem(ANCHOR);
    public static final DeferredItem<BlockItem> WINCH_ITEM = ITEMS.registerSimpleBlockItem(WINCH);
    public static final DeferredItem<BlockItem> BRAKE_ITEM = ITEMS.registerSimpleBlockItem(BRAKE);
    public static final DeferredItem<BlockItem> RUNNER_ITEM = ITEMS.registerSimpleBlockItem(RUNNER);

    public static final DeferredItem<CableItem> ROPE_CABLE =
        ITEMS.registerItem("rope_cable", props -> new CableItem(props, false));
    public static final DeferredItem<CableItem> STEEL_CABLE =
        ITEMS.registerItem("steel_zip_cable", props -> new CableItem(props, true));
    public static final DeferredItem<PoweredPulleyItem> POWERED_PULLEY =
        ITEMS.registerItem("powered_pulley", PoweredPulleyItem::new, new Item.Properties().durability(256));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CableAnchorBlockEntity>> ANCHOR_BE =
        BLOCK_ENTITY_TYPES.register("cable_anchor", () -> BlockEntityType.Builder.of(
            (pos, state) -> new CableAnchorBlockEntity(Ziplines.ANCHOR_BE.get(), pos, state), ANCHOR.get(), JUNCTION.get())
            .build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CableWinchBlockEntity>> WINCH_BE =
        BLOCK_ENTITY_TYPES.register("motorised_winch", () -> BlockEntityType.Builder.of(
            (pos, state) -> new CableWinchBlockEntity(Ziplines.WINCH_BE.get(), pos, state), WINCH.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PackageRunnerBlockEntity>> RUNNER_BE =
        BLOCK_ENTITY_TYPES.register("package_runner", () -> BlockEntityType.Builder.of(
            (pos, state) -> new PackageRunnerBlockEntity(Ziplines.RUNNER_BE.get(), pos, state), RUNNER.get()).build(null));

    public static final DeferredHolder<EntityType<?>, EntityType<ZiplineRideEntity>> RIDE =
        Travel.ENTITIES.register("zipline_ride", () -> EntityType.Builder.<ZiplineRideEntity>of(ZiplineRideEntity::new,
                MobCategory.MISC)
            .sized(0.6f, 0.1f)
            .clientTrackingRange(10)
            .updateInterval(20)
            .build("zipline_ride"));

    private Ziplines() {}

    /**
     * Hooks {@code player} onto the line at the anchor at {@code pos}, heading the way they look. Server side; returns
     * whether a ride started.
     */
    public static boolean ride(Level level, BlockPos pos, Player player, ItemStack pulley, boolean powered) {
        if (player.isPassenger())
            return false;
        CableRoute route = CableRoute.find(level, pos, player.getLookAngle(), powered, false);
        if (route == null) {
            player.displayClientMessage(Component.translatable(TEXT + "no_ride"), true);
            return false;
        }
        ZiplineRideEntity.spawn(level, route, pulley.copy(), player);
        return true;
    }

    /** Loading the class here adds its blocks, items and block entity types to our registers in time. */
    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(Ziplines::registerCapabilities);
    }

    private static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, RUNNER_BE.get(), (be, side) -> be.exposed());
    }

    public static void commonSetup() {
        BlockStressValues.IMPACTS.register(WINCH.get(), () -> WINCH_STRESS);
    }

    public static List<DeferredItem<? extends Item>> tabItems() {
        return List.of(ANCHOR_ITEM, JUNCTION_ITEM, ROPE_CABLE, STEEL_CABLE, POWERED_PULLEY, WINCH_ITEM, BRAKE_ITEM, RUNNER_ITEM);
    }
}
