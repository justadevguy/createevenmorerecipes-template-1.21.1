package com.more_recipes.even_more_recipes.transport.tunnel;

import com.more_recipes.even_more_recipes.transport.TransportTier;
import com.simibubi.create.content.logistics.tunnel.BrassTunnelBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** A metal tunnel's block entity. The tier timer is applied by {@code BrassTunnelBlockEntityMixin}. */
public class TierTunnelBlockEntity extends BrassTunnelBlockEntity {

    public final TransportTier tier;

    public TierTunnelBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, TransportTier tier) {
        super(type, pos, state);
        this.tier = tier;
    }
}
