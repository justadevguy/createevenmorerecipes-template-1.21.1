package com.more_recipes.even_more_recipes.pyro.weapons;

import com.more_recipes.even_more_recipes.compat.sable.SableCompat;
import com.more_recipes.even_more_recipes.pyro.PyroConfig;
import com.more_recipes.even_more_recipes.traps.TrapTier;
import com.more_recipes.even_more_recipes.traps.blocks.LandmineBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** A landmine that does not blow up: it sets everything within {@link #RADIUS} alight and scatters a few fires. Re-armed with Gunpowder. */
public class IncendiaryMineBlock extends LandmineBlock {

    public static final double RADIUS = 4;
    public static final float DAMAGE = 4;
    public static final int BURN_SECONDS = 8;
    public static final int FIRES = 8;

    public IncendiaryMineBlock(Properties properties) {
        super(TrapTier.IRON, false, properties);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return PyroWeapons.INCENDIARY_MINE_BE.get().create(pos, state);
    }

    @Override
    protected void detonate(ServerLevel level, BlockPos pos, BlockState state) {
        level.setBlock(pos, state.setValue(ARMED, false), Block.UPDATE_ALL);
        level.playSound(null, pos, SoundEvents.FIRECHARGE_USE, SoundSource.BLOCKS, 1.2f, 0.6f);
        level.sendParticles(ParticleTypes.FLAME, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 80, 1.8, 0.6, 1.8, 0.05);
        Vec3 centre = SableCompat.toGlobal(level, pos, Vec3.atCenterOf(pos));
        for (LivingEntity living : level.getEntitiesOfClass(LivingEntity.class, new AABB(centre, centre).inflate(RADIUS))) {
            if (living.distanceToSqr(centre) <= RADIUS * RADIUS) {
                living.hurt(level.damageSources().onFire(), DAMAGE);
                living.igniteForSeconds(BURN_SECONDS);
            }
        }
        if (!PyroConfig.blockDamage())
            return;
        int placed = 0;
        for (int i = 0; i < FIRES * 4 && placed < FIRES; i++) {
            BlockPos at = pos.offset(level.random.nextInt(7) - 3, level.random.nextInt(3) - 1, level.random.nextInt(7) - 3);
            if (!at.equals(pos) && level.getBlockState(at).isAir() && BaseFireBlock.canBePlacedAt(level, at, Direction.NORTH)) {
                level.setBlock(at, BaseFireBlock.getState(level, at), Block.UPDATE_ALL);
                placed++;
            }
        }
    }
}
