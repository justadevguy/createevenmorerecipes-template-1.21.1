package com.more_recipes.even_more_recipes.tacz.arsenal;

import java.util.List;

import com.more_recipes.even_more_recipes.tacz.arsenal.GrenadeItem.GrenadeKind;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Thrown grenade projectile with bounce/sticky physics and type-specific detonation.
 */
public class ThrownGrenadeEntity extends ThrowableItemProjectile {

    private static final EntityDataAccessor<Integer> KIND_ORDINAL =
        SynchedEntityData.defineId(ThrownGrenadeEntity.class, EntityDataSerializers.INT);

    private int fuse = 50;
    private boolean stuck;
    private int stuckEntityId = -1;

    public ThrownGrenadeEntity(EntityType<? extends ThrownGrenadeEntity> type, Level level) {
        super(type, level);
    }

    public ThrownGrenadeEntity(Level level, LivingEntity shooter, GrenadeKind kind) {
        super(TaczArsenal.THROWN_GRENADE.get(), shooter, level);
        this.entityData.set(KIND_ORDINAL, kind.ordinal());
        this.fuse = kind.defaultFuse;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(KIND_ORDINAL, 0);
    }

    public GrenadeKind getKind() {
        int ord = this.entityData.get(KIND_ORDINAL);
        GrenadeKind[] values = GrenadeKind.values();
        return ord >= 0 && ord < values.length ? values[ord] : GrenadeKind.FRAG;
    }

    @Override
    protected Item getDefaultItem() {
        // ThrowableItemProjectile.defineSynchedData asks for this inside Entity's constructor, before the synched data exists
        // (the kind is not known yet there); the thrower sets the real stack with setItem right after.
        if (this.entityData == null)
            return TaczArsenal.STEEL_FRAG_GRENADE.get();
        return TaczArsenal.grenadeItem(getKind());
    }

    @Override
    public void tick() {
        if (stuck && stuckEntityId >= 0) {
            Entity target = level().getEntity(stuckEntityId);
            if (target != null && target.isAlive()) {
                setPos(target.getX(), target.getY(0.6), target.getZ());
                setDeltaMovement(Vec3.ZERO);
            } else {
                stuck = false;
                stuckEntityId = -1;
                setNoGravity(false);
            }
        }
        super.tick();
        if (level().isClientSide) {
            level().addParticle(ParticleTypes.SMOKE, getX(), getY() + 0.15, getZ(), 0, 0.02, 0);
            if (getKind() == GrenadeKind.THERMITE || getKind() == GrenadeKind.MOLOTOV) {
                level().addParticle(ParticleTypes.FLAME, getX(), getY() + 0.15, getZ(), 0, 0.03, 0);
            }
            return;
        }
        if (--fuse <= 0) {
            detonate();
            discard();
        }
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        if (level().isClientSide)
            return;
        Entity hit = result.getEntity();
        GrenadeKind hitKind = getKind();
        hit.hurt(damageSources().thrown(this, getOwner()), hitKind == GrenadeKind.THROWING_KNIFE ? 7.0f : 1.0f);
        if (hitKind.impact()) {
            fuse = 1;
            return;
        }
        if (getKind().sticks()) {
            stuck = true;
            stuckEntityId = hit.getId();
            setNoGravity(true);
            setDeltaMovement(Vec3.ZERO);
            fuse = Math.min(fuse, 30);
            level().playSound(null, blockPosition(), SoundEvents.SLIME_SQUISH, SoundSource.PLAYERS, 0.8f, 1.1f);
        } else {
            setDeltaMovement(getDeltaMovement().scale(-0.35));
        }
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        if (level().isClientSide)
            return;
        if (getKind().impact()) {
            fuse = 1;
            return;
        }
        if (getKind().sticks()) {
            stuck = true;
            setNoGravity(true);
            setDeltaMovement(Vec3.ZERO);
            fuse = Math.min(fuse, 35);
            level().playSound(null, blockPosition(), SoundEvents.SLIME_SQUISH, SoundSource.PLAYERS, 0.8f, 1.0f);
            return;
        }
        Direction dir = result.getDirection();
        Vec3 motion = getDeltaMovement();
        Vec3 bounced = switch (dir.getAxis()) {
            case X -> new Vec3(-motion.x * 0.45, motion.y * 0.65, motion.z * 0.65);
            case Y -> new Vec3(motion.x * 0.65, -motion.y * 0.4, motion.z * 0.65);
            case Z -> new Vec3(motion.x * 0.65, motion.y * 0.65, -motion.z * 0.45);
        };
        setDeltaMovement(bounced);
        if (bounced.lengthSqr() < 0.008) {
            setDeltaMovement(Vec3.ZERO);
        } else {
            level().playSound(null, blockPosition(), SoundEvents.ANVIL_PLACE, SoundSource.PLAYERS, 0.25f, 1.7f);
        }
    }

