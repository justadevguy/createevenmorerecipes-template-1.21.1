package com.more_recipes.even_more_recipes.measuring;

import java.util.List;
import java.util.Locale;

import com.more_recipes.even_more_recipes.kinetic.transmission.TransmissionSetting;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** Tachometer: a big RPM needle whose full scale (16 to 256 RPM) is set on the face. */
public class TachometerBlockEntity extends InstrumentBlockEntity {

    /** Full scales: 16, 32, 64, 128, 256 RPM. */
    public static final int SCALES = 5;

    private TransmissionSetting setting; // no initializer: addBehaviours runs inside the super constructor

    public TachometerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        super.addBehaviours(behaviours);
        setting = new TransmissionSetting(Component.translatable(KEY + "full_scale"), this, new InstrumentSlot(), 0,
            SCALES - 1, 1, SCALES - 1, i -> (16 << i) + " RPM");
        behaviours.add(setting);
    }

    public int fullScale() {
        return 16 << setting.getValue();
    }

    @Override
    protected Reading measure() {
        float rpm = Math.abs(getSpeed());
        float dial = Math.min(1, rpm / fullScale());
        String text = String.format(Locale.ROOT, "%.0f", rpm);
        return new Reading(dial, text, scale(dial), false, false, List.of(
            line("rpm", value(text)),
            line("scale", value(Integer.toString(fullScale())))));
    }
}
