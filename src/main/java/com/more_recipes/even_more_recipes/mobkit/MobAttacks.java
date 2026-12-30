package com.more_recipes.even_more_recipes.mobkit;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import com.more_recipes.even_more_recipes.compat.sable.SableCompat;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;

/**
 * The telegraphed powers of the enemy table: "mortar" (a marked spot), "beam" (an aiming line), "hook" (a chain) and
 * "turret". Each warns first, so it can be dodged. State is kept in the mob's persistent data.
 */
public final class MobAttacks {
    private static final String KEY = "createevenmorerecipes:";
    private static final ParticleOptions AIM = new DustParticleOptions(new Vector3f(1.0F, 0.15F, 0.1F), 0.6F);
    private static final ParticleOptions MARK = new DustParticleOptions(new Vector3f(1.0F, 0.55F, 0.05F), 1.2F);
    private static final ParticleOptions CHAIN = new DustParticleOptions(new Vector3f(0.35F, 0.35F, 0.4F), 1.0F);

    private MobAttacks() {
    }

    private static double distanceSqr(Mob mob, Vec3 other) {
        return SableCompat.distanceSqr(mob.level(), mob.position(), other);
    }

    private static int down(CompoundTag data, String name) {
        int left = data.getInt(KEY + name);
        if (left > 0)
            data.putInt(KEY + name, --left);
        return left;
    }

    private static boolean within(Mob mob, LivingEntity target, double min, double max) {
        if (target == null || !target.isAlive())
            return false;
        double d = distanceSqr(mob, target.position());
        return d >= min * min && d <= max * max && mob.hasLineOfSight(target);
    }

    private static void line(ServerLevel level, Vec3 from, Vec3 to, ParticleOptions particle) {
        Vec3 step = to.subtract(from);
        int points = Mth.clamp((int) (step.length() * 2), 2, 48);
        for (int i = 1; i <= points; i++) {
            Vec3 at = from.add(step.scale((double) i / points));
            level.sendParticles(particle, at.x, at.y, at.z, 1, 0, 0, 0, 0);
        }
    }

    private static Vec3 chest(LivingEntity entity) {
        return entity.position().add(0, entity.getBbHeight() * 0.6, 0);
    }

    /** The marked circle where a shell will land. */
    public static void ring(ServerLevel level, Vec3 spot, double radius) {
        for (int i = 0; i < 20; i++) {
            double a = i * Math.PI / 10;
            level.sendParticles(MARK, spot.x + Math.cos(a) * radius, spot.y + 0.1, spot.z + Math.sin(a) * radius, 1, 0, 0, 0, 0);
        }
    }

    /** A shell bursting: hurts survival players in the circle, breaks nothing. */
    public static void land(ServerLevel level, Vec3 spot, double radius, float damage, DamageSource source, SoundSource sound) {
        level.sendParticles(ParticleTypes.EXPLOSION, spot.x, spot.y + 0.5, spot.z, 5, radius / 3, 0.2, radius / 3, 0);
        level.playSound(null, spot.x, spot.y, spot.z, SoundEvents.GENERIC_EXPLODE.value(), sound, 1.5F, 1.1F);
        for (ServerPlayer player : level.players())
            if (!player.isCreative() && !player.isSpectator() && SableCompat.distanceSqr(level, spot, player.position()) <= radius * radius)
                player.hurt(source, damage);
    }

    /** radius, damage, cooldown: a ring marks where the target stands; 1.5 s later a shell lands there. */
    static void mortar(ServerLevel level, Mob mob, MobSpec.Power power) {
        CompoundTag data = mob.getPersistentData();
        LivingEntity target = mob.getTarget();
        double radius = power.d(0);
        if (data.getInt(KEY + "shell") > 0) {
            Vec3 spot = new Vec3(data.getDouble(KEY + "shellX"), data.getDouble(KEY + "shellY"), data.getDouble(KEY + "shellZ"));
            int left = down(data, "shell");
            if (left % 5 == 0)
                ring(level, spot, radius);
            if (left == 0)
                land(level, spot, radius, (float) power.d(1), mob.damageSources().explosion(mob, mob), mob.getSoundSource());
        } else if (down(data, "mortar") <= 0 && within(mob, target, 4, 28)) {
            data.putInt(KEY + "mortar", power.i(2));
            data.putInt(KEY + "shell", 30);
            data.putDouble(KEY + "shellX", target.getX());
            data.putDouble(KEY + "shellY", target.getY());
            data.putDouble(KEY + "shellZ", target.getZ());
            mob.playSound(SoundEvents.FIREWORK_ROCKET_LAUNCH, 2.0F, 0.6F);
        }
    }

