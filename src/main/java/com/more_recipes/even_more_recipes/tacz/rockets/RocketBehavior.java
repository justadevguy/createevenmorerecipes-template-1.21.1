package com.more_recipes.even_more_recipes.tacz.rockets;

import com.tacz.guns.entity.EntityKineticBullet;

import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Java behaviour of the Guided and Cluster rockets, called from the TaCZ mixins. Guide: tacz.md "TaCZ Rockets". */
public final class RocketBehavior {

    private static final double RANGE = 128.0;
    private static final double TURN = 0.12;
    private static final int STRAIGHT_TICKS = 8;
    private static final int BOMBLETS = 8;

    private RocketBehavior() {}

    /** Steers a Guided Rocket toward the point its shooter is aiming at (first entity or block along the look ray). */
    public static void steer(EntityKineticBullet bullet) {
        if (!Rockets.GUIDED_ROCKET.equals(bullet.getAmmoId()) || bullet.tickCount < STRAIGHT_TICKS) {
            return;
        }
        if (!(bullet.getOwner() instanceof LivingEntity owner) || !owner.isAlive()) {
            return;
        }
        Vec3 motion = bullet.getDeltaMovement();
        double speed = motion.length();
        if (speed < 1.0E-3) {
            return;
        }
        Level level = bullet.level();
        Vec3 eye = owner.getEyePosition();
        Vec3 look = owner.getLookAngle();
        Vec3 far = eye.add(look.scale(RANGE));
        HitResult block = level.clip(new ClipContext(eye, far, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, owner));
        Vec3 target = block.getLocation();
        AABB box = owner.getBoundingBox().expandTowards(look.scale(RANGE)).inflate(1.0);
        EntityHitResult entity = ProjectileUtil.getEntityHitResult(level, owner, eye, far, box,
            e -> e != bullet && !e.isSpectator() && e.isPickable(), 0.3f);
        if (entity != null && entity.getLocation().distanceToSqr(eye) < target.distanceToSqr(eye)) {
            target = entity.getEntity().getBoundingBox().getCenter();
        }
        Vec3 want = target.subtract(bullet.position());
        if (want.lengthSqr() < 4.0) {
            return;
        }
        Vec3 dir = motion.scale(1.0 / speed).lerp(want.normalize(), TURN).normalize();
        bullet.setDeltaMovement(dir.scale(speed));
    }

    /** Called when a TaCZ explosion starts: a Cluster Rocket sheds bomblets around the blast point. */
    public static void burst(Entity owner, Entity exploder, Vec3 pos) {
        if (!(exploder instanceof EntityKineticBullet bullet)) {
            return;
        }
        Level level = exploder.level();
        if (level.isClientSide()) {
            return;
        }
        if (Rockets.CRYO_ROCKET.equals(bullet.getAmmoId())) {
            if (level instanceof net.minecraft.server.level.ServerLevel server) {
                com.more_recipes.even_more_recipes.deepfreeze.FreezeBurst.blast(server, pos,
                    com.more_recipes.even_more_recipes.deepfreeze.DeepFreeze.CRYO_ROCKET_RADIUS, 360, 200, 6.0f);
            }
            return;
        }
        if (!Rockets.CLUSTER_ROCKET.equals(bullet.getAmmoId())) {
            return;
        }
        RandomSource random = level.getRandom();
        for (int i = 0; i < BOMBLETS; i++) {
            ClusterBombletEntity bomblet = new ClusterBombletEntity(level, pos.x, pos.y + 0.3, pos.z,
                20 + random.nextInt(20));
            if (owner != null) {
                bomblet.setOwner(owner);
            }
            double angle = Mth.TWO_PI * i / BOMBLETS + random.nextDouble() * 0.4;
            double out = 0.25 + random.nextDouble() * 0.2;
            bomblet.setDeltaMovement(Math.cos(angle) * out, 0.3 + random.nextDouble() * 0.2, Math.sin(angle) * out);
            level.addFreshEntity(bomblet);
        }
    }
}
