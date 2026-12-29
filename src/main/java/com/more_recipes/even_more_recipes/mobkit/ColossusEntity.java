package com.more_recipes.even_more_recipes.mobkit;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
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
 * The Colossus: a walker with three weak points (left gun, right gun, reactor on its back). While any holds, its armoured body
 * takes only a third of the damage; a weak point that breaks off takes its attack with it.
 */
public class ColossusEntity extends MobBases.Walkers {
    public static final int LEFT = 0, RIGHT = 1, CORE = 2;
    private static final float PART_HEALTH = 70, ARMOURED = 0.3F;
    private static final String[] NAMES = { "left_gun", "right_gun", "reactor" };
    /** Blocks to the left, up and forward of the feet. */
    private static final double[][] AT = { { 1.9, 4.2, 0 }, { -1.9, 4.2, 0 }, { 0, 2.8, -1.7 } };
    private static final EntityDataAccessor<Byte> BROKEN = SynchedEntityData.defineId(ColossusEntity.class, EntityDataSerializers.BYTE);

    private final ColossusPart[] parts = { new ColossusPart(this, LEFT, 1.3F, 1.4F), new ColossusPart(this, RIGHT, 1.3F, 1.4F),
        new ColossusPart(this, CORE, 1.2F, 1.4F) };
    private final float[] partHealth = { PART_HEALTH, PART_HEALTH, PART_HEALTH };
    private boolean weakPoint;

    public ColossusEntity(EntityType<? extends MobBases.Walkers> type, Level level) {
        super(type, level);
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
        return true;
    }

    @Override
    public PartEntity<?>[] getParts() {
        return parts;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(BROKEN, (byte) 0);
    }

    public boolean intact(int part) {
        return (entityData.get(BROKEN) & 1 << part) == 0;
    }

    /** Whether a power still works: a broken gun or reactor no longer fires. */
    public boolean armed(String power) {
        return switch (power) {
            case "mortar" -> intact(LEFT);
            case "beam" -> intact(RIGHT);
            case "summon" -> intact(CORE);
            default -> true;
        };
    }

    @Override
    public void aiStep() {
        super.aiStep();
        float yaw = yBodyRot * Mth.DEG_TO_RAD;
        Vec3 left = new Vec3(Mth.cos(yaw), 0, Mth.sin(yaw)), ahead = new Vec3(-Mth.sin(yaw), 0, Mth.cos(yaw));
        for (ColossusPart part : parts) {
            double[] at = AT[part.index];
            Vec3 pos = position().add(left.scale(at[0])).add(ahead.scale(at[2])).add(0, at[1] - part.getBbHeight() / 2, 0);
            part.xo = part.xOld = part.getX();
            part.yo = part.yOld = part.getY();
            part.zo = part.zOld = part.getZ();
            part.setPos(pos);
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (!weakPoint && entityData.get(BROKEN) != 7 && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY))
            amount *= ARMOURED;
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
        partHealth[part] -= amount;
        if (partHealth[part] <= 0)
            breakOff(part);
        return true;
    }

    private void breakOff(int part) {
        entityData.set(BROKEN, (byte) (entityData.get(BROKEN) | 1 << part));
        ServerLevel level = (ServerLevel) level();
        ColossusPart lost = parts[part];
        level.sendParticles(ParticleTypes.EXPLOSION, lost.getX(), lost.getY() + 0.7, lost.getZ(), 8, 0.6, 0.6, 0.6, 0);
        playSound(SoundEvents.GENERIC_EXPLODE.value(), 3.0F, 0.7F);
        for (String item : new String[] { "salvaged_gearbox", part == CORE ? "salvaged_optic" : "salvaged_gun_tube" })
            level.addFreshEntity(new ItemEntity(level, lost.getX(), lost.getY() + 0.5, lost.getZ(), new ItemStack(
                BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, item)))));
        Component line = Component.translatable("createevenmorerecipes.colossus." + NAMES[part]);
        for (ServerPlayer player : level.players())
            if (SableCompat.distanceSqr(level, player.position(), position()) < 48 * 48)
                player.displayClientMessage(line, true);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putByte("broken", entityData.get(BROKEN));
        for (int i = 0; i < partHealth.length; i++)
            tag.putFloat("part" + i, partHealth[i]);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        entityData.set(BROKEN, tag.getByte("broken"));
        for (int i = 0; i < partHealth.length; i++)
            if (tag.contains("part" + i))
                partHealth[i] = tag.getFloat("part" + i);
    }
}
