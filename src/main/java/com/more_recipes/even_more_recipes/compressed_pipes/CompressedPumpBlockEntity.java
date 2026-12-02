package com.more_recipes.even_more_recipes.compressed_pipes;

import com.simibubi.create.content.fluids.pump.PumpBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** Create's pump; PumpBlockEntityMixin multiplies the pressure it creates when it is one of these. */
public class CompressedPumpBlockEntity extends PumpBlockEntity {

    public CompressedPumpBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }
}
