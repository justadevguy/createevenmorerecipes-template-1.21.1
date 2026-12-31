package com.more_recipes.even_more_recipes.travel.rope;

import com.mojang.serialization.MapCodec;

import net.minecraft.world.level.block.DirectionalBlock;

/** A Support Tower where ropeway cars set their riders down. A redstone signal lets them run through. */
public class RopewayMidStationBlock extends SupportTowerBlock {

    public static final MapCodec<RopewayMidStationBlock> MID_CODEC = simpleCodec(RopewayMidStationBlock::new);

    public RopewayMidStationBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends DirectionalBlock> codec() {
        return MID_CODEC;
    }
}
