package com.more_recipes.even_more_recipes.arsenal;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Slows and cuts hostile mobs; players and animals pass freely. */
public class RazorWireBlock extends Block {
    private static final VoxelShape SHAPE = box(0, 0, 0, 16, 12, 16);

    public RazorWireBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (!(entity instanceof Enemy) || !(entity instanceof LivingEntity living))
            return;
        living.makeStuckInBlock(state, new Vec3(0.3, 0.5, 0.3));
        if (!level.isClientSide && living.tickCount % 10 == 0)
            living.hurt(level.damageSources().cactus(), 2);
    }
}