    private void detonate() {
        if (!(level() instanceof ServerLevel server))
            return;
        GrenadeKind kind = getKind();
        Vec3 pos = position();
        switch (kind) {
            case FRAG -> {
                server.explode(this, pos.x, pos.y, pos.z, 3.0f, Level.ExplosionInteraction.NONE);
                AABB area = new AABB(pos, pos).inflate(5.5);
                for (LivingEntity e : server.getEntitiesOfClass(LivingEntity.class, area)) {
                    double dist = e.position().distanceTo(pos);
                    if (dist <= 5.5) {
                        float dmg = (float) (12.0 * (1.0 - dist / 6.5));
                        e.hurt(damageSources().explosion(this, getOwner()), dmg);
                    }
                }
                server.sendParticles(ParticleTypes.CRIT, pos.x, pos.y + 0.3, pos.z, 30, 1.2, 0.8, 1.2, 0.35);
            }
            case THERMITE -> {
                server.playSound(null, blockPosition(), SoundEvents.FIRECHARGE_USE, SoundSource.PLAYERS, 1.3f, 0.8f);
                AABB area = new AABB(pos, pos).inflate(5.0);
                for (LivingEntity e : server.getEntitiesOfClass(LivingEntity.class, area)) {
                    e.igniteForSeconds(8);
                    e.hurt(damageSources().onFire(), 10.0f);
                }
                BlockPos center = blockPosition();
                for (BlockPos p : BlockPos.betweenClosed(center.offset(-2, -1, -2), center.offset(2, 1, 2))) {
                    if (p.distSqr(center) <= 6 && server.isEmptyBlock(p) && BaseFireBlock.canBePlacedAt(server, p, Direction.UP)) {
                        server.setBlockAndUpdate(p, BaseFireBlock.getState(server, p));
                    }
                }
                server.sendParticles(ParticleTypes.FLAME, pos.x, pos.y + 0.3, pos.z, 55, 1.8, 0.8, 1.8, 0.08);
                server.sendParticles(ParticleTypes.LAVA, pos.x, pos.y + 0.3, pos.z, 18, 1.2, 0.5, 1.2, 0.05);
            }
            case FLASHBANG -> {
                server.playSound(null, blockPosition(), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS, 1.4f, 1.8f);
                AABB area = new AABB(pos, pos).inflate(7.0);
                for (LivingEntity e : server.getEntitiesOfClass(LivingEntity.class, area)) {
                    e.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 100, 0));
                    e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 2));
                    e.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 100, 1));
                }
                server.sendParticles(ParticleTypes.FLASH, pos.x, pos.y + 0.5, pos.z, 3, 0.2, 0.2, 0.2, 0);
                server.sendParticles(ParticleTypes.FIREWORK, pos.x, pos.y + 0.4, pos.z, 40, 1.5, 1.0, 1.5, 0.2);
            }
            case EMP -> {
                server.playSound(null, blockPosition(), SoundEvents.TRIDENT_THUNDER.value(), SoundSource.PLAYERS, 0.9f, 1.6f);
                AABB area = new AABB(pos, pos).inflate(6.0);
                for (LivingEntity e : server.getEntitiesOfClass(LivingEntity.class, area)) {
                    float dmg = (e instanceof IronGolem || e.getArmorValue() > 0) ? 14.0f : 7.5f;
                    e.hurt(damageSources().magic(), dmg);
                    e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 120, 3));
                    e.addEffect(new MobEffectInstance(MobEffects.GLOWING, 120, 0));
                }
                server.sendParticles(ParticleTypes.ELECTRIC_SPARK, pos.x, pos.y + 0.4, pos.z, 60, 2.0, 1.0, 2.0, 0.25);
            }
            case STICKY -> {
                server.explode(this, pos.x, pos.y, pos.z, 3.6f, Level.ExplosionInteraction.NONE);
                if (stuckEntityId >= 0 && server.getEntity(stuckEntityId) instanceof LivingEntity target) {
                    target.hurt(damageSources().explosion(this, getOwner()), 14.0f);
                }
            }
            case DEMOLITION -> {
                server.explode(this, pos.x, pos.y, pos.z, 4.8f, Level.ExplosionInteraction.TNT);
            }
            case TEAR_GAS -> {
                cloud(server, pos, 4.0f, 400, ParticleTypes.CAMPFIRE_COSY_SMOKE,
                    new MobEffectInstance(MobEffects.CONFUSION, 120, 0), new MobEffectInstance(MobEffects.BLINDNESS, 60, 0),
                    new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 1), new MobEffectInstance(MobEffects.POISON, 60, 0));
                server.playSound(null, blockPosition(), SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 1.2f, 0.6f);
            }
            case SMOKE -> {
                // A screen: whoever stands in it cannot be seen, and sees little themselves.
                cloud(server, pos, 5.0f, 600, ParticleTypes.CAMPFIRE_SIGNAL_SMOKE,
                    new MobEffectInstance(MobEffects.INVISIBILITY, 60, 0), new MobEffectInstance(MobEffects.DARKNESS, 40, 0));
                server.playSound(null, blockPosition(), SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 1.2f, 0.4f);
            }
            case NAPALM -> {
                server.playSound(null, blockPosition(), SoundEvents.FIRECHARGE_USE, SoundSource.PLAYERS, 1.4f, 0.6f);
                for (LivingEntity e : server.getEntitiesOfClass(LivingEntity.class, new AABB(pos, pos).inflate(4.5))) {
                    e.igniteForSeconds(14);
                    e.hurt(damageSources().onFire(), 6.0f);
                }
                BlockPos center = blockPosition();
                for (BlockPos p : BlockPos.betweenClosed(center.offset(-3, -1, -3), center.offset(3, 1, 3))) {
                    if (p.distSqr(center) <= 12 && server.isEmptyBlock(p) && BaseFireBlock.canBePlacedAt(server, p, Direction.UP)
                        && server.random.nextFloat() < 0.7f)
                        server.setBlockAndUpdate(p, BaseFireBlock.getState(server, p));
                }
                server.sendParticles(ParticleTypes.FLAME, pos.x, pos.y + 0.3, pos.z, 90, 2.4, 0.8, 2.4, 0.1);
                server.sendParticles(ParticleTypes.LARGE_SMOKE, pos.x, pos.y + 0.6, pos.z, 25, 1.8, 0.8, 1.8, 0.05);
            }
            case CLUSTER -> {
                // Six bomblets scatter and go off together: no block damage.
                for (int i = 0; i < 6; i++) {
                    double dx = (server.random.nextDouble() - 0.5) * 7, dz = (server.random.nextDouble() - 0.5) * 7;
                    Vec3 at = pos.add(dx, 0.2, dz);
                    server.explode(this, at.x, at.y, at.z, 1.6f, Level.ExplosionInteraction.NONE);
                    for (LivingEntity e : server.getEntitiesOfClass(LivingEntity.class, new AABB(at, at).inflate(2.5)))
                        e.hurt(damageSources().explosion(this, getOwner()), 5.0f);
                }
            }
            case SHAPED_CHARGE -> {
                // Armour-ignoring jet: it sticks, then the one it is on takes a huge hit.
                server.explode(this, pos.x, pos.y, pos.z, 1.2f, Level.ExplosionInteraction.NONE);
                LivingEntity victim = stuckEntityId >= 0 && server.getEntity(stuckEntityId) instanceof LivingEntity l ? l : null;
                if (victim == null) {
                    List<LivingEntity> near = server.getEntitiesOfClass(LivingEntity.class, new AABB(pos, pos).inflate(2.0));
                    if (!near.isEmpty())
                        victim = near.get(0);
                }
                if (victim != null)
                    victim.hurt(damageSources().magic(), 30.0f);
                server.sendParticles(ParticleTypes.EXPLOSION, pos.x, pos.y + 0.3, pos.z, 3, 0.2, 0.2, 0.2, 0);
            }
            case MOLOTOV -> {
                server.playSound(null, blockPosition(), SoundEvents.GLASS_BREAK, SoundSource.PLAYERS, 1.0f, 0.8f);
                for (LivingEntity e : server.getEntitiesOfClass(LivingEntity.class, new AABB(pos, pos).inflate(2.5))) {
                    e.igniteForSeconds(6);
                    e.hurt(damageSources().onFire(), 4.0f);
                }
                BlockPos center = blockPosition();
                for (BlockPos p : BlockPos.betweenClosed(center.offset(-2, -1, -2), center.offset(2, 1, 2))) {
                    if (p.distSqr(center) <= 6 && server.isEmptyBlock(p) && BaseFireBlock.canBePlacedAt(server, p, Direction.UP)
                        && server.random.nextFloat() < 0.7f)
                        server.setBlockAndUpdate(p, BaseFireBlock.getState(server, p));
                }
                server.sendParticles(ParticleTypes.FLAME, pos.x, pos.y + 0.3, pos.z, 50, 1.4, 0.6, 1.4, 0.08);
            }
            case PIPE_BOMB -> {
                server.explode(this, pos.x, pos.y, pos.z, 2.2f, Level.ExplosionInteraction.TNT);
                for (LivingEntity e : server.getEntitiesOfClass(LivingEntity.class, new AABB(pos, pos).inflate(4.0))) {
                    double dist = e.position().distanceTo(pos);
                    if (dist <= 4.0)
                        e.hurt(damageSources().explosion(this, getOwner()), (float) (8.0 * (1.0 - dist / 4.0)));
                }
                server.sendParticles(ParticleTypes.CRIT, pos.x, pos.y + 0.3, pos.z, 25, 1.0, 0.6, 1.0, 0.3);
            }
            case FROST -> {
                cloud(server, pos, 4.0f, 400, ParticleTypes.SNOWFLAKE,
                    new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 3), new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 100, 1));
                server.playSound(null, blockPosition(), SoundEvents.GLASS_BREAK, SoundSource.PLAYERS, 1.0f, 1.6f);
                for (LivingEntity e : server.getEntitiesOfClass(LivingEntity.class, new AABB(pos, pos).inflate(4.5))) {
                    e.clearFire();
                    e.setTicksFrozen(260);
                }
                server.sendParticles(ParticleTypes.SNOWFLAKE, pos.x, pos.y + 0.4, pos.z, 40, 1.5, 0.6, 1.5, 0.05);
            }
            case CRYO -> com.more_recipes.even_more_recipes.deepfreeze.FreezeBurst.blast(server, pos,
                com.more_recipes.even_more_recipes.deepfreeze.DeepFreeze.CRYO_GRENADE_RADIUS, 300, 160, 4.0f);
            case ACID -> {
                cloud(server, pos, 3.5f, 300, ParticleTypes.ITEM_SLIME,
                    new MobEffectInstance(MobEffects.POISON, 80, 1), new MobEffectInstance(MobEffects.WEAKNESS, 80, 0));
                server.playSound(null, blockPosition(), SoundEvents.GLASS_BREAK, SoundSource.PLAYERS, 1.0f, 0.5f);
                for (LivingEntity e : server.getEntitiesOfClass(LivingEntity.class, new AABB(pos, pos).inflate(3.5))) {
                    e.hurt(damageSources().magic(), 5.0f);
                    e.addEffect(new MobEffectInstance(MobEffects.WITHER, 60, 0));
                    if (e.getArmorValue() > 0)
                        e.hurt(damageSources().magic(), 3.0f);
                }
                server.sendParticles(ParticleTypes.ITEM_SLIME, pos.x, pos.y + 0.3, pos.z, 40, 1.3, 0.5, 1.3, 0.05);
            }
            case FLARE -> {
                cloud(server, pos, 9.0f, 900, ParticleTypes.FIREWORK, new MobEffectInstance(MobEffects.GLOWING, 120, 0));
                server.playSound(null, blockPosition(), SoundEvents.FIREWORK_ROCKET_LAUNCH, SoundSource.PLAYERS, 1.2f, 1.0f);
                for (LivingEntity e : server.getEntitiesOfClass(LivingEntity.class, new AABB(pos, pos).inflate(9.0)))
                    e.addEffect(new MobEffectInstance(MobEffects.GLOWING, 600, 0));
                server.sendParticles(ParticleTypes.FIREWORK, pos.x, pos.y + 0.5, pos.z, 40, 0.6, 0.8, 0.6, 0.15);
            }
            case THROWING_KNIFE -> {
                server.sendParticles(ParticleTypes.CRIT, pos.x, pos.y + 0.1, pos.z, 8, 0.2, 0.2, 0.2, 0.15);
            }
            case CALTROPS -> {
                cloud(server, pos, 3.0f, 1200, ParticleTypes.CRIT,
                    new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 1), new MobEffectInstance(MobEffects.WEAKNESS, 40, 0));
                server.playSound(null, blockPosition(), SoundEvents.CHAIN_PLACE, SoundSource.PLAYERS, 1.0f, 1.2f);
            }
            case CONCUSSION -> {
                server.playSound(null, blockPosition(), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS, 1.6f, 0.7f);
                for (LivingEntity e : server.getEntitiesOfClass(LivingEntity.class, new AABB(pos, pos).inflate(6.0))) {
                    Vec3 away = e.position().subtract(pos);
                    double len = Math.max(0.5, away.length());
                    double force = 1.6 * (1.0 - Math.min(1.0, len / 7.0));
                    e.push(away.x / len * force, 0.45 * force, away.z / len * force);
                    e.hurtMarked = true;
                    e.hurt(damageSources().explosion(this, getOwner()), 4.0f);
                    e.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 100, 0));
                    e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 2));
                }
                server.sendParticles(ParticleTypes.EXPLOSION_EMITTER, pos.x, pos.y + 0.3, pos.z, 1, 0, 0, 0, 0);
            }
        }
    }

    /** A lingering cloud (vanilla area effect cloud): {@code radius} blocks, {@code ticks} long, shrinking as it ends. */
    private void cloud(ServerLevel server, Vec3 pos, float radius, int ticks,
                       net.minecraft.core.particles.ParticleOptions particle, MobEffectInstance... effects) {
        net.minecraft.world.entity.AreaEffectCloud cloud = new net.minecraft.world.entity.AreaEffectCloud(server, pos.x, pos.y, pos.z);
        if (getOwner() instanceof LivingEntity owner)
            cloud.setOwner(owner);
        cloud.setRadius(radius);
        cloud.setDuration(ticks);
        cloud.setRadiusPerTick(-radius / ticks);
        cloud.setWaitTime(5);
        cloud.setParticle(particle);
        for (MobEffectInstance effect : effects)
            cloud.addEffect(effect);
        server.addFreshEntity(cloud);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("GrenadeKind", getKind().ordinal());
        tag.putInt("Fuse", fuse);
        tag.putBoolean("Stuck", stuck);
        tag.putInt("StuckEntity", stuckEntityId);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.entityData.set(KIND_ORDINAL, tag.getInt("GrenadeKind"));
        this.fuse = tag.getInt("Fuse");
        this.stuck = tag.getBoolean("Stuck");
        this.stuckEntityId = tag.getInt("StuckEntity");
    }
}
