package com.more_recipes.even_more_recipes.tacz.rockets;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

/**
 * A bomblet shed by a Cluster Rocket (see {@link RocketBehavior#burst}). Explodes on impact or when its fuse runs
 * out; the blast hurts entities but never breaks blocks.
 */
public class ClusterBombletEntity extends ThrowableItemProjectile {

    private int fuse = 30;

    public ClusterBombletEntity(EntityType<? extends ClusterBombletEntity> type, Level level) {
        super(type, level);
    }

    public ClusterBombletEntity(Level level, double x, double y, double z, int fuse) {
        super(Rockets.BOMBLET.get(), x, y, z, level);
        this.fuse = fuse;
    }

    @Override
    protected Item getDefaultItem() {
        return Rockets.CLUSTER_BOMBLET.get();
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide() && --fuse <= 0) {
            detonate();
        }
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (!level().isClientSide()) {
            detonate();
        }
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        // detonation happens in onHit
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        // detonation happens in onHit
    }

    private void detonate() {
        if (isRemoved()) {
            return;
        }
        level().explode(this, getX(), getY(), getZ(), 1.6f, Level.ExplosionInteraction.NONE);
        discard();
    }
}
