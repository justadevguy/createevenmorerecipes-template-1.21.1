package com.more_recipes.even_more_recipes.millworks.instruments;

import com.simibubi.create.content.kinetics.base.KineticBlock;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** The Anemometer: Bronze cups on a vertical shaft that turn a shaft out of the bottom of the block. */
public class AnemometerBlock extends KineticBlock implements IBE<AnemometerBlockEntity> {

    private static final VoxelShape SHAPE = Shapes.or(Block.box(5, 0, 5, 11, 3, 11), Block.box(7, 3, 7, 9, 12, 9),
        Block.box(1, 10, 1, 15, 16, 15));

    public AnemometerBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        return face == Direction.DOWN;
    }

    @Override
    public Axis getRotationAxis(BlockState state) {
        return Axis.Y;
    }

    @Override
    public boolean hideStressImpact() {
        return true;
    }

    @Override
    public Class<AnemometerBlockEntity> getBlockEntityClass() {
        return AnemometerBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends AnemometerBlockEntity> getBlockEntityType() {
        return MillInstruments.ANEMOMETER_BE.get();
    }
}
