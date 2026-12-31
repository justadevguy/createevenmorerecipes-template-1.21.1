package com.more_recipes.even_more_recipes.casing_expansion.machine;

import com.more_recipes.even_more_recipes.casing_expansion.CasingExpansion;
import com.simibubi.create.content.kinetics.base.KineticBlock;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Steel Heavy Gearbox: compact 6-way kinetic hub accepting shafts on every face with higher torque tolerance.
 */
public class SteelHeavyGearboxBlock extends KineticBlock implements IBE<SteelHeavyGearboxBlock.BE> {

    public SteelHeavyGearboxBlock(Properties properties) {
        super(properties);
    }

    @Override
    public Direction.Axis getRotationAxis(BlockState state) {
        return Direction.Axis.Y;
    }

    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        return true;
    }

    @Override
    public Class<BE> getBlockEntityClass() {
        return BE.class;
    }

    @Override
    public BlockEntityType<? extends BE> getBlockEntityType() {
        return CasingExpansion.STEEL_HEAVY_GEARBOX_BE.get();
    }

    public static class BE extends KineticBlockEntity {
        public BE(BlockEntityType<?> type, BlockPos pos, BlockState state) {
            super(type, pos, state);
        }
    }
}
