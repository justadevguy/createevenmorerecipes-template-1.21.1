package com.more_recipes.even_more_recipes.ownedkit;

import com.more_recipes.even_more_recipes.acts.Acts;
import com.more_recipes.even_more_recipes.arsenal.OwnedMachine;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.SitWhenOrderedToGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtTargetGoal;
import net.minecraft.world.entity.ai.goal.FollowOwnerGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;

/** A "walker", "guard", "hover" or "turret" of the table. Every few ticks it runs the line's actions on hostile mobs it can see. */
public class KitMachine extends OwnedMachine {
    private BlockPos post;
    private boolean placed;

    public KitMachine(EntityType<? extends TamableAnimal> type, Level level) {
        super(type, level);
        if (spec().kind().equals("hover"))
            setNoGravity(true);
    }

    public OwnedSpec spec() {
        return OwnedKit.spec(getType());
    }

    @Override
    protected Item kit() {
        return OwnedKit.KITS.get(spec().id()).get();
    }

    @Override
    protected boolean isRepair(ItemStack stack) {
        return BuiltInRegistries.ITEM.getKey(stack.getItem()).equals(ResourceLocation.parse(spec().repair()));
    }

    @Override
    protected void registerGoals() {
        if (guard()) {
            guardGoals();
            return;
        }
        if (!spec().kind().equals("walker"))
            return;
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new SitWhenOrderedToGoal(this));
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.15, true));
        goalSelector.addGoal(3, new FollowOwnerGoal(this, 1.1, 6, 3));
        goalSelector.addGoal(4, new LookAtPlayerGoal(this, Player.class, 8));
        goalSelector.addGoal(5, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new OwnerHurtByTargetGoal(this));
        targetSelector.addGoal(2, new OwnerHurtTargetGoal(this));
        targetSelector.addGoal(3, new HurtByTargetGoal(this));
        targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, Mob.class, 10, true, false,
            mob -> mob instanceof Enemy && !(mob instanceof Creeper) && getOwner() != null && mob.distanceToSqr(getOwner()) < 256));
    }

    private boolean guard() {
        return spec().kind().equals("guard");
    }

    /** A guard holds the spot it was told to stay at, fights what comes near it and walks back. */
    private void guardGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.15, true));
        goalSelector.addGoal(3, new ReturnToPost());
        goalSelector.addGoal(4, new FollowOwnerGoal(this, 1.1, 6, 3)); // does nothing while ordered to stay
        goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 8));
        goalSelector.addGoal(6, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Mob.class, 10, true, false,
            mob -> mob instanceof Enemy && !(mob instanceof Creeper) && nearPost(mob.blockPosition())));
    }

    private boolean nearPost(BlockPos at) {
        return at.closerThan(post != null ? post : blockPosition(), spec().range());
    }

    private class ReturnToPost extends Goal {
        ReturnToPost() {
            setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            return post != null && getTarget() == null && !post.closerThan(blockPosition(), 2);
        }

        @Override
        public void tick() {
            if (getNavigation().isDone())
                getNavigation().moveTo(post.getX() + 0.5, post.getY(), post.getZ() + 0.5, 1.0);
        }
    }

    /** A new guard stays where it was placed; the post follows the last "stay" order. */
    private void keepPost() {
        if (!placed) {
            placed = true;
            setOrderedToSit(true);
        }
        if (!isOrderedToSit())
            post = null;
        else if (post == null)
            post = blockPosition();
        LivingEntity target = getTarget();
        if (target != null && post != null && !post.closerThan(target.blockPosition(), spec().range() + 4))
            setTarget(null);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("placed", placed);
        if (post != null)
            tag.putLong("post", post.asLong());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        placed = tag.getBoolean("placed");
        post = tag.contains("post") ? BlockPos.of(tag.getLong("post")) : null;
    }

    @Override
    public boolean wantsToAttack(LivingEntity target, LivingEntity owner) {
        return target instanceof Enemy && !(target instanceof Creeper);
    }

    @Override
    public boolean canAttack(LivingEntity target) {
        return target instanceof Enemy && super.canAttack(target);
    }

    @Override
    public boolean isPushable() {
        return !spec().kind().equals("turret") && super.isPushable();
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!(level() instanceof ServerLevel server) || !isAlive())
            return;
        OwnedSpec spec = spec();
        if (guard())
            keepPost();
        if (spec.kind().equals("hover"))
            hover(server, spec);
        else if (isNoGravity()) // hung from a ceiling: stays put
            setDeltaMovement(Vec3.ZERO);
        if (spec.every() > 0 && tickCount % spec.every() == 0)
            act(server, spec);
    }

    private void hover(ServerLevel server, OwnedSpec spec) {
        setNoGravity(true);
        LivingEntity owner = getOwner();
        Vec3 want = Vec3.ZERO;
        if (!isOrderedToSit() && owner != null && owner.level() == server) {
            Vec3 goal = owner.position().add(owner.getLookAngle().multiply(1, 0, 1).normalize().scale(-1.2)).add(0, spec.fly(), 0);
            if (position().distanceToSqr(goal) > 256)
                moveTo(goal.x, goal.y, goal.z, getYRot(), getXRot());
            else
                want = goal.subtract(position()).scale(0.2);
            face(owner.getYRot());
        }
        setDeltaMovement(want.add(0, Math.sin(tickCount * 0.15) * 0.01, 0));
    }

    private void face(float yaw) {
        setYRot(yaw);
        yBodyRot = yaw;
        yHeadRot = yaw;
    }

    private void act(ServerLevel server, OwnedSpec spec) {
        List<Mob> seen = Acts.hostiles(server, position(), spec.range()).stream()
            .filter(m -> m.distanceToSqr(this) <= spec.range() * spec.range() && hasLineOfSight(m)
                && (spec.only().isEmpty() || m.getType().is(TagKey.create(Registries.ENTITY_TYPE, ResourceLocation.parse(spec.only())))))
            .sorted(Comparator.comparingDouble(this::distanceToSqr)).limit(spec.all() ? 64 : 1).toList();
        if (seen.isEmpty())
            return;
        Vec3 to = seen.get(0).position().subtract(position());
        if (spec.kind().equals("turret"))
            face((float) (Mth.atan2(to.z, to.x) * Mth.RAD_TO_DEG) - 90);
        if (!spec.beam().isEmpty())
            for (LivingEntity target : seen) {
                Vec3 from = getEyePosition(), line = target.getEyePosition().subtract(from);
                for (double along = 0.6; along < line.length(); along += 0.6) {
                    Vec3 at = from.add(line.normalize().scale(along));
                    Acts.particles(server, at, spec.beam(), 1, 0.02);
                }
            }
        Acts.run(Acts.Ctx.of(this, seen), spec.does());
    }

    @Override
    public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
        return !spec().kind().equals("hover") && super.causeFallDamage(distance, multiplier, source);
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return guard() ? SoundEvents.VILLAGER_HURT : SoundEvents.IRON_GOLEM_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return guard() ? SoundEvents.VILLAGER_DEATH : SoundEvents.IRON_GOLEM_DEATH;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        playSound(SoundEvents.IRON_GOLEM_STEP, 0.4F, 1.3F);
    }
}
