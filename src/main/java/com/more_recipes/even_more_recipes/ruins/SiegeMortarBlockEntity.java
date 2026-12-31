package com.more_recipes.even_more_recipes.ruins;

import java.util.List;

import com.more_recipes.even_more_recipes.mobkit.MobAttacks;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * Marks the ground under the nearest survival player in the open, MIN to MAX blocks away, and lands a shell there
 * FLIGHT ticks later. Nothing is saved: a reload only forgets the shell in the air.
 */
public class SiegeMortarBlockEntity extends SmartBlockEntity {
    public static final int MIN = 7, MAX = 40, FLIGHT = 30, RELOAD = 100;
    private static final double RADIUS = 2.5;
    private static final float DAMAGE = 8;
    private Vec3 spot;
    private int flight, reload;

    public SiegeMortarBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    @Override
    public void tick() {
        super.tick();
        if (!(level instanceof ServerLevel server))
            return;
        if (spot != null) {
            flight--;
            if (flight % 5 == 0)
                MobAttacks.ring(server, spot, RADIUS);
            if (flight <= 0) {
                MobAttacks.land(server, spot, RADIUS, DAMAGE, server.damageSources().explosion(null, null), SoundSource.BLOCKS);
                spot = null;
            }
            return;
        }
        if (reload > 0) {
            reload--;
            return;
        }
        if (server.getGameTime() % 20 != 0 || server.getDifficulty() == Difficulty.PEACEFUL)
            return;
        ServerPlayer target = Ruins.nearestSurvivor(server, worldPosition, MIN, MAX);
        if (target == null || !server.canSeeSky(target.blockPosition().above()))
            return;
        spot = target.position();
        flight = FLIGHT;
        reload = RELOAD;
        server.playSound(null, worldPosition, SoundEvents.FIREWORK_ROCKET_LAUNCH, SoundSource.BLOCKS, 3.0F, 0.5F);
        server.sendParticles(ParticleTypes.LARGE_SMOKE, worldPosition.getX() + 0.5, worldPosition.getY() + 1,
            worldPosition.getZ() + 0.5, 12, 0.2, 0.3, 0.2, 0.02);
    }
}
