package com.more_recipes.even_more_recipes.tacz.specialammo;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.tacz.guns.GeneratedGuns;
import org.jetbrains.annotations.Nullable;
import com.tacz.guns.api.event.common.EntityHurtByGunEvent;
import com.tacz.guns.entity.EntityKineticBullet;
import com.more_recipes.even_more_recipes.court.CourtMagic;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.player.Player;
import com.more_recipes.even_more_recipes.tacz.gadgets.Gadgets;
import com.more_recipes.even_more_recipes.tacz.guns.GeneratedGunMods;
import com.tacz.guns.api.item.IGun;
import net.minecraft.world.item.ItemStack;

/** What a special round does to the mob it hits (numbers in tools/tables/special_ammo_table.py). */
public final class RoundEffects {

    public static void onHurt(EntityHurtByGunEvent.Pre event) {
        if (!event.getLogicalSide().isServer() || !(event.getBullet() instanceof EntityKineticBullet bullet))
            return;
        if (!(event.getHurtEntity() instanceof LivingEntity target))
            return;
        LivingEntity attacker = event.getAttacker();
        GeneratedRounds.Round round = SpecialAmmo.round(bullet.getAmmoId());
        if (round != null)
            apply(event, round, target, attacker);
        ResourceLocation gun = event.getGunId();
        GeneratedRounds.Round ownHit = gun.getNamespace().equals(CreateEvenMoreRecipes.MODID)
            ? GeneratedGuns.ON_HIT.get(gun.getPath()) : null;
        if (ownHit != null)
            apply(event, ownHit, target, attacker);
        if (attacker != null && heldGun(attacker.getMainHandItem(), gun)) {
            for (String attachment : Gadgets.attachments(attacker.getMainHandItem())) {
                GeneratedRounds.Round muzzle = GeneratedGunMods.ON_HIT.get(attachment);
                if (muzzle != null)
                    apply(event, muzzle, target, attacker);
            }
        }
    }

    /** What one round, or one hit of a gun with an effect of its own, does. */
    /** True while the shooter still holds the gun that fired the bullet. */
    private static boolean heldGun(ItemStack held, ResourceLocation gun) {
        IGun iGun = IGun.getIGunOrNull(held);
        return iGun != null && gun.equals(iGun.getGunId(held));
    }

    private static void apply(EntityHurtByGunEvent.Pre event, GeneratedRounds.Round round, LivingEntity target,
                              @Nullable LivingEntity attacker) {
        boolean soft = round.unarmored() > 0 && target.getArmorValue() < 5;
        event.setBaseAmount(event.getBaseAmount() * (soft ? round.unarmored() : round.damage()));
        Float bane = GeneratedRounds.BANE.get(round);
        if (bane != null && target.getType().is(CourtMagic.HEXBANE))
            event.setBaseAmount(event.getBaseAmount() * bane);
        for (GeneratedRounds.Effect effect : round.effects())
            BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.withDefaultNamespace(effect.id()))
                .ifPresent(holder -> target.addEffect(new MobEffectInstance(holder, effect.ticks(), effect.amplifier()), attacker));
        if (round.freeze() > 0) {
            target.clearFire();
            target.setTicksFrozen(Math.max(target.getTicksFrozen(), round.freeze()));
        }
        if (round.arcTargets() > 0)
            arc(round, target, attacker);
    }

    private static void arc(GeneratedRounds.Round round, LivingEntity from, @Nullable LivingEntity attacker) {
        if (!(from.level() instanceof ServerLevel level))
            return;
        DamageSource source = level.damageSources().indirectMagic(from, attacker);
        level.getEntitiesOfClass(LivingEntity.class, from.getBoundingBox().inflate(round.arcReach()),
                other -> other != from && other != attacker && other.isAlive() && !(other instanceof Player)
                    && (attacker == null || !other.isAlliedTo(attacker))
                    && !(other instanceof OwnableEntity pet && pet.getOwnerUUID() != null))
            .stream().limit(round.arcTargets()).forEach(other -> {
                other.hurt(source, round.arcDamage());
                level.sendParticles(ParticleTypes.ELECTRIC_SPARK, other.getX(), other.getY(0.5), other.getZ(), 12, 0.2, 0.4, 0.2, 0.1);
            });
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, from.getX(), from.getY(0.5), from.getZ(), 12, 0.2, 0.4, 0.2, 0.1);
    }

    private RoundEffects() {}
}
