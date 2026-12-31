package com.more_recipes.even_more_recipes.infrastructure.signals;

import com.mojang.serialization.MapCodec;
import com.more_recipes.even_more_recipes.util.Rotations;
import com.simibubi.create.foundation.block.IBE;

import net.createmod.catnip.math.VoxelShaper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A horn on any face. FACING is the way the horn points; powered, its block entity sounds it (see {@link FactorySirenBlockEntity}). */
public class FactorySirenBlock extends DirectionalBlock implements IBE<FactorySirenBlockEntity> {

    public static final MapCodec<FactorySirenBlock> CODEC = simpleCodec(FactorySirenBlock::new);
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;

    private static final VoxelShaper SHAPE = VoxelShaper.forDirectional(Block.box(3, 0, 3, 13, 12, 13), Direction.UP);

    public FactorySirenBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.UP).setValue(POWERED, false));
    }

    @Override
    protected MapCodec<? extends DirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, POWERED);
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
        return defaultBlockState().setValue(FACING, context.getClickedFace())
            .setValue(POWERED, context.getLevel().hasNeighborSignal(context.getClickedPos()));
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE.get(state.getValue(FACING));
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean isMoving) {
        if (level.isClientSide)
            return;
        boolean powered = level.hasNeighborSignal(pos);
        if (powered != state.getValue(POWERED))
            level.setBlock(pos, state.setValue(POWERED, powered), Block.UPDATE_CLIENTS);
    }

    @Override
    public Class<FactorySirenBlockEntity> getBlockEntityClass() {
        return FactorySirenBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends FactorySirenBlockEntity> getBlockEntityType() {
        return Signals.SIREN_BE.get();
    }
}
