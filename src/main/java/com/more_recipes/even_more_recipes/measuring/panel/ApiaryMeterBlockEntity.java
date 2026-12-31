package com.more_recipes.even_more_recipes.measuring.panel;

import com.more_recipes.even_more_recipes.measuring.InstrumentBlockEntity.Reading;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.BeehiveBlock;
import net.minecraft.world.level.block.entity.BeehiveBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** Honey and bees of the hive or nest the plate hangs on. Lamp and signal when the honey is ready. */
public class ApiaryMeterBlockEntity extends PanelBlockEntity {

    public ApiaryMeterBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, 0);
    }

    @Override
    protected Reading measure() {
        Direction facing = getBlockState().getValue(PanelBlock.FACING);
        BlockPos behind = worldPosition.relative(facing.getOpposite());
        BlockState hive = level.isLoaded(behind) ? level.getBlockState(behind) : null;
        if (hive == null || !(hive.getBlock() instanceof BeehiveBlock))
            return new Reading(0, "--", 0, false, false, List.of(line("no_hive")));
        int honey = hive.getValue(BeehiveBlock.HONEY_LEVEL);
        int bees = level.getBlockEntity(behind) instanceof BeehiveBlockEntity be ? be.getOccupantCount() : 0;
        int full = BeehiveBlock.MAX_HONEY_LEVELS;
        boolean ready = honey >= full;
        return new Reading((float) honey / full, honey + "\n" + bees, honey * 15 / full, ready, ready,
            List.of(line("honey", honey, full), line("bees", bees)));
    }
}
