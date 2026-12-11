package com.more_recipes.even_more_recipes.tacz.frontline;

import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.phys.AABB;

/** TaCZ Frontline's eight melee weapons. Each has a perk on hit ({@code guide/systems/tacz.md}). */
public class FrontlineMeleeItem extends SwordItem {

    public enum Kind {
        BRONZE_GLADIUS("bronze_gladius", Tiers.IRON, 520, 6.0f, -2.0f, 0.0, false),
        BRASS_KNUCKLES("brass_knuckles", Tiers.IRON, 300, 3.5f, -0.8f, 0.0, false),
        WROUGHT_IRON_TOMAHAWK("wrought_iron_tomahawk", Tiers.IRON, 450, 5.5f, -2.2f, 0.0, false),
        CAST_IRON_SLEDGE("cast_iron_sledge", Tiers.IRON, 1000, 10.0f, -3.2f, 0.0, false),
        TOOL_STEEL_HALBERD("tool_steel_halberd", Tiers.DIAMOND, 1300, 8.0f, -2.8f, 1.0, false),
        RED_ALLOY_SHOCK_BATON("red_alloy_shock_baton", Tiers.IRON, 700, 4.5f, -1.6f, 0.0, false),
        BLAZESTEEL_THERMAL_LANCE("blazesteel_thermal_lance", Tiers.DIAMOND, 1500, 7.5f, -2.6f, 1.0, true),
        TITANIUM_RAPIER("titanium_rapier", Tiers.NETHERITE, 2000, 6.5f, -1.0f, 0.0, true);

        public final String id;
        public final Tier tier;
        public final int durability;
        public final float damage;
        public final float speed;
        /** Extra reach in blocks. */
        public final double reach;
        public final boolean fireResistant;

        Kind(String id, Tier tier, int durability, float damage, float speed, double reach, boolean fireResistant) {
            this.id = id;
            this.tier = tier;
            this.durability = durability;
            this.damage = damage;
            this.speed = speed;
            this.reach = reach;
            this.fireResistant = fireResistant;
        }
    }

    private final Kind kind;

    public FrontlineMeleeItem(Kind kind, Properties properties) {
        super(kind.tier, (kind.fireResistant ? properties.fireResistant() : properties)
            .durability(kind.durability).attributes(attributes(kind)));
        this.kind = kind;
    }

    private static ItemAttributeModifiers attributes(Kind kind) {
        ItemAttributeModifiers.Builder builder = ItemAttributeModifiers.builder()
            .add(Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_ATTACK_DAMAGE_ID, kind.damage, AttributeModifier.Operation.ADD_VALUE),
                EquipmentSlotGroup.MAINHAND)
            .add(Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_ID, kind.speed, AttributeModifier.Operation.ADD_VALUE),
                EquipmentSlotGroup.MAINHAND);
        if (kind.reach > 0)
            builder.add(Attributes.ENTITY_INTERACTION_RANGE, new AttributeModifier(
                ResourceLocation.fromNamespaceAndPath("createevenmorerecipes", "frontline_reach_" + kind.id), kind.reach,
                AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND);
        return builder.build();
    }

    public Kind getKind() {
        return kind;
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        boolean result = super.hurtEnemy(stack, target, attacker);
        if (!(attacker.level() instanceof ServerLevel level))
            return result;
        switch (kind) {
            case BRONZE_GLADIUS -> {
                // Finds the gaps: an unarmoured target takes extra.
                if (target.getArmorValue() == 0)
                    target.hurt(level.damageSources().magic(), 3.0f);
            }
            case BRASS_KNUCKLES -> {
                target.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 60, 0));
                knock(target, attacker, 0.3);
            }
            case WROUGHT_IRON_TOMAHAWK -> {
                // Bleed.
                target.addEffect(new MobEffectInstance(MobEffects.POISON, 60, 0));
                level.sendParticles(ParticleTypes.DAMAGE_INDICATOR, target.getX(), target.getY(0.6), target.getZ(), 4, 0.2, 0.2, 0.2, 0.05);
            }
            case CAST_IRON_SLEDGE -> {
                target.push(0, 0.5, 0);
                target.hurtMarked = true;
                target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 2));
                for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(target.blockPosition()).inflate(2.5))) {
                    if (e == target || e == attacker || e.distanceTo(target) > 2.5f)
                        continue;
                    e.hurt(level.damageSources().mobAttack(attacker), 4.0f);
                    knock(e, target, 0.5);
                }
                level.sendParticles(ParticleTypes.EXPLOSION, target.getX(), target.getY(0.1), target.getZ(), 1, 0, 0, 0, 0);
                level.playSound(null, target.blockPosition(), SoundEvents.ANVIL_LAND, SoundSource.PLAYERS, 0.6f, 0.8f);
            }
            case TOOL_STEEL_HALBERD -> {
                for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(target.blockPosition()).inflate(1.4))) {
                    if (e == target || e == attacker || e.distanceTo(target) > 1.4f)
                        continue;
                    e.hurt(level.damageSources().mobAttack(attacker), 4.0f);
                }
                level.sendParticles(ParticleTypes.SWEEP_ATTACK, target.getX(), target.getY(0.5), target.getZ(), 1, 0, 0, 0, 0);
            }
            case RED_ALLOY_SHOCK_BATON -> {
                target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 3));
                target.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 40, 1));
                level.sendParticles(ParticleTypes.ELECTRIC_SPARK, target.getX(), target.getY(0.6), target.getZ(), 12, 0.25, 0.25, 0.25, 0.08);
                level.playSound(null, target.blockPosition(), SoundEvents.TRIDENT_HIT_GROUND, SoundSource.PLAYERS, 0.5f, 1.8f);
            }
            case BLAZESTEEL_THERMAL_LANCE -> {
                target.igniteForSeconds(6);
                for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(target.blockPosition()).inflate(2.0))) {
                    if (e != target && e != attacker && e.distanceTo(target) <= 2.0f)
                        e.igniteForSeconds(4);
                }
                level.sendParticles(ParticleTypes.FLAME, target.getX(), target.getY(0.5), target.getZ(), 12, 0.3, 0.3, 0.3, 0.05);
            }
            case TITANIUM_RAPIER -> {
                // Riposte: strikes harder right after the wielder was hit.
                if (attacker.hurtTime > 0)
                    target.hurt(level.damageSources().magic(), 5.0f);
                if (attacker instanceof Player player && player.getRandom().nextFloat() < 0.25f)
                    target.hurt(level.damageSources().playerAttack(player), 3.0f);
                level.sendParticles(ParticleTypes.ENCHANTED_HIT, target.getX(), target.getY(0.5), target.getZ(), 8, 0.25, 0.25, 0.25, 0.08);
            }
        }
        return result;
    }

    private static void knock(LivingEntity target, LivingEntity from, double strength) {
        double dx = target.getX() - from.getX(), dz = target.getZ() - from.getZ();
        double len = Math.max(0.001, Math.hypot(dx, dz));
        target.push(dx / len * strength, 0.1, dz / len * strength);
        target.hurtMarked = true;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        tooltip.add(Component.translatable("tooltip.createevenmorerecipes." + kind.id).withStyle(ChatFormatting.GRAY));
    }
}
