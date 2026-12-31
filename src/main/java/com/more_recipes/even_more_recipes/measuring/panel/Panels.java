package com.more_recipes.even_more_recipes.measuring.panel;

import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.BLOCKS;
import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES;
import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.ITEMS;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Registration of the wall panels and the Calibration Key (Measuring Blocks, chats 2 to 5). */
public final class Panels {

    private static final DeferredRegister.DataComponents COMPONENTS =
        DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, CreateEvenMoreRecipes.MODID);

    /** The source a Calibration Key has picked up. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<GlobalPos>> LINK_TARGET =
        COMPONENTS.registerComponentType("link_target",
            b -> b.persistent(GlobalPos.CODEC).networkSynchronized(GlobalPos.STREAM_CODEC));

    /** The sources a Surveyor's Tablet reads. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<List<GlobalPos>>> SURVEY_TARGETS =
        COMPONENTS.registerComponentType("survey_targets", b -> b.persistent(GlobalPos.CODEC.listOf())
            .networkSynchronized(GlobalPos.STREAM_CODEC.apply(ByteBufCodecs.list())));

    public static final DeferredItem<SurveyorTabletItem> SURVEYOR_TABLET =
        ITEMS.registerItem("surveyor_tablet", SurveyorTabletItem::new, new Item.Properties().stacksTo(1));

    /** The decor set: plates that only look like instruments. */
    public static final List<DeferredItem<BlockItem>> DECOR = java.util.stream.Stream
        .of("dial_face_plate", "control_panel_plate", "switch_panel_plate", "lamp_panel_plate", "gauge_cluster_plate")
        .map(Panels::decor).toList();

    public static final DeferredItem<CalibrationKeyItem> CALIBRATION_KEY =
        ITEMS.registerItem("calibration_key", CalibrationKeyItem::new, new Item.Properties().stacksTo(1));

    /** One panel: block, item and block entity type. */
    public record Panel(DeferredBlock<PanelBlock> block, DeferredItem<BlockItem> item,
                        DeferredHolder<BlockEntityType<?>, BlockEntityType<? extends PanelBlockEntity>> type) {}

    private static final List<Panel> ALL = new ArrayList<>();

    public static final Panel PEAK_HOLD_DIAL = panel("peak_hold_dial", PeakHoldDialBlockEntity::new);
    public static final Panel INSTRUMENT_PANEL = panel("instrument_panel", InstrumentPanelBlockEntity::new);
    public static final Panel BIG_DIGIT_DISPLAY = panel("big_digit_display", BigDigitDisplayBlockEntity::new);
    public static final Panel ANNUNCIATOR = panel("annunciator", AnnunciatorBlockEntity::new);
    public static final Panel REMOTE_DIAL = panel("remote_dial", RemoteDialBlockEntity::new);
    public static final Panel RATE_METER = panel("rate_meter", RateMeterBlockEntity::new);
    public static final Panel ITEM_TOTALIZER = panel("item_totalizer", ItemTotalizerBlockEntity::new);
    public static final Panel IDLE_MONITOR = panel("idle_monitor", IdleMonitorBlockEntity::new);
    public static final Panel JAM_DETECTOR = panel("jam_detector", JamDetectorBlockEntity::new);
    public static final Panel LIGHT_METER = panel("light_meter", LightMeterBlockEntity::new);
    public static final Panel ALTIMETER = panel("altimeter", AltimeterBlockEntity::new);
    public static final Panel RANGEFINDER = panel("rangefinder", RangefinderBlockEntity::new);
    public static final Panel ENTITY_RADAR = panel("entity_radar", EntityRadarBlockEntity::new);
    public static final Panel CROP_METER = panel("crop_meter", CropMeterBlockEntity::new);
    public static final Panel TICK_METER = panel("tick_meter", TickMeterBlockEntity::new);
    public static final Panel DAY_MOON_DIAL = panel("day_moon_dial", DayMoonDialBlockEntity::new);
    public static final Panel XP_METER = panel("xp_meter", XpMeterBlockEntity::new);
    public static final Panel APIARY_METER = panel("apiary_meter", ApiaryMeterBlockEntity::new);
    public static final Panel COMPRESSED_ENTITY_RADAR =
        panel("compressed_entity_radar", CompressedEntityRadarBlockEntity::new);
    public static final Panel COMPRESSED_RANGEFINDER =
        panel("compressed_rangefinder", CompressedRangefinderBlockEntity::new);

    private static DeferredItem<BlockItem> decor(String name) {
        return ITEMS.registerSimpleBlockItem(BLOCKS.registerBlock(name, DecorPlateBlock::new,
            BlockBehaviour.Properties.ofFullCopy(Blocks.ANDESITE).mapColor(MapColor.PODZOL).noOcclusion()));
    }

    private interface Factory {
        PanelBlockEntity create(BlockEntityType<?> type, BlockPos pos, BlockState state);
    }

    private static Panel panel(String name, Factory factory) {
        @SuppressWarnings("unchecked")
        DeferredHolder<BlockEntityType<?>, BlockEntityType<? extends PanelBlockEntity>>[] holder = new DeferredHolder[1];
        DeferredBlock<PanelBlock> block = BLOCKS.registerBlock(name, p -> new PanelBlock(p, () -> holder[0].get()),
            BlockBehaviour.Properties.ofFullCopy(Blocks.ANDESITE).mapColor(MapColor.PODZOL).noOcclusion());
        DeferredItem<BlockItem> item = ITEMS.registerSimpleBlockItem(block);
        holder[0] = BLOCK_ENTITY_TYPES.register(name, () -> BlockEntityType.Builder
            .of((pos, state) -> factory.create(holder[0].get(), pos, state), block.get()).build(null));
        Panel panel = new Panel(block, item, holder[0]);
        ALL.add(panel);
        return panel;
    }

    public static List<Panel> all() {
        return ALL;
    }

    private Panels() {}

    public static void register(IEventBus modEventBus) {
        COMPONENTS.register(modEventBus);
        modEventBus.addListener(PanelPackets::register);
    }
}
