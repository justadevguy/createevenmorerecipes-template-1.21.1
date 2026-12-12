package com.more_recipes.even_more_recipes.transport.chute;

import com.more_recipes.even_more_recipes.transport.TransportTier;
import com.simibubi.create.content.logistics.chute.ChuteItemHandler;
import com.simibubi.create.content.logistics.chute.SmartChuteBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** A Filtered Chute's block entity: the Smart Chute's filter, with the tier's item speed and an extraction cap of {@link TransportTier#chuteExtract}. */
public class TierSmartChuteBlockEntity extends SmartChuteBlockEntity implements TieredChute {

    private final TransportTier tier;
    private final ChuteItemHandler handler = new ChuteItemHandler(this);

    public TierSmartChuteBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, TransportTier tier) {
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
        return Math.min(super.getExtractionAmount(), tier.chuteExtract);
    }

    @Override
    public TransportTier chuteTier() {
        return tier;
    }
}
