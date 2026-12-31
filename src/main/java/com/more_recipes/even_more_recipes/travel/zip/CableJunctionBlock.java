package com.more_recipes.even_more_recipes.travel.zip;

import com.mojang.serialization.MapCodec;

import net.minecraft.world.level.block.DirectionalBlock;

/** An anchor for up to 8 cables. A rider pauses here and takes the cable closest to the way they look. */
public class CableJunctionBlock extends CableAnchorBlock {

    public static final MapCodec<CableJunctionBlock> JUNCTION_CODEC = simpleCodec(CableJunctionBlock::new);
    public static final int MAX_LINKS = 8;

    public CableJunctionBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends DirectionalBlock> codec() {
        return JUNCTION_CODEC;
    }
}
