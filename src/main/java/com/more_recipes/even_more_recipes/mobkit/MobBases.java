package com.more_recipes.even_more_recipes.mobkit;

import com.more_recipes.even_more_recipes.ruins.ShieldBearer;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.RangedAttackGoal;
import net.minecraft.world.entity.ai.goal.RangedCrossbowAttackGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Bogged;
import net.minecraft.world.entity.monster.Husk;
import net.minecraft.world.entity.monster.Pillager;
import net.minecraft.world.entity.monster.Skeleton;
import net.minecraft.world.entity.monster.SpellcasterIllager;
import net.minecraft.world.entity.monster.Spider;
import net.minecraft.world.entity.monster.Stray;
import net.minecraft.world.entity.monster.Vindicator;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.monster.breeze.Breeze;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.raid.Raider;
import net.minecraft.world.level.Level;

/** The vanilla mobs a table enemy can be built on. They only stop what vanilla would change about them. */
public final class MobBases {
    private MobBases() {
    }

    public static class Zombies extends Zombie implements TableMob {
        public Zombies(EntityType<? extends Zombie> type, Level level) {
            super(type, level);
        }

        @Override
        protected boolean isSunSensitive() {
            return false;
        }

        @Override
        protected boolean convertsInWater() {
            return false;
        }
    }

    public static class Husks extends Husk implements TableMob {
        public Husks(EntityType<? extends Husk> type, Level level) {
            super(type, level);
        }

        @Override
        protected boolean convertsInWater() {
            return false;
        }
    }

    public static class Skeletons extends Skeleton implements TableMob {
        public Skeletons(EntityType<? extends Skeleton> type, Level level) {
            super(type, level);
        }

        @Override
        protected boolean isSunBurnTick() {
            return false;
        }
    }

    public static class Strays extends Stray implements TableMob {
        public Strays(EntityType<? extends Stray> type, Level level) {
            super(type, level);
        }

        @Override
        protected boolean isSunBurnTick() {
            return false;
        }
    }

    public static class Boggeds extends Bogged implements TableMob {
        public Boggeds(EntityType<? extends Bogged> type, Level level) {
            super(type, level);
        }

        @Override
        protected boolean isSunBurnTick() {
            return false;
        }

        @Override
        public boolean readyForShearing() {
            return false;
        }
    }

    public static class Spiders extends Spider implements TableMob {
        public Spiders(EntityType<? extends Spider> type, Level level) {
            super(type, level);
        }
    }

    public static class Breezes extends Breeze implements TableMob {
        public Breezes(EntityType<? extends Breeze> type, Level level) {
            super(type, level);
        }
    }

    public static class Pillagers extends Pillager implements TableMob {
        public Pillagers(EntityType<? extends Pillager> type, Level level) {
            super(type, level);
        }

        /** With anything but a crossbow in hand it lobs instead of shooting. */
        @Override
        protected void registerGoals() {
            super.registerGoals();
            MobSpec spec = MobKit.spec(getType());
            if (spec != null && spec.power("lob") != null && !spec.holds().equals("minecraft:crossbow")) {
                goalSelector.removeAllGoals(goal -> goal instanceof RangedCrossbowAttackGoal);
                goalSelector.addGoal(3, new RangedAttackGoal(this, 1.0, spec.power("lob").i(2), 12.0F));
            }
        }

        @Override
        public void performRangedAttack(LivingEntity target, float distanceFactor) {
            MobSpec spec = MobKit.spec(getType());
            if (spec.power("lob") != null && !spec.holds().equals("minecraft:crossbow"))
                MobPowers.lob(this, target, spec.power("lob"));
            else
                super.performRangedAttack(target, distanceFactor);
        }

        @Override
        public boolean canJoinRaid() {
            return false;
        }
    }

    public static class Vindicators extends Vindicator implements TableMob, ShieldBearer {
        private static final EntityDataAccessor<Boolean> SHIELD_DOWN =
            SynchedEntityData.defineId(Vindicators.class, EntityDataSerializers.BOOLEAN);

        public Vindicators(EntityType<? extends Vindicator> type, Level level) {
            super(type, level);
        }

        @Override
        protected void defineSynchedData(SynchedEntityData.Builder builder) {
            super.defineSynchedData(builder);
            builder.define(SHIELD_DOWN, false);
        }

        @Override
        public boolean isShieldDown() {
            return entityData.get(SHIELD_DOWN);
        }

        public void shieldDown(boolean down) {
            entityData.set(SHIELD_DOWN, down);
        }

        @Override
        public boolean canJoinRaid() {
            return false;
        }
    }

    /** An evoker's body that keeps its distance; what it does for its side comes from the table. */
    public static class Casters extends SpellcasterIllager implements TableMob {
        public Casters(EntityType<? extends Casters> type, Level level) {
            super(type, level);
        }

        @Override
        protected void registerGoals() {
            super.registerGoals();
            goalSelector.addGoal(0, new FloatGoal(this));
            goalSelector.addGoal(2, new AvoidEntityGoal<>(this, Player.class, 8.0F, 0.6, 1.0));
            goalSelector.addGoal(8, new RandomStrollGoal(this, 0.6));
            goalSelector.addGoal(9, new LookAtPlayerGoal(this, Player.class, 12.0F, 1.0F));
            targetSelector.addGoal(1, new HurtByTargetGoal(this, Raider.class).setAlertOthers());
            targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
        }

        @Override
        protected SoundEvent getCastingSoundEvent() {
            return SoundEvents.EVOKER_CAST_SPELL;
        }

        @Override
        protected SoundEvent getAmbientSound() {
            return SoundEvents.EVOKER_AMBIENT;
        }

        @Override
        protected SoundEvent getDeathSound() {
            return SoundEvents.EVOKER_DEATH;
        }

        @Override
        protected SoundEvent getHurtSound(DamageSource source) {
            return SoundEvents.EVOKER_HURT;
        }

        @Override
        public SoundEvent getCelebrateSound() {
            return SoundEvents.EVOKER_CELEBRATE;
        }

        @Override
        public void applyRaidBuffs(ServerLevel level, int wave, boolean unused) {
        }

        @Override
        public boolean canJoinRaid() {
            return false;
        }
    }
}
