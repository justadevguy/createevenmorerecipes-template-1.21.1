package com.more_recipes.even_more_recipes.measuring.kit;

import java.util.List;

import com.more_recipes.even_more_recipes.measuring.panel.PanelBlock;
import com.more_recipes.even_more_recipes.measuring.panel.PanelBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import com.more_recipes.even_more_recipes.measuring.InstrumentBlockEntity.Reading;

/** A generated wall panel: a dial for one reading of the block behind it, or for several linked instruments. */
public class KitPanelBlockEntity extends PanelBlockEntity {

    private final InstrumentKit.Panel spec;

    public KitPanelBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, InstrumentKit.Panel spec) {
        super(type, pos, state, spec.reading() == null ? 4 : 0);
        this.spec = spec;
    }

    @Override
    public boolean showsOwn() {
        return true;
    }

    @Override
    public int slotAt(float u, float v) {
        return slots() == 0 ? 0 : (u < .5f ? 0 : 1) + (v < .5f ? 0 : 2);
    }

    @Override
    protected Reading measure() {
        return spec.reading() != null ? behind() : linked();
    }

    private Reading behind() {
        Direction towards = getBlockState().getValue(PanelBlock.FACING).getOpposite();
        BlockPos at = worldPosition.relative(towards);
        int value = level instanceof ServerLevel server && level.isLoaded(at)
            ? spec.reading().value(server, worldPosition, at, towards, spec.range()) : 0;
        return reading(value / 15f, String.valueOf(value));
    }

    private Reading linked() {
        float best = 0;
        float sum = 0;
        int count = 0;
        for (int slot = 0; slot < slots(); slot++) {
            Reading source = sourceOf(slot);
            if (source == null || Float.isNaN(source.dial()))
                continue;
            float dial = source.dial();
            best = count == 0 ? dial : spec.combine().equals("lowest") ? Math.min(best, dial) : Math.max(best, dial);
            sum += dial;
            count++;
        }
        if (count == 0)
            return reading(Float.NaN, "--");
        float value = spec.combine().equals("average") ? sum / count : best;
        return reading(value, Math.round(value * 100) + "%");
    }

    private Reading reading(float dial, String text) {
        boolean alarm = !Float.isNaN(dial) && spec.alarm().test(Math.round(dial * 15));
        int comparator = Float.isNaN(dial) || dial <= 0 ? 0 : Math.max(1, Math.min(15, Math.round(dial * 15)));
        return new Reading(spec.digits() ? Float.NaN : dial, text, comparator, alarm, alarm,
            List.of(line("kit", text)));
    }
}
