package com.more_recipes.even_more_recipes.measuring.panel;

import com.more_recipes.even_more_recipes.measuring.InstrumentBlockEntity.Reading;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** The light on the face: the needle and comparator are the light level there (0 to 15, daylight included). */
public class LightMeterBlockEntity extends PanelBlockEntity {

    public LightMeterBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, 0);
    }

    @Override
    protected Reading measure() {
        int light = level.getMaxLocalRawBrightness(worldPosition);
        int block = level.getBrightness(LightLayer.BLOCK, worldPosition);
        int sky = level.getBrightness(LightLayer.SKY, worldPosition);
        return new Reading(light / 15f, String.valueOf(light), light, false, false,
            List.of(line("light", light), line("light_parts", block, sky)));
    }
}
