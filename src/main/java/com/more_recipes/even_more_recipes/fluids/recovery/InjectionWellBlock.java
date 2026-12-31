package com.more_recipes.even_more_recipes.fluids.recovery;

import com.simibubi.create.content.kinetics.base.KineticBlock;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** The Injection Well: a shaft on the top face; pipes feed it water, CO2 or steam to push oil back into the chunk. */
public class InjectionWellBlock extends KineticBlock implements IBE<InjectionWellBlockEntity> {

    public InjectionWellBlock(Properties properties) {
        super(properties);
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
    public Class<InjectionWellBlockEntity> getBlockEntityClass() {
        return InjectionWellBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends InjectionWellBlockEntity> getBlockEntityType() {
        return RecoveryWorks.INJECTION_WELL.type().get();
    }
}
