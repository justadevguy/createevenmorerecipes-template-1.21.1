package com.more_recipes.even_more_recipes.pyro;

import com.more_recipes.even_more_recipes.millworks.gas.BrazierBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * A Flue Pipe: a plain iron column. Stacked straight above a burning Fire Pit, Bonfire, Fireplace or Brazier it saves fuel (see
 * {@link FlueDraft}). No block entity; the top pipe lets the smoke of a lit host out.
 */
public class FluePipeBlock extends Block {

    private static final VoxelShape SHAPE = Block.box(4, 0, 4, 12, 16, 12);

    public FluePipeBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(6) != 0 || level.getBlockState(pos.above()).is(this))
            return;
        BlockPos.MutableBlockPos host = pos.mutable().move(Direction.DOWN);
        for (int i = 0; i < FlueDraft.CAP && level.getBlockState(host).is(this); i++)
            host.move(Direction.DOWN);
        BlockState below = level.getBlockState(host);
        boolean lit = below.hasProperty(BlockStateProperties.LIT) ? below.getValue(BlockStateProperties.LIT) : BrazierBlock.isLit(below);
        if (lit)
            level.addAlwaysVisibleParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE, true, pos.getX() + 0.5, pos.getY() + 1.0,
                pos.getZ() + 0.5, 0, 0.07, 0);
    }
}
