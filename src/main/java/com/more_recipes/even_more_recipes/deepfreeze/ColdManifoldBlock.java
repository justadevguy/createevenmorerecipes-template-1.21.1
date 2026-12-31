package com.more_recipes.even_more_recipes.deepfreeze;

import com.mojang.serialization.MapCodec;
import com.more_recipes.even_more_recipes.fluids.cold.ColdLevel;
import com.more_recipes.even_more_recipes.fluids.cold.ColdPlateBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

/**
 * The Cold Manifold: carries the best Cold Plate's cold down a line of manifolds so a machine at the end of it sees that
 * level ({@link ColdLevel#around} reads the shared {@link ColdPlateBlock#COLD} property, so no machine changed). A source
 * (a Cold Plate, Ice Chest, Cryogenic Trap) next to the first manifold makes it {@code hops 1}; every manifold after it is
 * one more, up to {@value #MAX_HOPS}. Event driven: a neighbour change schedules one recompute, which only changes the
 * block when the answer changes (and that change wakes the next neighbour). A manifold takes cold from another manifold
 * only if that one is closer to its source (fewer hops), so a line whose source goes away empties at once instead of
 * keeping itself warm in a loop. The demand of machines at the line goes back to the source ({@link ColdNetwork}).
 */
public class ColdManifoldBlock extends Block {
    public static final MapCodec<ColdManifoldBlock> CODEC = simpleCodec(ColdManifoldBlock::new);
    /** Shared with the Cold Plate on purpose: every cold reader sees a manifold as a source. */
    public static final EnumProperty<ColdLevel> COLD = ColdPlateBlock.COLD;
    /** Manifolds between the source and this block (1 = next to the source), 0 = no cold. */
    public static final int MAX_HOPS = 8;
    public static final IntegerProperty HOPS = IntegerProperty.create("hops", 0, 32);

    private final int reach;

    public ColdManifoldBlock(Properties properties) {
        this(properties, MAX_HOPS);
    }

    /** {@code reach}: hops a line of this kind carries cold, at most 32. */
    public ColdManifoldBlock(Properties properties, int reach) {
        super(properties);
        this.reach = reach;
        registerDefaultState(defaultBlockState().setValue(COLD, ColdLevel.NONE).setValue(HOPS, 0));
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder.add(COLD, HOPS));
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean isMoving) {
        schedule(level, pos);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean isMoving) {
        schedule(level, pos);
    }

    private void schedule(Level level, BlockPos pos) {
        if (!level.isClientSide && !level.getBlockTicks().hasScheduledTick(pos, this))
            level.scheduleTick(pos, this, 1);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        ColdLevel best = ColdLevel.NONE;
        int hops = 0;
        int own = state.getValue(HOPS);
        for (Direction side : Direction.values()) {
            BlockState other = level.getBlockState(pos.relative(side));
            ColdLevel found;
            int foundHops;
            if (other.getBlock() instanceof ColdManifoldBlock) {
                int otherHops = other.getValue(HOPS);
                // only from a block closer to its source than this one (anything, while this one has no cold yet)
                if (otherHops < 1 || otherHops >= reach || (own > 0 && otherHops >= own))
                    continue;
                found = other.getValue(COLD);
                foundHops = otherHops + 1;
            } else {
                found = ColdLevel.of(other);
                foundHops = 1;
            }
            if (found.ordinal() > best.ordinal() || (found != ColdLevel.NONE && found == best && foundHops < hops)) {
                best = found;
                hops = foundHops;
            }
        }
        if (best == ColdLevel.NONE)
            hops = 0;
        if (state.getValue(COLD) != best || own != hops)
            level.setBlock(pos, state.setValue(COLD, best).setValue(HOPS, hops), 3);
    }

    /** A little frost off a working line. */
    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (state.getValue(COLD) == ColdLevel.NONE || random.nextInt(24) != 0)
            return;
        level.addParticle(ParticleTypes.SNOWFLAKE, pos.getX() + random.nextDouble(), pos.getY() + 1.0,
            pos.getZ() + random.nextDouble(), 0, -0.01, 0);
    }
}
