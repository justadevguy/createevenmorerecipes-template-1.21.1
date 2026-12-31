package com.more_recipes.even_more_recipes.measuring;

import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.BLOCKS;
import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES;
import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.ITEMS;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.measuring.flow.FlowGates;
import com.more_recipes.even_more_recipes.measuring.panel.Panels;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.api.registry.CreateRegistries;
import com.simibubi.create.api.stress.BlockStressValues;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Registration of the kinetic instruments (Measuring Blocks, chat 1). Guide: {@code guide/systems/instruments.md}. */
public final class Measuring {

    public static final DeferredRegister<DisplaySource> DISPLAY_SOURCES =
        DeferredRegister.create(CreateRegistries.DISPLAY_SOURCE, CreateEvenMoreRecipes.MODID);
    public static final DeferredHolder<DisplaySource, InstrumentDisplaySource> SOURCE =
        DISPLAY_SOURCES.register("instrument", InstrumentDisplaySource::new);

    /** One instrument: block, item and its own block entity type. */
    public record Instrument(DeferredBlock<InstrumentBlock> block, DeferredItem<BlockItem> item,
                             DeferredHolder<BlockEntityType<?>, BlockEntityType<? extends InstrumentBlockEntity>> type) {}

    private static final List<Instrument> ALL = new ArrayList<>();

    public static final Instrument TACHOMETER = instrument("tachometer", TachometerBlockEntity::new);
    public static final Instrument SPEED_SWITCH = instrument("speed_switch", SpeedSwitchBlockEntity::new);
    public static final Instrument STRESS_SWITCH = instrument("stress_switch", StressSwitchBlockEntity::new);
    public static final Instrument LOAD_METER = instrument("load_meter", LoadMeterBlockEntity::new);
    public static final Instrument POWER_METER = instrument("power_meter", PowerMeterBlockEntity::new);
    public static final Instrument OVERSTRESS_ALARM = instrument("overstress_alarm", OverstressAlarmBlockEntity::new);

    private interface Factory {
        InstrumentBlockEntity create(BlockEntityType<?> type, net.minecraft.core.BlockPos pos,
                                     net.minecraft.world.level.block.state.BlockState state);
    }

    private static Instrument instrument(String name, Factory factory) {
        @SuppressWarnings("unchecked")
        DeferredHolder<BlockEntityType<?>, BlockEntityType<? extends InstrumentBlockEntity>>[] holder = new DeferredHolder[1];
        DeferredBlock<InstrumentBlock> block = BLOCKS.registerBlock(name, p -> new InstrumentBlock(p, () -> holder[0].get()),
            BlockBehaviour.Properties.ofFullCopy(Blocks.ANDESITE).mapColor(MapColor.PODZOL).noOcclusion());
        DeferredItem<BlockItem> item = ITEMS.registerSimpleBlockItem(block);
        holder[0] = BLOCK_ENTITY_TYPES.register(name, () -> BlockEntityType.Builder
            .of((pos, state) -> factory.create(holder[0].get(), pos, state), block.get()).build(null));
        Instrument instrument = new Instrument(block, item, holder[0]);
        ALL.add(instrument);
        return instrument;
    }

    public static List<Instrument> all() {
        return ALL;
    }

    private Measuring() {}

    /** Called from the mod constructor: loading the class adds the blocks to our registers. */
    public static void register(IEventBus modEventBus) {
        DISPLAY_SOURCES.register(modEventBus);
        Panels.register(modEventBus);
        FlowGates.register(modEventBus);
    }

    /** Called inside commonSetup's enqueueWork. */
    public static void commonSetup() {
        for (Instrument instrument : ALL) {
            BlockStressValues.IMPACTS.register(instrument.block().get(), () -> 0);
            DisplaySource.BY_BLOCK.add(instrument.block().get(), SOURCE.get());
        }
        for (Panels.Panel panel : Panels.all())
            DisplaySource.BY_BLOCK.add(panel.block().get(), SOURCE.get());
        for (FlowGates.Gate gate : FlowGates.all())
            DisplaySource.BY_BLOCK.add(gate.block().get(), SOURCE.get());
    }

    public static List<DeferredItem<? extends net.minecraft.world.item.Item>> tabItems() {
        List<DeferredItem<? extends net.minecraft.world.item.Item>> items = new ArrayList<>();
        ALL.forEach(i -> items.add(i.item()));
        Panels.all().forEach(p -> items.add(p.item()));
        FlowGates.all().forEach(g -> items.add(g.item()));
        items.add(Panels.CALIBRATION_KEY);
        items.add(Panels.SURVEYOR_TABLET);
        items.addAll(Panels.DECOR);
        return items;
    }
}
