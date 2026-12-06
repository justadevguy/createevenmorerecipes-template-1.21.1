package com.more_recipes.even_more_recipes.foundry.blast_furnace;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;

/**
 * A Tuyere ({@code tap = false}) or a Tap: a face block of the Blast Furnace shell that sticks out of the wall on its
 * FACING side (the way it points out of the furnace). It tells nearby controllers to re-check their structure when it
 * is placed or removed, so the furnace forms the moment its last part goes in. It does nothing outside a formed furnace.
 */
public class BlastFurnacePartBlock extends DirectionalBlock implements EntityBlock {

    public static final MapCodec<BlastFurnacePartBlock> TUYERE_CODEC = simpleCodec(p -> new BlastFurnacePartBlock(p, false));

    private final boolean tap;

    public BlastFurnacePartBlock(Properties properties, boolean tap) {
        super(properties);
        this.tap = tap;
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected MapCodec<? extends DirectionalBlock> codec() {
        return TUYERE_CODEC;
    }

    public boolean isTap() {
        return tap;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    /** Points away from the player (the player looks into the furnace wall, so the nozzle sticks out toward them). */
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getNearestLookingDirection().getOpposite());
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return (tap ? BlastFurnaces.TAP.type() : BlastFurnaces.TUYERE.type()).get().create(pos, state);
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean isMoving) {
        super.onPlace(state, level, pos, oldState, isMoving);
        BlastFurnaceStructure.pingControllers(level, pos);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        super.onRemove(state, level, pos, newState, isMoving);
        BlastFurnaceStructure.pingControllers(level, pos);
    }
}
