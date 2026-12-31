package com.more_recipes.even_more_recipes.pyro.demolition;

import com.more_recipes.even_more_recipes.util.Rotations;
import com.more_recipes.even_more_recipes.homestead.mining.BlastingKegBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;

/**
 * The Trench Charge: set on the ground, it digs a trench {@value #WIDTH} wide and {@value #DEPTH} deep, {@value #LENGTH} blocks long in
 * the way the player faced when placing it (the two layers below the charge's own). Same fuse as the Blasting Keg (flint and steel, Fuse
 * Cord, redstone, a Remote Detonator). Capped by {@link Blasting}: plain blocks up to hardness 5, plain drops, Blast Blankets protect.
 * Numbers are quoted in {@code tools/pyro/gen_pyro_chat4.py}.
 */
public class TrenchChargeBlock extends BlastingKegBlock {

    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final int LENGTH = 12, WIDTH = 3, DEPTH = 2;
    public static final float BLAST_DAMAGE = 6.0f;
    public static final double BLAST_RADIUS = 3.5;

    public TrenchChargeBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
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

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection());
    }

    @Override
    protected void detonate(ServerLevel level, BlockPos pos, BlockState state) {
        Direction dir = state.getValue(FACING);
        level.removeBlock(pos, false);
        Direction side = dir.getClockWise();
        int half = WIDTH / 2;
        BlockPos from = pos.relative(dir, 1).relative(side, -half).below(DEPTH);
        BlockPos to = pos.relative(dir, LENGTH).relative(side, half).below(1);
        BlockPos min = new BlockPos(Math.min(from.getX(), to.getX()), Math.min(from.getY(), to.getY()), Math.min(from.getZ(), to.getZ()));
        BlockPos max = new BlockPos(Math.max(from.getX(), to.getX()), Math.max(from.getY(), to.getY()), Math.max(from.getZ(), to.getZ()));
        Blasting.carve(level, min, max, p -> true);
        Blasting.hurt(level, pos, BLAST_RADIUS, BLAST_DAMAGE);
        Blasting.bang(level, pos, 3, 0.8f);
        Blasting.bang(level, pos.relative(dir, LENGTH / 2).below(), 3, 0.9f);
    }
}
