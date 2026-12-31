package com.more_recipes.even_more_recipes.industry5;

import com.simibubi.create.content.kinetics.base.HorizontalAxisKineticBlock;
import com.simibubi.create.foundation.block.IBE;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * A line shaft pulley. Two of them, one straight above the other with the same axis and only open space between, are joined by
 * a belt and turn alike (see {@link DropPulleyBlockEntity}).
 */
public class DropPulleyBlock extends HorizontalAxisKineticBlock implements IBE<DropPulleyBlockEntity> {

    private static final VoxelShape SHAPE_X = Shapes.or(Block.box(0, 6, 6, 16, 10, 10), Block.box(5, 2, 2, 11, 14, 14));
    private static final VoxelShape SHAPE_Z = Shapes.or(Block.box(6, 6, 0, 10, 10, 16), Block.box(2, 2, 5, 14, 14, 11));

    public DropPulleyBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(HORIZONTAL_AXIS) == Direction.Axis.X ? SHAPE_X : SHAPE_Z;
    }

    @Override
    public Direction.Axis getRotationAxis(BlockState state) {
        return state.getValue(HORIZONTAL_AXIS);
    }

    @Override
    public boolean hasShaftTowards(LevelReader level, BlockPos pos, BlockState state, Direction face) {
        return face.getAxis() == state.getValue(HORIZONTAL_AXIS);
    }

    @Override
    public Class<DropPulleyBlockEntity> getBlockEntityClass() {
        return DropPulleyBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends DropPulleyBlockEntity> getBlockEntityType() {
        return Industry5.DROP_PULLEY.type();
    }
}
