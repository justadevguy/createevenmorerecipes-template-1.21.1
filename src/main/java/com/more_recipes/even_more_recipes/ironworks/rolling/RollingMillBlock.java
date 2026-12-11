package com.more_recipes.even_more_recipes.ironworks.rolling;

import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Block for the Rolling Mill and Compressed Rolling Mill (top shaft).
 */
public class RollingMillBlock extends WorkshopMachineBlock<RollingMillBlockEntity> {

    private final Supplier<BlockEntityType<RollingMillBlockEntity>> type;

    public RollingMillBlock(Properties properties, boolean compressed,
                            Supplier<BlockEntityType<RollingMillBlockEntity>> type) {
        super(properties, compressed);
        this.type = type;
    }

    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        return face == Direction.UP;
    }

    @Override
    public Axis getRotationAxis(BlockState state) {
        return Axis.Y;
    }

    @Override
    public Class<RollingMillBlockEntity> getBlockEntityClass() {
        return RollingMillBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends RollingMillBlockEntity> getBlockEntityType() {
        return type.get();
    }
}
