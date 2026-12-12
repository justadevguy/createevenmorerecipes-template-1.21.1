package com.more_recipes.even_more_recipes.transport.chute;

import com.more_recipes.even_more_recipes.transport.TransportTier;
import com.simibubi.create.content.logistics.chute.ChuteBlockEntity;
import com.simibubi.create.content.logistics.chute.ChuteItemHandler;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** A metal chute's block entity: Create's chute at {@link TransportTier#chuteMotion} times the item speed (fans and gravity), taking up to {@link TransportTier#chuteExtract} items per extraction. */
public class TierChuteBlockEntity extends ChuteBlockEntity implements TieredChute {

    private final TransportTier tier;
    private final ChuteItemHandler handler = new ChuteItemHandler(this);

    public TierChuteBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, TransportTier tier) {
        super(type, pos, state);
        this.tier = tier;
    }

    public ChuteItemHandler handler() {
        return handler;
    }

    @Override
    public float getItemMotion() {
        return super.getItemMotion() * tier.chuteMotion;
    }

    @Override
    protected int getExtractionAmount() {
        return tier.chuteExtract;
    }

    @Override
    public TransportTier chuteTier() {
        return tier;
    }
}
