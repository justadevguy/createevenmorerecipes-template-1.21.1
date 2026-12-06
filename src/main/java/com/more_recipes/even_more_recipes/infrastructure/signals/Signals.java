package com.more_recipes.even_more_recipes.infrastructure.signals;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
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

/** Infrastructure stage I4: Bell Alarm, Factory Siren, Warning Beacon, Floodlight, Smoke Detector, Emergency Stop (see {@code guide/systems/infrastructure.md}). */
public final class Signals {

    public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, CreateEvenMoreRecipes.MODID);
    public static final DeferredHolder<SoundEvent, SoundEvent> FACTORY_SIREN_SOUND = SOUNDS.register("factory_siren",
        () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "factory_siren")));

    private static BlockBehaviour.Properties bronze() {
        return BlockBehaviour.Properties.ofFullCopy(Blocks.COPPER_BLOCK).mapColor(MapColor.COLOR_ORANGE)
            .sound(SoundType.COPPER).strength(1.5f, 6.0f).noOcclusion();
    }

    private static BlockBehaviour.Properties steel() {
        return BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).mapColor(MapColor.COLOR_GRAY)
            .sound(SoundType.NETHERITE_BLOCK).strength(1.5f, 6.0f).noOcclusion();
    }

    public static final DeferredBlock<BellAlarmBlock> BELL_ALARM =
        CreateEvenMoreRecipes.BLOCKS.registerBlock("bell_alarm", BellAlarmBlock::new, bronze());
    public static final DeferredBlock<FactorySirenBlock> FACTORY_SIREN =
        CreateEvenMoreRecipes.BLOCKS.registerBlock("factory_siren", FactorySirenBlock::new, steel());
    public static final DeferredBlock<WarningBeaconBlock> WARNING_BEACON =
        CreateEvenMoreRecipes.BLOCKS.registerBlock("warning_beacon", WarningBeaconBlock::new,
            steel().lightLevel(state -> state.getValue(WarningBeaconBlock.LIT) ? WarningBeaconBlock.LIGHT : 0));
    public static final DeferredBlock<FloodlightBlock> FLOODLIGHT =
        CreateEvenMoreRecipes.BLOCKS.registerBlock("floodlight", FloodlightBlock::new,
            steel().lightLevel(state -> state.getValue(FloodlightBlock.LIT) ? FloodlightBlock.LIGHT : 0));
    public static final DeferredBlock<SmokeDetectorBlock> SMOKE_DETECTOR =
        CreateEvenMoreRecipes.BLOCKS.registerBlock("smoke_detector", SmokeDetectorBlock::new, steel());
    public static final DeferredBlock<EmergencyStopBlock> EMERGENCY_STOP =
        CreateEvenMoreRecipes.BLOCKS.registerBlock("emergency_stop", EmergencyStopBlock::new, steel());

    public static final DeferredItem<BlockItem> BELL_ALARM_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(BELL_ALARM);
    public static final DeferredItem<BlockItem> FACTORY_SIREN_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(FACTORY_SIREN);
    public static final DeferredItem<BlockItem> WARNING_BEACON_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(WARNING_BEACON);
    public static final DeferredItem<BlockItem> FLOODLIGHT_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(FLOODLIGHT);
    public static final DeferredItem<BlockItem> SMOKE_DETECTOR_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(SMOKE_DETECTOR);
    public static final DeferredItem<BlockItem> EMERGENCY_STOP_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(EMERGENCY_STOP);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FactorySirenBlockEntity>> SIREN_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("factory_siren",
            () -> BlockEntityType.Builder.of((pos, state) -> new FactorySirenBlockEntity(Signals.SIREN_BE.get(), pos, state),
                FACTORY_SIREN.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WarningBeaconBlockEntity>> BEACON_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("warning_beacon",
            () -> BlockEntityType.Builder.of((pos, state) -> new WarningBeaconBlockEntity(Signals.BEACON_BE.get(), pos, state),
                WARNING_BEACON.get()).build(null));

    private Signals() {}

    /** Loading the class adds the blocks, items and block entity types to our registers. */
    public static void init() {}

    public static void register(IEventBus modEventBus) {
        SOUNDS.register(modEventBus);
    }

    public static void tabItems(List<ItemStack> items) {
        for (DeferredItem<BlockItem> item : List.of(BELL_ALARM_ITEM, FACTORY_SIREN_ITEM, WARNING_BEACON_ITEM, FLOODLIGHT_ITEM,
            SMOKE_DETECTOR_ITEM, EMERGENCY_STOP_ITEM))
            items.add(new ItemStack(item.get()));
    }
}
