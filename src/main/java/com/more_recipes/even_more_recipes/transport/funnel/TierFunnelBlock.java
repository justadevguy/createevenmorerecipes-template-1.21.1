package com.more_recipes.even_more_recipes.transport.funnel;

import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.transport.TransportTier;
import com.simibubi.create.content.logistics.funnel.BeltFunnelBlock;
import com.simibubi.create.content.logistics.funnel.FunnelBlock;
import com.simibubi.create.content.logistics.funnel.FunnelBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** A metal funnel: Create's funnel (extracts, inserts, flaps, becomes a belt funnel over a belt) with a filter slot like the Brass Funnel, a tier cooldown and a tier stack size. */
public class TierFunnelBlock extends FunnelBlock {

    public final TransportTier tier;
    private final Supplier<? extends BeltFunnelBlock> beltFunnel;
    private final Supplier<? extends BlockEntityType<? extends FunnelBlockEntity>> blockEntityType;

    public TierFunnelBlock(Properties properties, TransportTier tier, Supplier<? extends BeltFunnelBlock> beltFunnel,
                           Supplier<? extends BlockEntityType<? extends FunnelBlockEntity>> blockEntityType) {
        super(properties);
        this.tier = tier;
        this.beltFunnel = beltFunnel;
        this.blockEntityType = blockEntityType;
    }

    @Override
    public BlockState getEquivalentBeltFunnel(BlockGetter world, BlockPos pos, BlockState state) {
        Direction facing = getFacing(state);
        return beltFunnel.get().defaultBlockState()
            .setValue(BeltFunnelBlock.HORIZONTAL_FACING, facing)
            .setValue(POWERED, state.getValue(POWERED));
    }

    @Override
    public BlockEntityType<? extends FunnelBlockEntity> getBlockEntityType() {
        return blockEntityType.get();
    }
}
