package com.more_recipes.even_more_recipes.mobkit;

import com.more_recipes.even_more_recipes.compat.sable.SableCompat;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.entity.PartEntity;

/**
 * A table mob with a body of its own: walks (or flies over its target) like the walker, its model is boxes and its weak
 * points can be broken off. While a part holds, hits on the rest do only the "guarded" share.
 */
public class BodyEntity extends MobBases.Walkers {
    private static final EntityDataAccessor<Integer> BROKEN = SynchedEntityData.defineId(BodyEntity.class, EntityDataSerializers.INT);

    public final BodySpec body;
    private final BodyPart[] parts;
    private final float[] health;
    private boolean weakPoint;

    public BodyEntity(EntityType<? extends MobBases.Walkers> type, Level level) {
        super(type, level);
        body = GeneratedBodies.BODIES.get(MobKit.spec(type).id());
        parts = new BodyPart[body.parts().size()];
        health = new float[parts.length];
        for (int i = 0; i < parts.length; i++) {
            BodySpec.Part part = body.parts().get(i);
            parts[i] = new BodyPart(this, i, part.width(), part.height());
            health[i] = part.health();
        }
        if (parts.length > 0)
            setId(ENTITY_COUNTER.getAndAdd(parts.length + 1) + 1);
    }

    @Override
    public void setId(int id) {
        super.setId(id);
        if (parts != null)
            for (int i = 0; i < parts.length; i++)
                parts[i].setId(id + i + 1);
    }

    @Override
    public boolean isMultipartEntity() {
        return parts != null && parts.length > 0;
    }

    @Override
    public PartEntity<?>[] getParts() {
        return parts;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(BROKEN, 0);
    }

    public boolean intact(int part) {
        return (entityData.get(BROKEN) & 1 << part) == 0;
    }

    /** False once a part that stops this power is broken off. */
    public boolean armed(String power) {
        for (int i = 0; i < parts.length; i++)
            if (body.parts().get(i).stops().equals(power) && !intact(i))
                return false;
        return true;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (body.fly() > 0 && isAlive()) {
            setNoGravity(true);
            if (!level().isClientSide) {
                Vec3 want = Vec3.ZERO;
                if (getTarget() != null) {
                    Vec3 to = getTarget().position().add(0, body.fly(), 0).subtract(position());
                    want = to.lengthSqr() > 1 ? to.normalize().scale(getSpeed() > 0 ? getSpeed() : 0.15) : to.scale(0.1);
                }
                setDeltaMovement(want.add(0, Math.sin(tickCount * 0.1) * 0.01, 0));
            }
        }
        float yaw = yBodyRot * Mth.DEG_TO_RAD, scale = getScale();
        Vec3 left = new Vec3(Mth.cos(yaw), 0, Mth.sin(yaw)), ahead = new Vec3(-Mth.sin(yaw), 0, Mth.cos(yaw));
        for (BodyPart part : parts) {
            BodySpec.Part at = body.parts().get(part.index);
            Vec3 pos = position().add(left.scale(at.x() * scale)).add(ahead.scale(at.z() * scale))
                .add(0, at.y() * scale - part.getBbHeight() / 2, 0);
            part.xo = part.xOld = part.getX();
            part.yo = part.yOld = part.getY();
            part.zo = part.zOld = part.getZ();
            part.setPos(pos);
        }
    }

    @Override
    public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
        return body.fly() <= 0 && super.causeFallDamage(distance, multiplier, source);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean holds = entityData.get(BROKEN) != (1 << parts.length) - 1;
        if (!weakPoint && holds && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY))
            amount *= body.guarded();
        return super.hurt(source, amount);
    }

    boolean hurtPart(int part, DamageSource source, float amount) {
        if (!intact(part))
            return hurt(source, amount);
        weakPoint = true;
        boolean hurt = super.hurt(source, amount);
        weakPoint = false;
        if (!hurt || level().isClientSide)
            return hurt;
        playSound(SoundEvents.ANVIL_PLACE, 1.0F, 1.6F);
        health[part] -= amount;
        if (health[part] <= 0)
            breakOff(part);
        return true;
    }

    private void breakOff(int part) {
        entityData.set(BROKEN, entityData.get(BROKEN) | 1 << part);
        ServerLevel level = (ServerLevel) level();
        BodyPart lost = parts[part];
        BodySpec.Part spec = body.parts().get(part);
        level.sendParticles(ParticleTypes.EXPLOSION, lost.getX(), lost.getY() + 0.5, lost.getZ(), 8, 0.6, 0.6, 0.6, 0);
        playSound(SoundEvents.GENERIC_EXPLODE.value(), 3.0F, 0.7F);
        for (String item : spec.drops())
            level.addFreshEntity(new ItemEntity(level, lost.getX(), lost.getY() + 0.5, lost.getZ(),
                new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse(item)))));
        if (spec.say().isEmpty())
            return;
        Component line = Component.translatable(spec.say());
        for (ServerPlayer player : level.players())
            if (SableCompat.distanceSqr(level, player.position(), position()) < 48 * 48)
                player.displayClientMessage(line, true);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("broken", entityData.get(BROKEN));
        for (int i = 0; i < health.length; i++)
            tag.putFloat("part" + i, health[i]);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        entityData.set(BROKEN, tag.getInt("broken"));
        for (int i = 0; i < health.length; i++)
            if (tag.contains("part" + i))
                health[i] = tag.getFloat("part" + i);
    }
}
