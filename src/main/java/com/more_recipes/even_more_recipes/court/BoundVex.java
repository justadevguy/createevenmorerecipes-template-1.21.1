package com.more_recipes.even_more_recipes.court;

import com.more_recipes.even_more_recipes.compat.sable.SableCompat;

import java.util.List;
import java.util.UUID;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Vex;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;

/**
 * A vanilla vex on somebody's side: it follows its owner, fights the monsters near them, never turns on players and fades after a
 * while. The owner is kept in the entity's persistent data, so its goals are set again when it is loaded.
 */
public final class BoundVex {

    private static final String OWNER = "createevenmorerecipes:bound_to";
    private static final int MOST = 3;

    private BoundVex() {}

    public static void register() {
        NeoForge.EVENT_BUS.addListener(BoundVex::join);
    }

    public static boolean isBound(Entity entity) {
        return entity instanceof Vex && entity.getPersistentData().hasUUID(OWNER);
    }

    public static void release(ServerLevel level, LivingEntity owner, int count, int seconds) {
        List<Vex> mine = level.getEntitiesOfClass(Vex.class, owner.getBoundingBox().inflate(48),
            vex -> isBound(vex) && vex.getPersistentData().getUUID(OWNER).equals(owner.getUUID()));
        for (int i = 0; i < mine.size() + Math.min(count, MOST) - MOST; i++)
            mine.get(i).discard();
        for (int i = 0; i < count; i++) {
            Vex vex = EntityType.VEX.create(level);
            if (vex == null)
                return;
            vex.moveTo(owner.getX() + level.random.nextDouble() * 2 - 1, owner.getY() + 1.5, owner.getZ() + level.random.nextDouble() * 2 - 1,
                owner.getYRot(), 0);
            vex.finalizeSpawn(level, level.getCurrentDifficultyAt(owner.blockPosition()), MobSpawnType.MOB_SUMMONED, null);
            vex.setBoundOrigin(owner.blockPosition().above());
            vex.setLimitedLife(seconds * 20);
            vex.getPersistentData().putUUID(OWNER, owner.getUUID());
            level.addFreshEntity(vex);
            level.sendParticles(ParticleTypes.SOUL, vex.getX(), vex.getY(), vex.getZ(), 10, 0.3, 0.3, 0.3, 0.02);
        }
        level.playSound(null, owner.blockPosition(), SoundEvents.EVOKER_PREPARE_SUMMON, SoundSource.PLAYERS, 1f, 1.4f);
    }

    private static void join(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide || !isBound(event.getEntity()))
            return;
        Vex vex = (Vex) event.getEntity();
        UUID owner = vex.getPersistentData().getUUID(OWNER);
        vex.targetSelector.removeAllGoals(goal -> true);
        vex.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(vex, Mob.class, 10, false, false,
            target -> target instanceof Enemy && !(target instanceof Creeper) && !isBound(target) && near(vex, owner, target, 16)));
        vex.goalSelector.addGoal(1, new Follow(vex, owner));
    }

    private static boolean near(Vex vex, UUID owner, Entity other, double reach) {
        Entity master = ((ServerLevel) vex.level()).getEntity(owner);
        return master != null && SableCompat.distanceSqr(vex.level(), master.position(), other.position()) <= reach * reach;
    }

    /** Keeps the vex's roaming round its owner; gone when the owner is. */
    private static final class Follow extends Goal {

        private final Vex vex;
        private final UUID owner;

        private Follow(Vex vex, UUID owner) {
            this.vex = vex;
            this.owner = owner;
        }

        @Override
        public boolean canUse() {
            return true;
        }

        @Override
        public void tick() {
            if (!(((ServerLevel) vex.level()).getEntity(owner) instanceof LivingEntity master) || !master.isAlive()) {
                vex.discard();
                return;
            }
            vex.setBoundOrigin(master.blockPosition().above());
            if (SableCompat.distanceSqr(vex.level(), vex.position(), master.position()) > 24 * 24) {
                vex.setTarget(null);
                vex.teleportTo(master.getX(), master.getY() + 1.5, master.getZ());
            }
        }
    }
}
