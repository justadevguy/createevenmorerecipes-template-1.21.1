package com.more_recipes.even_more_recipes.ruins;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.entity.raid.Raider;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

/** A Sapper's thrown charge: it lies where it lands and blows 25 ticks after the throw, without breaking blocks. */
public class SapperCharge extends ThrowableItemProjectile {
    private static final int FUSE = 25;
    private static final float POWER = 1.8F;
    private static final float DAMAGE_SCALE = 0.4F;
    private static final ExplosionDamageCalculator CALCULATOR = new ExplosionDamageCalculator() {
        @Override
        public boolean shouldDamageEntity(Explosion explosion, Entity entity) {
            return !(entity instanceof RuinEnemy) && !(entity instanceof Raider);
        }

        @Override
        public float getEntityDamageAmount(Explosion explosion, Entity entity) {
            return super.getEntityDamageAmount(explosion, entity) * DAMAGE_SCALE;
        }
    };

    private int fuse = FUSE;

    public SapperCharge(EntityType<? extends SapperCharge> type, Level level) {
        super(type, level);
    }

    public SapperCharge(LivingEntity thrower, Level level) {
        super(Ruins.SAPPER_CHARGE.get(), thrower, level);
    }

    @Override
    protected Item getDefaultItem() {
        return Items.FIRE_CHARGE;
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) {
            level().addParticle(ParticleTypes.SMOKE, getX(), getY() + 0.2, getZ(), 0, 0.02, 0);
        } else if (--fuse <= 0) {
            explode();
        }
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        super.onHitBlock(result);
        setDeltaMovement(Vec3.ZERO);
        setNoGravity(true);
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        if (!level().isClientSide && !(result.getEntity() instanceof RuinEnemy))
            explode();
    }

    private void explode() {
        if (isRemoved())
            return;
        level().explode(this, null, CALCULATOR, getX(), getY(), getZ(), POWER, false, Level.ExplosionInteraction.NONE);
        discard();
    }
}
