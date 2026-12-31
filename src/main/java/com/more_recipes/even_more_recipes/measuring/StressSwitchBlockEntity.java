package com.more_recipes.even_more_recipes.measuring;

import java.util.List;
import java.util.Locale;

import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Stress Switch: turns on when the network's usage reaches the "on" threshold and stays on until it drops to the
 * "off" threshold (hysteresis, so a load that wobbles around one value does not flicker the signal). With "off" not
 * below "on" it simply follows "on". An overstressed network reads as 100%.
 */
public class StressSwitchBlockEntity extends InstrumentBlockEntity {

    public static final int DEFAULT_ON = 90;
    public static final int DEFAULT_OFF = 70;

    private BandSetting band; // no initializer: addBehaviours runs inside the super constructor

    public StressSwitchBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        super.addBehaviours(behaviours);
        band = new BandSetting(Component.translatable(KEY + "thresholds"), this, new InstrumentSlot(), 100, 10, DEFAULT_ON,
            DEFAULT_OFF, Component.translatable(KEY + "on_at"), Component.translatable(KEY + "off_at"), v -> v + "%");
        behaviours.add(band);
    }

    @Override
    public float[] markers() {
        return new float[] { band.value / 100f, band.second / 100f };
    }

    @Override
    protected Reading measure() {
        float usage = usage();
        float percent = usage * 100;
        boolean on = reading().output();
        if (!hasNetwork())
            on = false;
        else if (percent >= band.value)
            on = true;
        else if (band.second >= band.value || percent <= band.second)
            on = false;
        float dial = Math.min(1, usage);
        String text = String.format(Locale.ROOT, "%.0f%%", percent);
        return new Reading(dial, text, scale(dial), on, on, List.of(
            line("usage", value(text)),
            line("threshold_range", value(band.value + "%"), value(band.second + "%")),
            line(on ? "output_on" : "output_off")));
    }
}
