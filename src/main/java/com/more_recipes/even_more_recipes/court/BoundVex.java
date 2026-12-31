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
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.LivingExperienceDropEvent;

/**
 * A vanilla vex on somebody's side: it follows its owner, fights the monsters near them, never turns on players and fades after a
 * while. The owner is kept in the entity's persistent data, so its goals are set again when it is loaded.
 */
public final class BoundVex {

    private static final String OWNER = "createevenmorerecipes:bound_to";
    private static final String UNTIL = "createevenmorerecipes:bound_until";
    private static final int MOST = 3;

    private BoundVex() {}

    public static void register() {
        NeoForge.EVENT_BUS.addListener(BoundVex::join);
        NeoForge.EVENT_BUS.addListener(BoundVex::drops);
        NeoForge.EVENT_BUS.addListener(BoundVex::experience);
    }

    public static boolean isBound(Entity entity) {
        return entity instanceof Mob && entity.getPersistentData().hasUUID(OWNER);
    }

    public static void release(ServerLevel level, LivingEntity owner, int count, int seconds) {
        release(level, owner, EntityType.VEX, count, seconds);
    }

    /** Allies of any mob type with goals: they follow the owner, fight hostile mobs, drop nothing and leave after `seconds`. */
    public static void release(ServerLevel level, LivingEntity owner, EntityType<?> type, int count, int seconds) {
        List<Mob> mine = level.getEntitiesOfClass(Mob.class, owner.getBoundingBox().inflate(48),
            mob -> isBound(mob) && mob.getPersistentData().getUUID(OWNER).equals(owner.getUUID()));
        for (int i = 0; i < mine.size() + Math.min(count, MOST) - MOST; i++)
            mine.get(i).discard();
        for (int i = 0; i < Math.min(count, MOST); i++) {
            if (!(type.create(level) instanceof Mob mob))
                return;
            mob.moveTo(owner.getX() + level.random.nextDouble() * 2 - 1, owner.getY() + (mob instanceof Vex ? 1.5 : 0),
                owner.getZ() + level.random.nextDouble() * 2 - 1, owner.getYRot(), 0);
            mob.finalizeSpawn(level, level.getCurrentDifficultyAt(owner.blockPosition()), MobSpawnType.MOB_SUMMONED, null);
            if (mob instanceof Vex vex)
                vex.setBoundOrigin(owner.blockPosition().above());
            mob.getPersistentData().putUUID(OWNER, owner.getUUID());
            mob.getPersistentData().putLong(UNTIL, level.getGameTime() + seconds * 20L);
            level.addFreshEntity(mob);
            level.sendParticles(ParticleTypes.SOUL, mob.getX(), mob.getY(), mob.getZ(), 10, 0.3, 0.3, 0.3, 0.02);
        }
        level.playSound(null, owner.blockPosition(), SoundEvents.EVOKER_PREPARE_SUMMON, SoundSource.PLAYERS, 1f, 1.4f);
    }

    private static void join(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide || !isBound(event.getEntity()))
            return;
        Mob mob = (Mob) event.getEntity();
        UUID owner = mob.getPersistentData().getUUID(OWNER);
        mob.targetSelector.removeAllGoals(goal -> true);
        mob.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(mob, Mob.class, 10, false, false,
            target -> target instanceof Enemy && !(target instanceof Creeper) && !isBound(target) && near(mob, owner, target, 16)));
        mob.goalSelector.addGoal(1, new Follow(mob, owner));
    }

    private static void drops(LivingDropsEvent event) {
        if (isBound(event.getEntity()))
            event.setCanceled(true);
    }

    private static void experience(LivingExperienceDropEvent event) {
        if (isBound(event.getEntity()))
            event.setCanceled(true);
    }

    private static boolean near(Mob vex, UUID owner, Entity other, double reach) {
        Entity master = ((ServerLevel) vex.level()).getEntity(owner);
        return master != null && SableCompat.distanceSqr(vex.level(), master.position(), other.position()) <= reach * reach;
    }

    /** Keeps the vex's roaming round its owner; gone when the owner is. */
    private static final class Follow extends Goal {
        private final Mob mob;
        private final UUID owner;

        private Follow(Mob mob, UUID owner) {
            this.mob = mob;
            this.owner = owner;
        }

        @Override
        public boolean canUse() {
            return true;
        }

        @Override
        public void tick() {
            long until = mob.getPersistentData().getLong(UNTIL);
            if (!(((ServerLevel) mob.level()).getEntity(owner) instanceof LivingEntity master) || !master.isAlive()
                || until > 0 && mob.level().getGameTime() >= until) {
                mob.discard();
                return;
            }
            if (mob instanceof Vex vex)
                vex.setBoundOrigin(master.blockPosition().above());
            double far = SableCompat.distanceSqr(mob.level(), mob.position(), master.position());
            if (far > 24 * 24) {
                mob.setTarget(null);
                mob.teleportTo(master.getX(), master.getY() + (mob instanceof Vex ? 1.5 : 0), master.getZ());
            } else if (far > 36 && mob.getTarget() == null && mob.tickCount % 10 == 0) {
                mob.getNavigation().moveTo(master, 1.1);
            }
        }
    }
}
