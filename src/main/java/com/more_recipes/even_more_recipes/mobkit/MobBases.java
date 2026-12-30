package com.more_recipes.even_more_recipes.mobkit;

import java.util.Comparator;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Illusioner;
import net.minecraft.world.entity.monster.Ravager;
import java.util.EnumSet;
import com.more_recipes.even_more_recipes.compat.sable.SableCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LeapAtTargetGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import com.more_recipes.even_more_recipes.ruins.ShieldBearer;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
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

        /** With anything but a crossbow in hand it lobs instead of shooting; with a trident it keeps its distance. */
        @Override
        protected void registerGoals() {
            super.registerGoals();
            MobSpec spec = MobKit.spec(getType());
            if (spec != null && (spec.power("mortar") != null || spec.power("beam") != null
                || spec.holds().equals("minecraft:trident"))) {
                goalSelector.removeAllGoals(goal -> goal instanceof RangedCrossbowAttackGoal);
                goalSelector.addGoal(3, new KeepRange(this));
            } else if (spec != null && spec.power("lob") != null && !spec.holds().equals("minecraft:crossbow")) {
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
        public void applyRaidBuffs(ServerLevel level, int wave, boolean unused) {
        }

        @Override
        public boolean canJoinRaid() {
            return getCurrentRaid() != null; // only the raid it was sent with (court/CourtRaids)
        }

        /** No random raid captains: the head slot is the table's. */
        @Override
        public boolean canBeLeader() {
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
        public void applyRaidBuffs(ServerLevel level, int wave, boolean unused) {
        }

        @Override
        public boolean canJoinRaid() {
            return getCurrentRaid() != null; // only the raid it was sent with (court/CourtRaids)
        }

        /** No random raid captains: the head slot is the table's. */
        @Override
        public boolean canBeLeader() {
            return false;
        }
    }

    /** The vanilla illusioner with its mirror images, blindness and bow. */
    public static class Illusioners extends Illusioner implements TableMob {
        public Illusioners(EntityType<? extends Illusioner> type, Level level) {
            super(type, level);
        }

        @Override
        public void applyRaidBuffs(ServerLevel level, int wave, boolean unused) {
        }

        @Override
        public boolean canJoinRaid() {
            return getCurrentRaid() != null; // only the raid it was sent with (court/CourtRaids)
        }

        @Override
        public boolean canBeLeader() {
            return false;
        }
    }

    public static class Ravagers extends Ravager implements TableMob {
        public Ravagers(EntityType<? extends Ravager> type, Level level) {
            super(type, level);
        }

        @Override
        public void applyRaidBuffs(ServerLevel level, int wave, boolean unused) {
        }

        @Override
        public boolean canJoinRaid() {
            return getCurrentRaid() != null; // only the raid it was sent with (court/CourtRaids)
        }

        @Override
        public boolean canBeLeader() {
            return false;
        }
    }

    /** For a shooter without a crossbow: stays 7 to 16 blocks from its target and keeps it in sight. */
    private static final class KeepRange extends Goal {
        private final PathfinderMob mob;

        KeepRange(PathfinderMob mob) {
            this.mob = mob;
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            return mob.getTarget() != null && mob.getTarget().isAlive();
        }

        @Override
        public void stop() {
            mob.setAggressive(false);
            mob.getNavigation().stop();
        }

        @Override
        public void tick() {
            LivingEntity target = mob.getTarget();
            if (target == null)
                return;
            mob.setAggressive(true);
            mob.getLookControl().setLookAt(target, 30.0F, 30.0F);
            if (mob.tickCount % 10 != 0)
                return;
            double distance = SableCompat.distanceSqr(mob.level(), mob.position(), target.position());
            if (distance > 16 * 16 || !mob.hasLineOfSight(target)) {
                mob.getNavigation().moveTo(target, 1.0);
            } else if (distance < 7 * 7) {
                Vec3 away = DefaultRandomPos.getPosAway(mob, 12, 5, target.position());
                if (away != null)
                    mob.getNavigation().moveTo(away.x, away.y, away.z, 1.1);
            } else {
                mob.getNavigation().stop();
            }
        }
    }

    /** A wolf that is never anything but hostile: no taming, breeding or anger timers. */
    public static class Wolves extends Wolf implements TableMob, Enemy {
        public Wolves(EntityType<? extends Wolf> type, Level level) {
            super(type, level);
        }

        @Override
        protected void registerGoals() {
            goalSelector.addGoal(1, new FloatGoal(this));
            goalSelector.addGoal(4, new LeapAtTargetGoal(this, 0.4F));
            goalSelector.addGoal(5, new MeleeAttackGoal(this, 1.2, true));
            goalSelector.addGoal(8, new WaterAvoidingRandomStrollGoal(this, 1.0));
            goalSelector.addGoal(10, new LookAtPlayerGoal(this, Player.class, 8.0F));
            targetSelector.addGoal(3, new HurtByTargetGoal(this, Raider.class).setAlertOthers());
            targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, Player.class, true));
        }

        @Override
        public float getTailAngle() {
            return 1.54F;
        }

        @Override
        public InteractionResult mobInteract(Player player, InteractionHand hand) {
            return InteractionResult.PASS;
        }

        @Override
        public boolean isFood(ItemStack stack) {
            return false;
        }

        @Override
        public boolean canBeLeashed() {
            return false;
        }

        @Override
        protected void applyTamingSideEffects() {
        }

        @Override
        public float getWalkTargetValue(BlockPos pos, LevelReader level) {
            return 0.0F;
        }

        @Override
        public boolean removeWhenFarAway(double distance) {
            return true;
        }

        @Override
        protected boolean shouldDespawnInPeaceful() {
            return true;
        }
    }

    /** A war machine that walks: it turns slowly, so its back can be reached. */
    public static class Walkers extends Monster implements TableMob {
        public Walkers(EntityType<? extends Walkers> type, Level level) {
            super(type, level);
        }

        @Override
        protected void registerGoals() {
            goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0, true));
            goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, 0.8));
            goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 16.0F));
            targetSelector.addGoal(1, new HurtByTargetGoal(this, Raider.class));
            targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
        }

        @Override
        public void tick() {
            float before = yBodyRot;
            super.tick();
            yBodyRot = Mth.approachDegrees(before, yBodyRot, 3.0F);
        }

        @Override
        protected SoundEvent getHurtSound(DamageSource source) {
            return SoundEvents.IRON_GOLEM_HURT;
        }

        @Override
        protected SoundEvent getDeathSound() {
            return SoundEvents.IRON_GOLEM_DEATH;
        }

        @Override
        protected void playStepSound(BlockPos pos, BlockState state) {
            playSound(SoundEvents.IRON_GOLEM_STEP, 1.0F, 0.8F);
        }
    }

    /** A gun on a post: it never moves; the "turret" power aims and fires it. */
    public static class Turrets extends Monster implements TableMob {
        public Turrets(EntityType<? extends Turrets> type, Level level) {
            super(type, level);
        }

        @Override
        protected void registerGoals() {
            targetSelector.addGoal(1, new HurtByTargetGoal(this, Raider.class));
            targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
        }

        @Override
        public boolean isPushable() {
            return false;
        }

        @Override
        protected void pushEntities() {
        }

        @Override
        protected SoundEvent getHurtSound(DamageSource source) {
            return SoundEvents.IRON_GOLEM_HURT;
        }

        @Override
        protected SoundEvent getDeathSound() {
            return SoundEvents.IRON_GOLEM_DEATH;
        }
    }

    /**
     * A small flying machine: it hovers over the nearest other war machine, or over its target when it has none. What it
     * does comes from the table.
     */
    public static class Drones extends Monster implements TableMob {
        private LivingEntity anchor;

        public Drones(EntityType<? extends Drones> type, Level level) {
            super(type, level);
            setNoGravity(true);
        }

        @Override
        protected void registerGoals() {
            targetSelector.addGoal(1, new HurtByTargetGoal(this, Raider.class));
            targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
        }

        @Override
        public void aiStep() {
            super.aiStep();
            setNoGravity(true);
            if (level().isClientSide || !isAlive())
                return;
            if (tickCount % 20 == 1 || anchor != null && !anchor.isAlive())
                anchor = level().getEntitiesOfClass(Mob.class, getBoundingBox().inflate(16),
                        other -> other != this && other.isAlive() && MobPowers.isMachine(other) && !(other instanceof Drones))
                    .stream().min(Comparator.comparingDouble(this::distanceToSqr)).orElse(null);
            LivingEntity over = anchor != null ? anchor : getTarget();
            Vec3 want = Vec3.ZERO;
            if (over != null) {
                Vec3 goal = over.position().add(0, over.getBbHeight() + 1.2, 0);
                Vec3 to = goal.subtract(position());
                want = to.lengthSqr() > 1 ? to.normalize().scale(0.18) : to.scale(0.1);
                lookAt(over, 10, 30);
            }
            setDeltaMovement(want.add(0, Math.sin(tickCount * 0.15) * 0.01, 0));
        }

        @Override
        public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
            return false;
        }

        @Override
        protected SoundEvent getHurtSound(DamageSource source) {
            return SoundEvents.ARMOR_STAND_HIT;
        }

        @Override
        protected SoundEvent getDeathSound() {
            return SoundEvents.ARMOR_STAND_BREAK;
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
            // in a raid the village is fair game too
            targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, AbstractVillager.class, 10, true, false,
                villager -> getCurrentRaid() != null));
            targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, IronGolem.class, 10, true, false,
                golem -> getCurrentRaid() != null));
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
            return getCurrentRaid() != null; // only the raid it was sent with (court/CourtRaids)
        }
    }
}