    /**
     * radius, damage, cooldown: it digs in (unseen, unharmed), tracks its target under the ground, marks the spot for the
     * last second and bursts up there.
     */
    static void burrow(ServerLevel level, Mob mob, MobSpec.Power power) {
        CompoundTag data = mob.getPersistentData();
        LivingEntity target = mob.getTarget();
        double radius = power.d(0);
        if (data.getInt(KEY + "dig") > 0) {
            int left = down(data, "dig");
            if (left > 20 && target != null && target.isAlive()) {
                data.putDouble(KEY + "digX", target.getX());
                data.putDouble(KEY + "digY", target.getY());
                data.putDouble(KEY + "digZ", target.getZ());
            }
            Vec3 spot = new Vec3(data.getDouble(KEY + "digX"), data.getDouble(KEY + "digY"), data.getDouble(KEY + "digZ"));
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.COARSE_DIRT.defaultBlockState()),
                spot.x, spot.y + 0.1, spot.z, 4, 0.4, 0.05, 0.4, 0.05);
            if (left <= 20 && left % 4 == 0)
                ring(level, spot, radius);
            mob.setDeltaMovement(Vec3.ZERO);
            if (left == 0) {
                mob.randomTeleport(spot.x, spot.y, spot.z, false);
                mob.setInvisible(false);
                mob.setInvulnerable(false);
                mob.setNoAi(false);
                land(level, spot, radius, (float) power.d(1), mob.damageSources().mobAttack(mob), mob.getSoundSource());
            }
        } else if (down(data, "burrow") <= 0 && mob.onGround()
            && within(mob, target, 4, 24)) {
            data.putInt(KEY + "burrow", power.i(2));
            data.putInt(KEY + "dig", 50);
            data.putDouble(KEY + "digX", target.getX());
            data.putDouble(KEY + "digY", target.getY());
            data.putDouble(KEY + "digZ", target.getZ());
            mob.setInvisible(true);
            mob.setInvulnerable(true);
            mob.setNoAi(true);
            mob.playSound(SoundEvents.ROOTED_DIRT_BREAK, 2.0F, 0.6F);
        }
    }

    /**
     * cooldown: digs in like the burrow, but comes up beside its target (never under it) and strikes no blow of its own; the
     * spot is marked while it is down.
     */
    static void tunnel(ServerLevel level, Mob mob, MobSpec.Power power) {
        CompoundTag data = mob.getPersistentData();
        LivingEntity target = mob.getTarget();
        if (data.getInt(KEY + "dug") > 0) {
            int left = down(data, "dug");
            Vec3 spot = new Vec3(data.getDouble(KEY + "digX"), data.getDouble(KEY + "digY"), data.getDouble(KEY + "digZ"));
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.COARSE_DIRT.defaultBlockState()),
                spot.x, spot.y + 0.1, spot.z, 4, 0.4, 0.05, 0.4, 0.05);
            mob.setDeltaMovement(Vec3.ZERO);
            if (left == 0) {
                mob.randomTeleport(spot.x, spot.y, spot.z, false);
                mob.setInvisible(false);
                mob.setInvulnerable(false);
                mob.setNoAi(false);
                mob.playSound(SoundEvents.ROOTED_DIRT_BREAK, 2.0F, 0.9F);
            }
        } else if (down(data, "tunnel") <= 0 && mob.onGround() && within(mob, target, 5, 24)) {
            double side = level.getRandom().nextBoolean() ? 1 : -1;
            Vec3 look = Vec3.directionFromRotation(0, target.getYRot());
            Vec3 spot = target.position().add(-look.z * side * 2.5, 0, look.x * side * 2.5);
            if (!level.noCollision(mob, mob.getDimensions(mob.getPose()).makeBoundingBox(spot.add(0, 0.05, 0))))
                spot = target.position();
            data.putInt(KEY + "tunnel", power.i(0));
            data.putInt(KEY + "dug", 30);
            data.putDouble(KEY + "digX", spot.x);
            data.putDouble(KEY + "digY", spot.y);
            data.putDouble(KEY + "digZ", spot.z);
            mob.setInvisible(true);
            mob.setInvulnerable(true);
            mob.setNoAi(true);
            mob.playSound(SoundEvents.ROOTED_DIRT_BREAK, 2.0F, 0.6F);
        }
    }

    /** range, cooldown: leaves a Legion Mine behind it while its target is near. Needs mob griefing. */
    static void mines(ServerLevel level, Mob mob, MobSpec.Power power) {
        LivingEntity target = mob.getTarget();
        if (down(mob.getPersistentData(), "mines") > 0 || target == null || !mob.onGround()
            || distanceSqr(mob, target.position()) > power.d(0) * power.d(0)
            || !level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING))
            return;
        BlockPos at = mob.blockPosition();
        BlockState mine = BuiltInRegistries.BLOCK.get(ResourceLocation.parse("createevenmorerecipes:legion_mine"))
            .defaultBlockState();
        if (level.getBlockState(at).isAir() && level.getBlockState(at.below()).isFaceSturdy(level, at.below(), Direction.UP)) {
            mob.getPersistentData().putInt(KEY + "mines", power.i(1));
            level.setBlockAndUpdate(at, mine);
            mob.playSound(SoundEvents.TRIPWIRE_CLICK_ON, 1.0F, 0.7F);
        }
    }

    /** range, damage, cooldown: a red line for 2 s, then a heavy shot. Breaking sight stops it; it cannot aim up close. */
    static void beam(ServerLevel level, Mob mob, MobSpec.Power power) {
        CompoundTag data = mob.getPersistentData();
        LivingEntity target = mob.getTarget();
        if (data.getInt(KEY + "aim") > 0) {
            if (!within(mob, target, 6, power.d(0) + 4)) {
                data.putInt(KEY + "aim", 0);
                return;
            }
            mob.getNavigation().stop();
            mob.getLookControl().setLookAt(target, 30.0F, 30.0F);
            int left = down(data, "aim");
            if (left % 2 == 0)
                line(level, mob.getEyePosition(), chest(target), AIM);
            if (left == 10)
                mob.playSound(SoundEvents.NOTE_BLOCK_BELL.value(), 2.0F, 2.0F);
            if (left == 0) {
                level.sendParticles(ParticleTypes.CRIT, target.getX(), target.getY(0.6), target.getZ(), 15, 0.3, 0.3, 0.3, 0.4);
                mob.playSound(SoundEvents.CROSSBOW_SHOOT, 2.0F, 0.6F);
                target.hurt(mob.damageSources().mobAttack(mob), (float) power.d(1));
            }
        } else if (down(data, "beam") <= 0 && within(mob, target, 8, power.d(0))) {
            data.putInt(KEY + "beam", power.i(2));
            data.putInt(KEY + "aim", 40);
            mob.playSound(SoundEvents.SPYGLASS_USE, 2.0F, 1.0F);
        }
    }

    /** range, cooldown: throws a chain and drags one player out of cover. */
    static void hook(ServerLevel level, Mob mob, MobSpec.Power power) {
        CompoundTag data = mob.getPersistentData();
        LivingEntity target = mob.getTarget();
        if (data.getInt(KEY + "chain") > 0) {
            if (!within(mob, target, 0, power.d(0) + 2)) {
                data.putInt(KEY + "chain", 0);
                return;
            }
            int left = down(data, "chain");
            line(level, chest(mob), chest(target), CHAIN);
            if (left == 0) {
                Vec3 pull = mob.position().subtract(target.position()).multiply(1, 0, 1).normalize()
                    .scale(0.4 + Math.sqrt(distanceSqr(mob, target.position())) * 0.12);
                target.push(pull.x, 0.4, pull.z);
                target.hurtMarked = true;
                mob.playSound(SoundEvents.CHAIN_BREAK, 2.0F, 0.6F);
            }
        } else if (down(data, "hook") <= 0 && within(mob, target, 5, power.d(0))) {
            data.putInt(KEY + "hook", power.i(1));
            data.putInt(KEY + "chain", 15);
            mob.playSound(SoundEvents.CHAIN_PLACE, 2.0F, 0.7F);
        }
    }

    /** range, damage, cooldown: turns 3 degrees a tick and only fires at what is in front of it. */
    static void turret(ServerLevel level, Mob mob, MobSpec.Power power) {
        CompoundTag data = mob.getPersistentData();
        LivingEntity target = mob.getTarget();
        int left = down(data, "turret");
        if (!within(mob, target, 0, power.d(0))) {
            mob.setYBodyRot(mob.yHeadRot);
            return;
        }
        Vec3 to = target.position().subtract(mob.position());
        float wanted = (float) (Mth.atan2(to.z, to.x) * Mth.RAD_TO_DEG) - 90.0F;
        float yaw = Mth.approachDegrees(mob.yHeadRot, wanted, 3.0F);
        mob.setYRot(yaw);
        mob.setYBodyRot(yaw);
        mob.setYHeadRot(yaw);
        mob.setXRot((float) -(Mth.atan2(chest(target).y - mob.getEyeY(), to.horizontalDistance()) * Mth.RAD_TO_DEG));
        if (left <= 0 && Math.abs(Mth.wrapDegrees(wanted - yaw)) < 15) {
            data.putInt(KEY + "turret", power.i(2));
            Arrow arrow = new Arrow(level, mob, new ItemStack(Items.ARROW), null);
            Vec3 aim = chest(target).subtract(arrow.position());
            arrow.shoot(aim.x, aim.y + aim.horizontalDistance() * 0.04, aim.z, 2.5F, 2.0F);
            arrow.setBaseDamage(power.d(1) / 2.5);
            arrow.pickup = AbstractArrow.Pickup.DISALLOWED;
            level.addFreshEntity(arrow);
            mob.playSound(SoundEvents.DISPENSER_LAUNCH, 1.5F, 0.8F);
        }
    }
}
