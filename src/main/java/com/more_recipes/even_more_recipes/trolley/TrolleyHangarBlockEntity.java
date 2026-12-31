package com.more_recipes.even_more_recipes.trolley;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** A Trolley Hangar: a {@link TrolleyDepotBlockEntity} with room for {@value #HANGAR} trolleys and an Auto send every {@value #HANGAR_INTERVAL} ticks. */
public class TrolleyHangarBlockEntity extends TrolleyDepotBlockEntity {

    public static final int HANGAR = 64;
    public static final int HANGAR_INTERVAL = 8;

    public TrolleyHangarBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    protected int capacity() {
        return HANGAR;
    }

    @Override
    protected int autoInterval() {
        return HANGAR_INTERVAL;
    }
}
