package com.more_recipes.even_more_recipes.hardware.wiring;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Spring-loaded bumper / launch pad: absorbs fall damage and bounces or launches entities cleanly.
 */
public class SpringBumperBlock extends Block {

    private static final VoxelShape PAD_SHAPE = Block.box(1, 0, 1, 15, 6, 15);
    private final double launchY;

    public SpringBumperBlock(Properties properties, double launchY) {
        super(properties);
        this.launchY = launchY;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return PAD_SHAPE;
    }

    @Override
    public void fallOn(Level level, BlockState state, BlockPos pos, Entity entity, float fallDistance) {
        entity.causeFallDamage(fallDistance, 0.0f, level.damageSources().fall());
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        if (launchY > 0 && !entity.isSuppressingBounce()) {
            Vec3 v = entity.getDeltaMovement();
            if (v.y < launchY * 0.5) {
                entity.setDeltaMovement(v.x, launchY, v.z);
                entity.resetFallDistance();
                if (!level.isClientSide) {
                    level.playSound(null, pos, SoundEvents.PISTON_EXTEND, SoundSource.BLOCKS, 0.6f, 1.4f);
                }
            }
        }
        super.stepOn(level, pos, state, entity);
    }

    @Override
    public void updateEntityAfterFallOn(BlockGetter level, Entity entity) {
        if (entity.isSuppressingBounce()) {
            super.updateEntityAfterFallOn(level, entity);
        } else {
            Vec3 v = entity.getDeltaMovement();
            double bounce = launchY > 0 ? launchY : Math.min(0.9, -v.y * 0.8);
            entity.setDeltaMovement(v.x, Math.max(0.25, bounce), v.z);
        }
    }
}
