package com.more_recipes.even_more_recipes.millworks.conveyance;

import com.more_recipes.even_more_recipes.transport.TransportTier;
import com.more_recipes.even_more_recipes.transport.chute.TierChuteBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** The Steel Chute's block entity: the Steel tier of {@link TierChuteBlockEntity}. */
public class SteelChuteBlockEntity extends TierChuteBlockEntity {

    public SteelChuteBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, TransportTier.STEEL);
    }
}
