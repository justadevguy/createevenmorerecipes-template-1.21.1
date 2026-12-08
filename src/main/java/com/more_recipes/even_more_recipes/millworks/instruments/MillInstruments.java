package com.more_recipes.even_more_recipes.millworks.instruments;

import java.util.List;
import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.api.registry.CreateRegistries;
import com.simibubi.create.api.stress.BlockStressValues;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.items.wrapper.InvWrapper;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Millworks stage M9: the Instruments (see {@code guide/systems/millworks.md}). Tower Clock, Engine Order Telegraph, Weather
 * Vane, Anemometer, Barometer, Feeding Trough and Bronze Handwheel.
 */
public final class MillInstruments {

    // Cast Iron: the Pyrometer's plating. Bronze: copper sounds.
    private static BlockBehaviour.Properties castIron() {
        return BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).mapColor(MapColor.COLOR_GRAY)
            .sound(SoundType.NETHERITE_BLOCK).strength(2.0f, 6.0f).noOcclusion();
    }

    private static BlockBehaviour.Properties bronze() {
        return BlockBehaviour.Properties.ofFullCopy(Blocks.COPPER_BLOCK).mapColor(MapColor.COLOR_ORANGE)
            .sound(SoundType.COPPER).strength(2.0f, 6.0f).noOcclusion();
    }

    public static final DeferredBlock<TowerClockBlock> TOWER_CLOCK =
        CreateEvenMoreRecipes.BLOCKS.registerBlock("tower_clock", TowerClockBlock::new, castIron());
    public static final DeferredBlock<EngineOrderTelegraphBlock> ENGINE_ORDER_TELEGRAPH =
        CreateEvenMoreRecipes.BLOCKS.registerBlock("engine_order_telegraph", EngineOrderTelegraphBlock::new, bronze());
    public static final DeferredBlock<WeatherVaneBlock> WEATHER_VANE =
        CreateEvenMoreRecipes.BLOCKS.registerBlock("weather_vane", WeatherVaneBlock::new, bronze());
    public static final DeferredBlock<AnemometerBlock> ANEMOMETER =
        CreateEvenMoreRecipes.BLOCKS.registerBlock("anemometer", AnemometerBlock::new, bronze());
    public static final DeferredBlock<BarometerBlock> BAROMETER =
        CreateEvenMoreRecipes.BLOCKS.registerBlock("barometer", BarometerBlock::new, bronze());
    public static final DeferredBlock<FeedingTroughBlock> FEEDING_TROUGH =
        CreateEvenMoreRecipes.BLOCKS.registerBlock("feeding_trough", FeedingTroughBlock::new, castIron());
    public static final DeferredBlock<BronzeHandwheelBlock> BRONZE_HANDWHEEL =
        CreateEvenMoreRecipes.BLOCKS.registerBlock("bronze_handwheel", BronzeHandwheelBlock::new, bronze());

    public static final DeferredItem<BlockItem> TOWER_CLOCK_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(TOWER_CLOCK);
    public static final DeferredItem<BlockItem> ENGINE_ORDER_TELEGRAPH_ITEM =
        CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(ENGINE_ORDER_TELEGRAPH);
    public static final DeferredItem<BlockItem> WEATHER_VANE_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(WEATHER_VANE);
    public static final DeferredItem<BlockItem> ANEMOMETER_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(ANEMOMETER);
    public static final DeferredItem<BlockItem> BAROMETER_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(BAROMETER);
    public static final DeferredItem<BlockItem> FEEDING_TROUGH_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(FEEDING_TROUGH);
    public static final DeferredItem<BlockItem> BRONZE_HANDWHEEL_ITEM =
        CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(BRONZE_HANDWHEEL);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TowerClockBlockEntity>> TOWER_CLOCK_BE =
        be("tower_clock", TowerClockBlockEntity::new, TOWER_CLOCK);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<EngineOrderTelegraphBlockEntity>> ENGINE_ORDER_TELEGRAPH_BE =
        be("engine_order_telegraph", EngineOrderTelegraphBlockEntity::new, ENGINE_ORDER_TELEGRAPH);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WeatherVaneBlockEntity>> WEATHER_VANE_BE =
        be("weather_vane", WeatherVaneBlockEntity::new, WEATHER_VANE);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AnemometerBlockEntity>> ANEMOMETER_BE =
        be("anemometer", AnemometerBlockEntity::new, ANEMOMETER);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BarometerBlockEntity>> BAROMETER_BE =
        be("barometer", BarometerBlockEntity::new, BAROMETER);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FeedingTroughBlockEntity>> FEEDING_TROUGH_BE =
        be("feeding_trough", FeedingTroughBlockEntity::new, FEEDING_TROUGH);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BronzeHandwheelBlockEntity>> BRONZE_HANDWHEEL_BE =
        be("bronze_handwheel", BronzeHandwheelBlockEntity::new, BRONZE_HANDWHEEL);

    public static final DeferredRegister<DisplaySource> DISPLAY_SOURCES =
        DeferredRegister.create(CreateRegistries.DISPLAY_SOURCE, CreateEvenMoreRecipes.MODID);
    public static final DeferredHolder<DisplaySource, TowerClockDisplaySource> TOWER_CLOCK_DISPLAY_SOURCE =
        DISPLAY_SOURCES.register("tower_clock", TowerClockDisplaySource::new);

    /** Stress capacity of the Anemometer, in SU per RPM (the JEI page and the tooltip quote it). */
    public static final float ANEMOMETER_CAPACITY_PER_RPM = 16;
    /** The Bronze Handwheel's capacity as a multiple of the Hand Crank's. */
    public static final float HANDWHEEL_CAPACITY_MULTIPLIER = 4;

    private MillInstruments() {}

    @FunctionalInterface
    private interface BeFactory<T extends BlockEntity> {
        T create(BlockEntityType<?> type, net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState state);
    }

    private static <T extends BlockEntity> DeferredHolder<BlockEntityType<?>, BlockEntityType<T>> be(String id, BeFactory<T> factory,
                                                                                                    Supplier<? extends Block> block) {
        return CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register(id, () -> {
            BlockEntityType<?>[] self = new BlockEntityType<?>[1];
            BlockEntityType<T> type = BlockEntityType.Builder.<T>of((pos, state) -> factory.create(self[0], pos, state), block.get())
                .build(null);
            self[0] = type;
            return type;
        });
    }

    /** Loading the class adds the blocks, items and block entity types to our registers. */
    public static void init() {}

    public static void register(IEventBus modEventBus) {
        DISPLAY_SOURCES.register(modEventBus);
    }

    /** Common setup, inside {@code enqueueWork}: stress values and the Display Source. */
    public static void commonSetup() {
        DisplaySource.BY_BLOCK.add(TOWER_CLOCK.get(), TOWER_CLOCK_DISPLAY_SOURCE.get());
        BlockStressValues.CAPACITIES.register(ANEMOMETER.get(), () -> (double) ANEMOMETER_CAPACITY_PER_RPM);
        BlockStressValues.RPM.register(ANEMOMETER.get(), new BlockStressValues.GeneratedRpm(AnemometerBlockEntity.MAX_RPM, true));
        BlockStressValues.CAPACITIES.register(BRONZE_HANDWHEEL.get(),
            () -> BlockStressValues.getCapacity(AllBlocks.HAND_CRANK.get()) * HANDWHEEL_CAPACITY_MULTIPLIER);
        BlockStressValues.RPM.register(BRONZE_HANDWHEEL.get(), new BlockStressValues.GeneratedRpm(32, false));
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, FEEDING_TROUGH_BE.get(),
            (trough, side) -> new InvWrapper(trough.container()));
    }

    public static void tabItems(List<ItemStack> items) {
        items.add(new ItemStack(TOWER_CLOCK_ITEM.get()));
        items.add(new ItemStack(ENGINE_ORDER_TELEGRAPH_ITEM.get()));
        items.add(new ItemStack(WEATHER_VANE_ITEM.get()));
        items.add(new ItemStack(ANEMOMETER_ITEM.get()));
        items.add(new ItemStack(BAROMETER_ITEM.get()));
        items.add(new ItemStack(FEEDING_TROUGH_ITEM.get()));
        items.add(new ItemStack(BRONZE_HANDWHEEL_ITEM.get()));
    }
}
