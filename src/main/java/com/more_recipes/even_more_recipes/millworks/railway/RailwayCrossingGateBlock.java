package com.more_recipes.even_more_recipes.millworks.railway;

import com.mojang.serialization.MapCodec;
import com.simibubi.create.foundation.block.IBE;

import net.createmod.catnip.math.VoxelShaper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A Steel post with a barrier arm (reaching FACING), red lamps and a bell. CLOSED lowers the arm, LIT alternates the lamps. */
public class RailwayCrossingGateBlock extends HorizontalDirectionalBlock implements IBE<RailwayCrossingGateBlockEntity> {

    public static final MapCodec<RailwayCrossingGateBlock> CODEC = simpleCodec(RailwayCrossingGateBlock::new);
    public static final BooleanProperty CLOSED = BooleanProperty.create("closed");
    public static final BooleanProperty LIT = BooleanProperty.create("lit");

    private static final VoxelShaper SHAPE = VoxelShaper.forHorizontal(
        Shapes.or(Block.box(4, 0, 10, 12, 2, 16), Block.box(6, 2, 12, 10, 16, 16)), Direction.NORTH);

    public RailwayCrossingGateBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(CLOSED, false)
            .setValue(LIT, false));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, CLOSED, LIT);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection());
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE.get(state.getValue(FACING));
    }

    @Override
    public Class<RailwayCrossingGateBlockEntity> getBlockEntityClass() {
        return RailwayCrossingGateBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends RailwayCrossingGateBlockEntity> getBlockEntityType() {
        return RailWorks.CROSSING_GATE_BE.get();
    }
}
