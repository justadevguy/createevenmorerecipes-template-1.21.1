package com.more_recipes.even_more_recipes.ruins;

import com.more_recipes.even_more_recipes.compat.sable.SableCompat;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.breeze.Breeze;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** An armoured breeze: besides its wind charges it winds up a gust that drags nearby players toward it. */
public class SquallTrooperEntity extends Breeze implements RuinEnemy {
    private static final double GUST_RANGE = 12;
    private static final int WINDUP = 20;
    private static final int COOLDOWN = 120;
    private int gustCooldown = 60;
    private int windup;

    public SquallTrooperEntity(EntityType<? extends SquallTrooperEntity> type, Level level) {
        super(type, level);
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        ServerLevel level = (ServerLevel) level();
        if (windup > 0) {
            level.sendParticles(ParticleTypes.SMALL_GUST, getX(), getY() + 1, getZ(), 1, 0.8, 0.5, 0.8, 0);
            if (--windup == 0)
                gust(level);
        } else if (gustCooldown > 0) {
            gustCooldown--;
        } else {
            LivingEntity target = getTarget();
            if (target != null && inRange(level, target, 4) && hasLineOfSight(target)) {
                windup = WINDUP;
                gustCooldown = COOLDOWN;
                playSound(SoundEvents.BREEZE_INHALE, 2.0F, 0.6F);
            }
        }
    }

    private boolean inRange(ServerLevel level, LivingEntity entity, double min) {
        double distance = SableCompat.distanceSqr(level, position(), entity.position());
        return distance >= min * min && distance <= GUST_RANGE * GUST_RANGE;
    }

    private void gust(ServerLevel level) {
        playSound(SoundEvents.BREEZE_WIND_CHARGE_BURST.value(), 1.5F, 0.7F);
        for (ServerPlayer player : level.players()) {
            if (player.isCreative() || player.isSpectator() || !inRange(level, player, 2) || !hasLineOfSight(player))
                continue;
            Vec3 pull = position().subtract(player.position()).multiply(1, 0, 1).normalize().scale(1.2);
            player.push(pull.x, 0.35, pull.z);
            player.hurtMarked = true;
        }
    }
}
