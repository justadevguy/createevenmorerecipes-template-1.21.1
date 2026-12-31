package com.more_recipes.even_more_recipes.gear;

import java.util.HashSet;
import java.util.Set;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

/** A thrown {@link GearItem}: where it lands, the item's actions hit everything near. */
public class ThrownGear extends ThrowableItemProjectile {

    public ThrownGear(EntityType<? extends ThrownGear> type, Level level) {
        super(type, level);
    }

    public ThrownGear(Level level, LivingEntity owner) {
        super(GearKit.THROWN.get(), owner, level);
    }

    @Override
    protected Item getDefaultItem() {
        return Items.SNOWBALL;
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (!(level() instanceof ServerLevel server))
            return;
        if (getItem().getItem() instanceof GearItem gear) {
            double radius = gear.spec().range;
            BlockPos centre = result instanceof BlockHitResult hit ? hit.getBlockPos().relative(hit.getDirection()) : blockPosition();
            Set<BlockPos> cells = new HashSet<>();
            GearItem.around(cells, centre, Math.min(Mth.floor(radius), 4));
            gear.apply(server, getOwner() instanceof LivingEntity owner ? owner : null, position(),
                new AABB(position(), position()).inflate(radius), cells);
        }
        server.sendParticles(ParticleTypes.POOF, getX(), getY(), getZ(), 16, 0.5, 0.5, 0.5, 0.05);
        server.playSound(null, blockPosition(), SoundEvents.SPLASH_POTION_BREAK, SoundSource.PLAYERS, 0.8f, 0.8f);
        discard();
    }
}
