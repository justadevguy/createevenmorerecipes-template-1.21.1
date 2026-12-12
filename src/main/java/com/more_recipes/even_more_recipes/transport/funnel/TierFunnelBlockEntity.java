package com.more_recipes.even_more_recipes.transport.funnel;

import com.more_recipes.even_more_recipes.transport.TransportTier;
import com.simibubi.create.content.logistics.funnel.FunnelBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** A metal funnel's block entity. The tier numbers are applied by {@code FunnelBlockEntityMixin} (cooldown, filter slot, unfiltered amount). */
public class TierFunnelBlockEntity extends FunnelBlockEntity {

    public final TransportTier tier;

    public TierFunnelBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, TransportTier tier) {
        super(type, pos, state);
        this.tier = tier;
    }
}
