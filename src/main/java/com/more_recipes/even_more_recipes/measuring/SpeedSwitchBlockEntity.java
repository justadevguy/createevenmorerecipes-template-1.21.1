package com.more_recipes.even_more_recipes.measuring;

import java.util.List;
import java.util.Locale;

import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Speed Switch: a redstone signal while the shaft turns inside an RPM band (the two marks on the dial, which covers
 * 0 to {@value #MAX_RPM} RPM). The order of the two values does not matter. Stopped is never inside the band.
 */
public class SpeedSwitchBlockEntity extends InstrumentBlockEntity {

    public static final int MAX_RPM = 256;
    public static final int DEFAULT_LOW = 32;

    private BandSetting band; // no initializer: addBehaviours runs inside the super constructor

    public SpeedSwitchBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        super.addBehaviours(behaviours);
        band = new BandSetting(Component.translatable(KEY + "band"), this, new InstrumentSlot(), MAX_RPM, 32, DEFAULT_LOW,
            MAX_RPM, Component.translatable(KEY + "from"), Component.translatable(KEY + "to"), v -> v + " RPM");
        behaviours.add(band);
    }

    public int low() {
        return Math.min(band.value, band.second);
    }

    public int high() {
        return Math.max(band.value, band.second);
    }

    @Override
    public float[] markers() {
        return new float[] { low() / (float) MAX_RPM, high() / (float) MAX_RPM };
    }

    @Override
    protected Reading measure() {
        float rpm = Math.abs(getSpeed());
        boolean on = rpm > 0 && rpm >= low() && rpm <= high();
        float dial = Math.min(1, rpm / MAX_RPM);
        String text = String.format(Locale.ROOT, "%.0f", rpm);
        return new Reading(dial, text, scale(dial), on, on, List.of(
            line("rpm", value(text)),
            line("band_range", value(Integer.toString(low())), value(Integer.toString(high()))),
            line(on ? "output_on" : "output_off")));
    }
}
