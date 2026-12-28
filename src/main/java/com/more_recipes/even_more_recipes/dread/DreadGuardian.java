package com.more_recipes.even_more_recipes.dread;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.AbstractSkeleton;
import net.minecraft.world.entity.monster.WitherSkeleton;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.event.EventHooks;

/**
 * The boss of the Dread Sanctum: a large wither skeleton with a boss bar. It slams everyone close to it every few seconds and calls a
 * wave of Dread skeletons at two thirds and one third of its health.
 */
public class DreadGuardian extends WitherSkeleton {

    private static final int SLAM_TICKS = 120;
    private static final double SLAM_RANGE = 6;
    private static final int WAVES = 2;
    private static final int WAVE_SIZE = 3;

    private final ServerBossEvent bar = new ServerBossEvent(Component.translatable("entity.createevenmorerecipes.dread_guardian"),
        BossEvent.BossBarColor.PURPLE, BossEvent.BossBarOverlay.NOTCHED_6);
    private int waves;
    private int slam = SLAM_TICKS;

    public DreadGuardian(EntityType<? extends DreadGuardian> type, Level level) {
        super(type, level);
        xpReward = 100;
        setPersistenceRequired();
    }

    public static AttributeSupplier.Builder attributes() {
        return AbstractSkeleton.createAttributes()
            .add(Attributes.MAX_HEALTH, 300)
            .add(Attributes.ATTACK_DAMAGE, 9)
            .add(Attributes.ARMOR, 10)
            .add(Attributes.KNOCKBACK_RESISTANCE, 0.8)
            .add(Attributes.FOLLOW_RANGE, 32)
            .add(Attributes.MOVEMENT_SPEED, 0.27)
            .add(Attributes.SCALE, 1.4);
    }

    @Override
    protected void populateDefaultEquipmentSlots(RandomSource random, DifficultyInstance difficulty) {
        setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.NETHERITE_AXE));
        setDropChance(EquipmentSlot.MAINHAND, 0);
    }

    @Override
    protected boolean shouldDespawnInPeaceful() {
        return false;
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        ServerLevel level = (ServerLevel) level();
        bar.setProgress(getHealth() / getMaxHealth());
        if (getTarget() == null)
            return;
        if (--slam <= 0) {
            slam = SLAM_TICKS;
            slam(level);
        }
        if (waves < WAVES && getHealth() <= getMaxHealth() * (WAVES - waves) / (WAVES + 1)) {
            waves++;
            summon(level);
        }
    }

    private void slam(ServerLevel level) {
        List<ServerPlayer> near = level.getEntitiesOfClass(ServerPlayer.class, getBoundingBox().inflate(SLAM_RANGE),
            player -> !player.isCreative() && !player.isSpectator());
        if (near.isEmpty())
            return;
        level.sendParticles(ParticleTypes.EXPLOSION, getX(), getY(), getZ(), 12, 2, 0.2, 2, 0);
        playSound(SoundEvents.WARDEN_SONIC_BOOM, 1.0F, 0.8F);
        for (ServerPlayer player : near) {
            player.hurt(damageSources().mobAttack(this), 6);
            player.addEffect(new MobEffectInstance(MobEffects.WITHER, 100));
            player.knockback(1.5, getX() - player.getX(), getZ() - player.getZ());
            player.hurtMarked = true;
        }
    }

    private void summon(ServerLevel level) {
        playSound(SoundEvents.EVOKER_PREPARE_SUMMON, 1.5F, 0.6F);
        DreadModifier[] modifiers = DreadModifier.values();
        for (int i = 0; i < WAVE_SIZE; i++) {
            Mob add = EntityType.SKELETON.create(level);
            if (add == null)
                return;
            double angle = i * Math.PI * 2 / WAVE_SIZE;
            add.moveTo(getX() + Math.cos(angle) * 2.5, getY(), getZ() + Math.sin(angle) * 2.5, getYRot(), 0);
            if (!level.noCollision(add))
                add.moveTo(getX(), getY(), getZ(), getYRot(), 0);
            EventHooks.finalizeMobSpawn(add, level, level.getCurrentDifficultyAt(add.blockPosition()), MobSpawnType.MOB_SUMMONED, null);
            DreadModifier modifier = modifiers[random.nextInt(modifiers.length)];
            DreadMobs.empower(add, modifier.bit(), false);
            add.setTarget(getTarget() instanceof LivingEntity target ? target : null);
            level.addFreshEntity(add);
        }
    }

    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        bar.addPlayer(player);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        bar.removePlayer(player);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("DreadWaves", waves);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        waves = tag.getInt("DreadWaves");
        if (hasCustomName())
            bar.setName(getDisplayName());
    }
}
