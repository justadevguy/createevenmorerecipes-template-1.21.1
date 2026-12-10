package com.more_recipes.even_more_recipes.nature.farm;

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

/** The Crop Harvester and Crop Planter (and their Compressed versions): a kinetic block turned by a shaft from below. */
public class CropAreaBlock<BE extends CropAreaBlockEntity> extends KineticBlock implements IBE<BE> {

    private final Class<BE> beClass;
    private final Supplier<BlockEntityType<? extends BE>> beType;

    public CropAreaBlock(Properties properties, Class<BE> beClass, Supplier<BlockEntityType<? extends BE>> beType) {
        super(properties);
        this.beClass = beClass;
        this.beType = beType;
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
    public Class<BE> getBlockEntityClass() {
        return beClass;
    }

    @Override
    public BlockEntityType<? extends BE> getBlockEntityType() {
        return beType.get();
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }
}
