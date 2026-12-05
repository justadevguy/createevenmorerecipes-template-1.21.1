package com.more_recipes.even_more_recipes.kinetic.actors;

import com.simibubi.create.content.kinetics.saw.SawBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A Steel Saw: {@link #SPEED_MULTIPLIER}x the break speed (a log goes down three times as fast, and the tree with
 * it), and {@link #CUTTING_MULTIPLIER}x the speed of its stationary {@code create:cutting} processing. The filter,
 * belt input and tree cutting are Create's.
 */
public class SteelSawBlockEntity extends SawBlockEntity {

    public static final float SPEED_MULTIPLIER = 3f;
    public static final int CUTTING_MULTIPLIER = 2;

    public SteelSawBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    protected float getBreakSpeed() {
        return super.getBreakSpeed() * SPEED_MULTIPLIER;
    }

    @Override
    public void tick() {
        // Create takes processingSpeed off the recipe's remaining time each tick; take the extra steps off first.
        // The time never goes below 0 here (-1 means "idle" to Create), and Create's own step still follows.
        if (canProcess() && getSpeed() != 0 && inventory.remainingTime > 0) {
            float processingSpeed = Mth.clamp(Math.abs(getSpeed()) / 24, 1, 128);
            inventory.remainingTime = Math.max(0, inventory.remainingTime - processingSpeed * (CUTTING_MULTIPLIER - 1));
        }
        super.tick();
    }
}
