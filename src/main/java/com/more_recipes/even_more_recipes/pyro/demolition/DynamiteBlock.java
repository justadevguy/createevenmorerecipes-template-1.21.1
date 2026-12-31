package com.more_recipes.even_more_recipes.pyro.demolition;

import com.more_recipes.even_more_recipes.homestead.mining.BlastingKegBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * A Dynamite Stick: a small placed charge with the keg's 3 second fuse. It breaks every plain block in a sphere of radius
 * {@value #RADIUS} (plain blocks up to hardness 5, plain drops, Blast Blankets protect; {@link Blasting}) and hurts entities within
 * {@value #BLAST_RADIUS} blocks.
 */
public class DynamiteBlock extends BlastingKegBlock {

    public static final int RADIUS = 2;
    public static final float BLAST_DAMAGE = 8.0f;
    public static final double BLAST_RADIUS = 3.0;
    private static final VoxelShape SHAPE = Block.box(5, 0, 5, 11, 9, 11);

    public DynamiteBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected void detonate(ServerLevel level, BlockPos pos, BlockState state) {
        level.removeBlock(pos, false);
        int limit = RADIUS * RADIUS + 1;
        Blasting.carve(level, pos.offset(-RADIUS, -RADIUS, -RADIUS), pos.offset(RADIUS, RADIUS, RADIUS),
            p -> p.distSqr(pos) <= limit);
        Blasting.hurt(level, pos, BLAST_RADIUS, BLAST_DAMAGE);
        Blasting.bang(level, pos, 2, 1.1f);
    }
}
