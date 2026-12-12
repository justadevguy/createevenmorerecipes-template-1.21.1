package com.more_recipes.even_more_recipes.transport.tunnel;

import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.transport.TransportTier;
import com.simibubi.create.content.logistics.tunnel.BrassTunnelBlock;
import com.simibubi.create.content.logistics.tunnel.BeltTunnelBlockEntity;

import net.minecraft.world.level.block.entity.BlockEntityType;

/** A metal tunnel: Create's Brass Tunnel (filters, splitting, connecting sideways) with a tier distribution timer. */
public class TierTunnelBlock extends BrassTunnelBlock {

    public final TransportTier tier;
    private final Supplier<? extends BlockEntityType<? extends BeltTunnelBlockEntity>> blockEntityType;

    public TierTunnelBlock(Properties properties, TransportTier tier,
                           Supplier<? extends BlockEntityType<? extends BeltTunnelBlockEntity>> blockEntityType) {
        super(properties);
        this.tier = tier;
        this.blockEntityType = blockEntityType;
    }

    @Override
    public BlockEntityType<? extends BeltTunnelBlockEntity> getBlockEntityType() {
        return blockEntityType.get();
    }
}
