package com.more_recipes.even_more_recipes.pyro.demolition;

import com.more_recipes.even_more_recipes.homestead.mining.BlastingKegBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Terrace Charge: set on a slope, it clears a flat terrace: every plain block in a {@value #SIDE}x{@value #SIDE} area, from its own
 * layer up {@value #HEIGHT} blocks (the floor under it stays). Same fuse and the same caps as the Trench Charge ({@link Blasting}).
 */
public class TerraceChargeBlock extends BlastingKegBlock {

    public static final int RADIUS = 4;
    public static final int SIDE = 2 * RADIUS + 1;
    public static final int HEIGHT = 4;
    public static final float BLAST_DAMAGE = 8.0f;
    public static final double BLAST_RADIUS = 5.0;

    public TerraceChargeBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected void detonate(ServerLevel level, BlockPos pos, BlockState state) {
        level.removeBlock(pos, false);
        Blasting.carve(level, pos.offset(-RADIUS, 0, -RADIUS), pos.offset(RADIUS, HEIGHT - 1, RADIUS), p -> true);
        Blasting.hurt(level, pos, BLAST_RADIUS, BLAST_DAMAGE);
        Blasting.bang(level, pos, 5, 0.7f);
    }
}
