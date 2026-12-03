package com.more_recipes.even_more_recipes.advanced_logistics.arm;

import com.simibubi.create.content.kinetics.mechanicalArm.ArmBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** Create's arm block entity under our own type. Faster movement is applied by {@code ArmBlockEntityMixin}. */
public class AdvancedArmBlockEntity extends ArmBlockEntity {

    public AdvancedArmBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        // Re-check full outputs twice as often (Create: every 10 ticks).
        setLazyTickRate(5);
    }

    /**
     * Create waits until the area within its reach is loaded before reading its interaction points (reading a point
     * in an unloaded chunk would load it). Wait for our longer reach instead.
     */
    @Override
    protected boolean isAreaActuallyLoaded(BlockPos center, int range) {
        return super.isAreaActuallyLoaded(center, Math.max(range, AdvancedArm.range() + 1));
    }
}
