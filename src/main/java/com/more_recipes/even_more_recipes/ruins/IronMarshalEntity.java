package com.more_recipes.even_more_recipes.ruins;

import com.more_recipes.even_more_recipes.compat.sable.SableCompat;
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
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Vindicator;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

/** The champion: a big armoured vindicator with a boss bar, a ground slam and a rally at half health. */
public class IronMarshalEntity extends Vindicator implements RuinEnemy {
    private static final double SLAM_RANGE = 4.5;
    private static final int SLAM_COOLDOWN = 160;
    private static final float SLAM_DAMAGE = 7.0F;
    private final ServerBossEvent bar =
        new ServerBossEvent(getDisplayName(), BossEvent.BossBarColor.RED, BossEvent.BossBarOverlay.NOTCHED_10);
    private int slamCooldown = 80;
    private boolean rallied;

    public IronMarshalEntity(EntityType<? extends IronMarshalEntity> type, Level level) {
        super(type, level);
        xpReward = 60;
    }

    @Override
    protected void populateDefaultEquipmentSlots(RandomSource random, DifficultyInstance difficulty) {
        setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_AXE));
        setDropChance(EquipmentSlot.MAINHAND, 0.0F);
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        bar.setProgress(getHealth() / getMaxHealth());
        ServerLevel level = (ServerLevel) level();
        if (!rallied && getHealth() < getMaxHealth() / 2)
            rally(level);
        LivingEntity target = getTarget();
        if (slamCooldown > 0)
            slamCooldown--;
        else if (target != null && onGround() && SableCompat.distanceSqr(level, position(), target.position()) <= SLAM_RANGE * SLAM_RANGE)
            slam(level);
    }

    private void slam(ServerLevel level) {
        slamCooldown = SLAM_COOLDOWN;
        playSound(SoundEvents.MACE_SMASH_GROUND_HEAVY, 1.5F, 0.8F);
        level.sendParticles(ParticleTypes.EXPLOSION, getX(), getY() + 0.2, getZ(), 6, 2.0, 0.1, 2.0, 0);
        for (ServerPlayer player : level.players()) {
            if (player.isCreative() || player.isSpectator()
                || SableCompat.distanceSqr(level, position(), player.position()) > SLAM_RANGE * SLAM_RANGE)
                continue;
            if (player.hurt(damageSources().mobAttack(this), SLAM_DAMAGE)) {
                player.push(0, 0.7, 0);
                player.hurtMarked = true;
            }
        }
    }

    private void rally(ServerLevel level) {
        rallied = true;
        playSound(SoundEvents.RAID_HORN.value(), 4.0F, 1.0F);
        addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, MobEffectInstance.INFINITE_DURATION));
        for (Mob ally : level.getEntitiesOfClass(Mob.class, getBoundingBox().inflate(16), mob -> mob != this && mob instanceof Enemy)) {
            ally.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 400));
            ally.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 400));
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
    public void setCustomName(Component name) {
        super.setCustomName(name);
        bar.setName(getDisplayName());
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("rallied", rallied);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        rallied = tag.getBoolean("rallied");
        if (hasCustomName())
            bar.setName(getDisplayName());
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    @Override
    public boolean canJoinRaid() {
        return false;
    }
}
