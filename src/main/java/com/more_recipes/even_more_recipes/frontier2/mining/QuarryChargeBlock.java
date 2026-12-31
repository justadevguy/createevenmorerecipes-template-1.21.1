package com.more_recipes.even_more_recipes.frontier2.mining;

import com.more_recipes.even_more_recipes.util.Rotations;
import com.more_recipes.even_more_recipes.homestead.mining.BlastingKegBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.AABB;

/**
 * The Quarry Charge: a Blasting Keg with a direction. Placed against rock it bores a {@value #WIDTH}x{@value #WIDTH} shaft
 * {@value #DEPTH} blocks deep into the face it was set on, with the keg's fuse (flint and steel, Fuse Cord, redstone). It breaks
 * only plain blocks (no block entities, no fluids) of hardness up to {@link #MAX_HARDNESS} and drops what they normally drop:
 * nothing is multiplied and no loot is added, so it digs faster but never makes metal. Those numbers are quoted in
 * {@code tools/frontier2/gen_f2_mining.py}.
 */
public class QuarryChargeBlock extends BlastingKegBlock {

    public static final DirectionProperty FACING = BlockStateProperties.FACING;
    public static final int DEPTH = 6;
    public static final int WIDTH = 3;
    /** Stone is 1.5, deepslate 3, deepslate ores 4.5, obsidian 50. */
    public static final float MAX_HARDNESS = 5.0f;
    public static final float BLAST_DAMAGE = 6.0f;
    public static final double BLAST_RADIUS = 3.5;

    public QuarryChargeBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.DOWN));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<net.minecraft.world.level.block.Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(FACING);
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return Rotations.facing(state, FACING, rotation);
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return Rotations.facing(state, FACING, mirror);
    }

    /** Aimed into the block it was placed against. */
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getClickedFace().getOpposite());
    }

    static boolean breakable(ServerLevel level, BlockPos pos, BlockState state) {
        if (state.isAir() || !state.getFluidState().isEmpty() || level.getBlockEntity(pos) != null)
            return false;
        float hardness = state.getDestroySpeed(level, pos);
        return hardness >= 0 && hardness <= MAX_HARDNESS;
    }

    @Override
    protected void detonate(ServerLevel level, BlockPos pos, BlockState state) {
        Direction dir = state.getValue(FACING);
        level.removeBlock(pos, false);
        Direction.Axis[] others = java.util.Arrays.stream(Direction.Axis.values()).filter(a -> a != dir.getAxis())
            .toArray(Direction.Axis[]::new);
        Direction a = Direction.get(Direction.AxisDirection.POSITIVE, others[0]);
        Direction b = Direction.get(Direction.AxisDirection.POSITIVE, others[1]);
        int half = WIDTH / 2;
        for (int depth = 1; depth <= DEPTH; depth++) {
            BlockPos centre = pos.relative(dir, depth);
            for (int u = -half; u <= half; u++)
                for (int v = -half; v <= half; v++) {
                    BlockPos target = centre.relative(a, u).relative(b, v);
                    if (breakable(level, target, level.getBlockState(target)))
                        level.destroyBlock(target, true);
                }
        }
        double x = pos.getX() + 0.5, y = pos.getY() + 0.5, z = pos.getZ() + 0.5;
        for (LivingEntity victim : level.getEntitiesOfClass(LivingEntity.class, new AABB(pos).inflate(BLAST_RADIUS)))
            victim.hurt(level.damageSources().explosion(null, null), BLAST_DAMAGE);
        level.playSound(null, pos, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.BLOCKS, 1.0f, 0.8f);
        level.sendParticles(ParticleTypes.EXPLOSION, x + dir.getStepX() * 2, y + dir.getStepY() * 2, z + dir.getStepZ() * 2, 3, 0.8, 0.8, 0.8, 0);
    }
}
