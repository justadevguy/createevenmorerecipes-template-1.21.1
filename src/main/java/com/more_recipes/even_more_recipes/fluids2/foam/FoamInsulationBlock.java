package com.more_recipes.even_more_recipes.fluids2.foam;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Foam Insulation: soft (walk-through) for {@link #HARDEN_TICKS} after the Foam Sprayer places it, then a solid block. */
public class FoamInsulationBlock extends Block {

    public static final BooleanProperty HARDENED = BooleanProperty.create("hardened");
    /** Ticks a placed foam block stays soft. */
    public static final int HARDEN_TICKS = 200;

    public FoamInsulationBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(HARDENED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(HARDENED);
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean isMoving) {
        if (!state.getValue(HARDENED) && !level.isClientSide)
            level.scheduleTick(pos, this, HARDEN_TICKS);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!state.getValue(HARDENED))
            level.setBlock(pos, state.setValue(HARDENED, true), Block.UPDATE_ALL);
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(HARDENED) ? Shapes.block() : Shapes.empty();
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.block();
    }

    @Override
    protected boolean isRandomlyTicking(BlockState state) {
        return false;
    }
}
