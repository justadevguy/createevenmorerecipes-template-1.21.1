package com.more_recipes.even_more_recipes.tacz.armory;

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

/** The Armory's five blades and bludgeons. Each has a perk on hit ({@code guide/systems/tacz.md}). */
public class ArmoryMeleeItem extends SwordItem {

    public enum Kind {
        MACHETE("folded_steel_machete", Tiers.IRON, 640, 6.0f, -2.0f, 0),
        KATANA("damascus_katana", Tiers.DIAMOND, 1100, 6.5f, -1.2f, 0),
        WAR_HAMMER("forge_war_hammer", Tiers.DIAMOND, 1300, 11.0f, -3.1f, 0),
        CHAIN_WHIP("chain_whip", Tiers.IRON, 780, 5.0f, -2.4f, 2),
        CARBIDE_SABER("masterwork_carbide_saber", Tiers.NETHERITE, 2400, 8.5f, -1.6f, 0);

        public final String id;
        public final Tier tier;
        public final int durability;
        public final float damage;
        public final float speed;
        /** Extra reach in blocks. */
        public final int reach;

        Kind(String id, Tier tier, int durability, float damage, float speed, int reach) {
            this.id = id;
            this.tier = tier;
            this.durability = durability;
            this.damage = damage;
            this.speed = speed;
            this.reach = reach;
        }
    }

    private final Kind kind;

    public ArmoryMeleeItem(Kind kind, Properties properties) {
        super(kind.tier, properties.durability(kind.durability).attributes(attributes(kind)));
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
                ResourceLocation.fromNamespaceAndPath("createevenmorerecipes", "armory_reach_" + kind.id), kind.reach,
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
            case MACHETE -> {
                // Bleeds: a short Wither.
                target.addEffect(new MobEffectInstance(MobEffects.WITHER, 80, 0));
                level.sendParticles(ParticleTypes.DAMAGE_INDICATOR, target.getX(), target.getY(0.6), target.getZ(), 4, 0.2, 0.2, 0.2, 0.05);
            }
            case KATANA -> {
                // The opening cut: a target at full health takes a clean extra slice.
                if (target.getHealth() >= target.getMaxHealth() - 0.1f) {
                    target.hurt(level.damageSources().magic(), 5.0f);
                    level.sendParticles(ParticleTypes.SWEEP_ATTACK, target.getX(), target.getY(0.5), target.getZ(), 1, 0, 0, 0, 0);
                    level.playSound(null, target.blockPosition(), SoundEvents.PLAYER_ATTACK_CRIT, SoundSource.PLAYERS, 0.8f, 1.4f);
                }
            }
            case WAR_HAMMER -> {
                // Staggers: knockback, heavy slow, and armour takes the weight.
                double dx = target.getX() - attacker.getX(), dz = target.getZ() - attacker.getZ();
                double len = Math.max(0.001, Math.hypot(dx, dz));
                target.push(dx / len * 0.9, 0.3, dz / len * 0.9);
                target.hurtMarked = true;
                target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 3));
                target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60, 0));
                if (target.getArmorValue() > 0)
                    target.hurt(level.damageSources().magic(), 3.0f);
            }
            case CHAIN_WHIP -> {
                // Lashes the target in: pulled to the wielder's feet and briefly tangled.
                double dx = attacker.getX() - target.getX(), dz = attacker.getZ() - target.getZ();
                double len = Math.max(1.0, Math.hypot(dx, dz));
                target.push(dx / len * 0.7, 0.1, dz / len * 0.7);
                target.hurtMarked = true;
                target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 1));
            }
            case CARBIDE_SABER -> {
                // A carbide edge: cuts through armour and sets the wound alight.
                if (target.getArmorValue() > 0)
                    target.hurt(level.damageSources().magic(), 4.0f);
                if (attacker instanceof Player player && player.getRandom().nextFloat() < 0.2f)
                    target.hurt(level.damageSources().playerAttack(player), 3.0f);
                target.igniteForSeconds(3);
                level.sendParticles(ParticleTypes.ENCHANTED_HIT, target.getX(), target.getY(0.5), target.getZ(), 10, 0.25, 0.25, 0.25, 0.08);
            }
        }
        return result;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        tooltip.add(Component.translatable("tooltip.createevenmorerecipes." + kind.id).withStyle(ChatFormatting.GRAY));
    }
}
