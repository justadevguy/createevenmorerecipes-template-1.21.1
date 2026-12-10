package com.more_recipes.even_more_recipes.nature.genetics;

import java.util.function.Supplier;

import com.simibubi.create.content.kinetics.base.KineticBlock;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathComputationType;

/** The Seed Sorter and the Cross-breeder (and Compressed versions): kinetic, shaft from below. */
public class GeneticsBlock extends KineticBlock implements IBE<GeneticsBlockEntity> {

    private final Supplier<BlockEntityType<? extends GeneticsBlockEntity>> type;

    public GeneticsBlock(Properties properties, Supplier<BlockEntityType<? extends GeneticsBlockEntity>> type) {
        super(properties);
        this.type = type;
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
    public Class<GeneticsBlockEntity> getBlockEntityClass() {
        return GeneticsBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends GeneticsBlockEntity> getBlockEntityType() {
        return type.get();
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }
}
