package com.more_recipes.even_more_recipes.arsenal;

import com.more_recipes.even_more_recipes.compat.sable.SableCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Bursts under the first hostile mob to step on it. Only hostile mobs are hurt, and no block breaks. */
public class LandMineBlock extends Block {
    private static final VoxelShape SHAPE = box(3, 0, 3, 13, 2, 13);
    private static final double RADIUS = 3;

    public LandMineBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return canSupportCenter(level, pos.below(), Direction.UP);
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighbour, LevelAccessor level, BlockPos pos,
                                     BlockPos neighbourPos) {
        return direction == Direction.DOWN && !canSurvive(state, level, pos) ? Blocks.AIR.defaultBlockState() : state;
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (!(level instanceof ServerLevel server) || !(entity instanceof Enemy) || !entity.isAlive())
            return;
        server.removeBlock(pos, false);
        Vec3 at = SableCompat.toGlobal(server, pos, Vec3.atBottomCenterOf(pos));
        for (LivingEntity target : server.getEntitiesOfClass(LivingEntity.class, AABB.ofSize(at, RADIUS * 2, RADIUS * 2, RADIUS * 2),
                e -> e instanceof Enemy && e.isAlive() && SableCompat.distanceSqr(server, e.position(), at) <= RADIUS * RADIUS)) {
            target.hurt(server.damageSources().explosion(null, null), 20);
            target.setDeltaMovement(target.getDeltaMovement().add(0, 0.6, 0));
            target.hurtMarked = true;
        }
        server.sendParticles(ParticleTypes.EXPLOSION, at.x, at.y + 0.3, at.z, 3, 0.6, 0.2, 0.6, 0);
        server.playSound(null, at.x, at.y, at.z, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.BLOCKS, 2.0F, 0.9F);
    }
}
