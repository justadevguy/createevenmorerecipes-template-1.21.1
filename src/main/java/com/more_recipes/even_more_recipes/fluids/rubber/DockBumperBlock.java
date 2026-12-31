package com.more_recipes.even_more_recipes.fluids.rubber;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A rubber fender: whatever bumps into it (boat, cart, player) loses most of its speed, and a fall onto it is free. */
public class DockBumperBlock extends Block {

    /** Inset by a pixel, so that touching entities are inside the block and get damped. */
    private static final VoxelShape COLLISION = Block.box(1, 0, 1, 15, 15, 15);

    public DockBumperBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return COLLISION;
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        Vec3 v = entity.getDeltaMovement();
        entity.setDeltaMovement(v.x * 0.3, v.y, v.z * 0.3);
    }

    @Override
    public void fallOn(Level level, BlockState state, BlockPos pos, Entity entity, float fallDistance) {
        entity.causeFallDamage(fallDistance, 0f, level.damageSources().fall());
    }
}
