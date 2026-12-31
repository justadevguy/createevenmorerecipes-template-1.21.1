package com.more_recipes.even_more_recipes.measuring.panel;

import com.more_recipes.even_more_recipes.compat.sable.SableCompat;
import com.more_recipes.even_more_recipes.measuring.InstrumentBlockEntity.Reading;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** Height of the panel in the world (on a Sable sub-level, where it really is). The dial spans the build height. */
public class AltimeterBlockEntity extends PanelBlockEntity {

    public AltimeterBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, 0);
    }

    @Override
    protected Reading measure() {
        int y = Mth.floor(SableCompat.toGlobal(level, worldPosition, Vec3.atCenterOf(worldPosition)).y);
        float share = Mth.clamp((float) (y - level.getMinBuildHeight()) / level.getHeight(), 0f, 1f);
        return new Reading(share, String.valueOf(y), Math.round(share * 15), false, false,
            List.of(line("height", y), line("sea", y - level.getSeaLevel())));
    }
}
