package com.more_recipes.even_more_recipes.traps;

import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;

import javax.annotation.Nullable;

import com.mojang.authlib.GameProfile;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;

/**
 * Handles trap damage, cooldowns, armor-piercing, ignition, and FakePlayer mob-farm XP/loot attribution.
 */
public final class TrapDamageHelper {

    private static final GameProfile TRAP_FAKE_PROFILE =
            new GameProfile(UUID.fromString("8a3b2c1d-4e5f-6789-abcd-ef0123456789"), "[CEMR_Trap]");

    private static final Map<Entity, Long> LAST_TRAP_HIT = new WeakHashMap<>();

    private TrapDamageHelper() {}

    public static boolean checkAndSetCooldown(Entity entity, long gameTime, int cooldownTicks) {
        Long last = LAST_TRAP_HIT.get(entity);
        if (last != null && gameTime - last < cooldownTicks) {
            return false;
        }
        LAST_TRAP_HIT.put(entity, gameTime);
        return true;
    }

    public static void dealTrapDamage(ServerLevel level, BlockPos pos, LivingEntity target, float amount,
                                      TrapTier tier, boolean executionerUpgrade) {
        DamageSource source;
        if (tier.isPlayerKillByDefault() || executionerUpgrade) {
            FakePlayer fake = FakePlayerFactory.get(level, TRAP_FAKE_PROFILE);
            source = level.damageSources().playerAttack(fake);
        } else if (tier.armorPiercing) {
            source = level.damageSources().indirectMagic(null, null);
        } else {
            source = level.damageSources().cactus();
        }

        target.hurt(source, amount);

        if (tier == TrapTier.CAST_IRON) {
            target.addEffect(new MobEffectInstance(MobEffects.WITHER, 60, 0));
        }
        if (tier.fireproof) {
            target.igniteForSeconds(4);
        }
        if (tier.isFreezing()) {
            target.setTicksFrozen(Math.max(target.getTicksFrozen(), target.getTicksRequiredToFreeze() + 100));
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 1));
        }
    }
}
