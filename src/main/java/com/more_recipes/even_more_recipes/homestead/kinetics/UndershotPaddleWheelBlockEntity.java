package com.more_recipes.even_more_recipes.homestead.kinetics;

import com.simibubi.create.content.kinetics.base.GeneratingKineticBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;

/**
 * Checks only the block directly below on lazy tick / neighbor change (zero world scans).
 * Outputs 8 RPM in flowing water (128 SU) or 4 RPM in still water (64 SU).
 */
public class UndershotPaddleWheelBlockEntity extends GeneratingKineticBlockEntity {

    private float waterSpeed = 0.0f;

    public UndershotPaddleWheelBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        setLazyTickRate(20);
    }

    @Override
    public void lazyTick() {
        super.lazyTick();
        refreshWater();
    }

    public void refreshWater() {
        if (level == null || level.isClientSide) return;
        FluidState fluid = level.getFluidState(worldPosition.below());
        float next = 0.0f;
        if (fluid.is(Fluids.FLOWING_WATER)) {
            next = 8.0f;
        } else if (fluid.is(Fluids.WATER)) {
            next = 4.0f;
        }
        if (next != waterSpeed) {
            waterSpeed = next;
            updateGeneratedRotation();
        }
    }

    @Override
    public float getGeneratedSpeed() {
        return waterSpeed;
    }
}
