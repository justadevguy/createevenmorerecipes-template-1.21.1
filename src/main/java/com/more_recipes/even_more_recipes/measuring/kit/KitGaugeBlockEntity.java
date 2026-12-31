package com.more_recipes.even_more_recipes.measuring.kit;

import java.util.List;
import java.util.Locale;

import com.more_recipes.even_more_recipes.measuring.InstrumentBlockEntity;
import com.simibubi.create.content.kinetics.KineticNetwork;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import com.more_recipes.even_more_recipes.measuring.InstrumentBlockEntity.Reading;

/** A generated shaft instrument: a dial for the kinetic network it sits in. */
public class KitGaugeBlockEntity extends InstrumentBlockEntity {

    private final InstrumentKit.Gauge spec;

    public KitGaugeBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, InstrumentKit.Gauge spec) {
        super(type, pos, state);
        this.spec = spec;
    }

    @Override
    protected Reading measure() {
        float speed = Math.abs(getSpeed());
        float used = 0;
        float capacity = 0;
        if (hasNetwork()) {
            KineticNetwork network = getOrCreateNetwork();
            used = network.calculateStress();
            capacity = network.calculateCapacity();
        }
        float value = switch (spec.reads()) {
            case "speed" -> speed;
            case "stress" -> capacity <= 0 ? 0 : used * 100 / capacity;
            case "used" -> used;
            case "capacity" -> capacity;
            default -> Math.max(0, capacity - used);
        };
        float dial = Math.min(1, value / spec.full());
        String text = String.format(Locale.ROOT, "%.0f", value);
        boolean alarm = spec.alarm().test(Math.round(dial * 15));
        return new Reading(dial, text, dial <= 0 ? 0 : Math.max(1, Math.round(dial * 15)), alarm, alarm,
            List.of(line("kit", text)));
    }
}
