package com.more_recipes.even_more_recipes.tacz.arsenal;

import java.util.List;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.phys.AABB;

/**
 * Fast-swinging tactical melee knife with tier-specific combat perks.
 */
public class CombatKnifeItem extends SwordItem {

    public enum KnifeKind {
        BRONZE_TRENCH(Tiers.IRON, 280, 4.5f, -1.8f, "bronze_trench_knife"),
        STEEL_COMBAT(Tiers.IRON, 520, 5.5f, -1.6f, "steel_combat_knife"),
        TOOL_STEEL_STILETTO(Tiers.DIAMOND, 760, 5.0f, -1.4f, "tool_steel_stiletto"),
        RED_ALLOY_SHOCK(Tiers.IRON, 480, 5.0f, -1.6f, "red_alloy_shock_knife"),
        BLAZESTEEL_THERMAL(Tiers.DIAMOND, 950, 6.5f, -1.5f, "blazesteel_thermal_blade"),
        TITANIUM_CARBIDE_KUKRI(Tiers.NETHERITE, 1600, 7.5f, -1.7f, "titanium_carbide_kukri");

        public final Tier tier;
        public final int durability;
        public final float attackDamage;
        public final float attackSpeed;
        public final String id;

        KnifeKind(Tier tier, int durability, float attackDamage, float attackSpeed, String id) {
            this.tier = tier;
            this.durability = durability;
            this.attackDamage = attackDamage;
            this.attackSpeed = attackSpeed;
            this.id = id;
        }
    }

    private final KnifeKind kind;

    public CombatKnifeItem(KnifeKind kind, Properties properties) {
        super(kind.tier, properties
            .durability(kind.durability)
            .attributes(SwordItem.createAttributes(kind.tier, kind.attackDamage, kind.attackSpeed)));
        this.kind = kind;
    }

    public KnifeKind getKind() {
        return kind;
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        boolean result = super.hurtEnemy(stack, target, attacker);
        if (attacker.level().isClientSide)
            return result;

        ServerLevel level = (ServerLevel) attacker.level();
        switch (kind) {
            case BRONZE_TRENCH -> {
                double dx = target.getX() - attacker.getX();
                double dz = target.getZ() - attacker.getZ();
                double len = Math.max(0.001, Math.hypot(dx, dz));
                target.push((dx / len) * 0.4, 0.12, (dz / len) * 0.4);
            }
            case STEEL_COMBAT -> {
                if (attacker instanceof Player player && player.getRandom().nextFloat() < 0.25f) {
                    target.hurt(level.damageSources().playerAttack(player), 2.0f);
                    level.sendParticles(ParticleTypes.CRIT, target.getX(), target.getY(0.6), target.getZ(), 6, 0.2, 0.2, 0.2, 0.1);
                }
            }
            case TOOL_STEEL_STILETTO -> {
                if (target.getArmorValue() > 0) {
                    target.hurt(level.damageSources().magic(), 3.0f);
                    level.sendParticles(ParticleTypes.ENCHANTED_HIT, target.getX(), target.getY(0.5), target.getZ(), 8, 0.2, 0.2, 0.2, 0.05);
                }
            }
            case RED_ALLOY_SHOCK -> {
                target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 50, 1));
                target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 50, 0));
                level.sendParticles(ParticleTypes.ELECTRIC_SPARK, target.getX(), target.getY(0.6), target.getZ(), 10, 0.25, 0.25, 0.25, 0.08);
                level.playSound(null, target.blockPosition(), SoundEvents.TRIDENT_HIT_GROUND, SoundSource.PLAYERS, 0.5f, 1.8f);
            }
            case BLAZESTEEL_THERMAL -> {
                if (target.isOnFire()) {
                    target.hurt(level.damageSources().onFire(), 2.5f);
                }
                target.igniteForSeconds(5);
                level.sendParticles(ParticleTypes.FLAME, target.getX(), target.getY(0.5), target.getZ(), 10, 0.25, 0.25, 0.25, 0.04);
            }
            case TITANIUM_CARBIDE_KUKRI -> {
                AABB area = target.getBoundingBox().inflate(1.6, 0.5, 1.6);
                List<LivingEntity> nearby = level.getEntitiesOfClass(LivingEntity.class, area,
                    e -> e != attacker && e != target && e.isAlive());
                for (LivingEntity extra : nearby) {
                    extra.hurt(level.damageSources().mobAttack(attacker), 4.0f);
                }
                if (!nearby.isEmpty()) {
                    level.sendParticles(ParticleTypes.SWEEP_ATTACK, target.getX(), target.getY(0.5), target.getZ(), 1, 0, 0, 0, 0);
                }
            }
        }
        return result;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        tooltip.add(Component.translatable("tooltip.createevenmorerecipes." + kind.id));
    }
}
