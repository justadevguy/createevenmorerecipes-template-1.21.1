package com.more_recipes.even_more_recipes.measuring.kit;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.measuring.InstrumentBlock;
import com.more_recipes.even_more_recipes.measuring.InstrumentBlockEntity;
import com.more_recipes.even_more_recipes.measuring.Measuring;
import com.more_recipes.even_more_recipes.measuring.panel.PanelBlock;
import com.more_recipes.even_more_recipes.measuring.panel.PanelBlockEntity;
import com.more_recipes.even_more_recipes.util.BlockKit;
import com.more_recipes.even_more_recipes.workshop.sensor.SensorReading;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

/** Wall panels and shaft instruments, one line each: tools/tables/instruments_table.py writes {@link GeneratedInstruments}. */
public final class InstrumentKit {

    /** reading null: the panel shows `combine` of the instruments linked to it. */
    public record Panel(SensorReading reading, String combine, int range, boolean digits, InstrumentAlarm alarm) {}

    public record Gauge(String reads, float full, InstrumentAlarm alarm) {}

    private static final List<BlockKit<PanelBlock, KitPanelBlockEntity>> PANELS = new ArrayList<>();
    private static final List<BlockKit<InstrumentBlock, KitGaugeBlockEntity>> GAUGES = new ArrayList<>();

    private InstrumentKit() {}

    private static BlockBehaviour.Properties properties() {
        return BlockBehaviour.Properties.ofFullCopy(Blocks.ANDESITE).mapColor(MapColor.PODZOL).noOcclusion();
    }

    public static void panel(String id, Panel spec) {
        List<BlockKit<PanelBlock, KitPanelBlockEntity>> self = new ArrayList<>(1);
        self.add(BlockKit.block(id, props -> new PanelBlock(props, () -> panelType(self.get(0))), properties())
            .<KitPanelBlockEntity>entity((type, pos, state) -> new KitPanelBlockEntity(type, pos, state, spec)).tab().display(Measuring.SOURCE));
        PANELS.addAll(self);
    }

    public static void gauge(String id, Gauge spec) {
        List<BlockKit<InstrumentBlock, KitGaugeBlockEntity>> self = new ArrayList<>(1);
        self.add(BlockKit.block(id, props -> new InstrumentBlock(props, () -> gaugeType(self.get(0))), properties())
            .<KitGaugeBlockEntity>entity((type, pos, state) -> new KitGaugeBlockEntity(type, pos, state, spec)).tab().display(Measuring.SOURCE));
        GAUGES.addAll(self);
    }

    @SuppressWarnings("unchecked")
    private static BlockEntityType<? extends PanelBlockEntity> panelType(BlockKit<?, KitPanelBlockEntity> kit) {
        return kit.type();
    }

    @SuppressWarnings("unchecked")
    private static BlockEntityType<? extends InstrumentBlockEntity> gaugeType(BlockKit<?, KitGaugeBlockEntity> kit) {
        return kit.type();
    }

    public static List<BlockEntityType<? extends PanelBlockEntity>> panelTypes() {
        List<BlockEntityType<? extends PanelBlockEntity>> types = new ArrayList<>();
        PANELS.forEach(kit -> types.add(kit.type()));
        return types;
    }

    public static List<BlockEntityType<? extends InstrumentBlockEntity>> gaugeTypes() {
        List<BlockEntityType<? extends InstrumentBlockEntity>> types = new ArrayList<>();
        GAUGES.forEach(kit -> types.add(kit.type()));
        return types;
    }

    public static void init() {
        GeneratedInstruments.init();
    }
}
