package com.more_recipes.even_more_recipes.dread;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.acts.Act;
import com.more_recipes.even_more_recipes.compat.sable.SableCompat;
import com.more_recipes.even_more_recipes.mobkit.AttackSpec;
import com.more_recipes.even_more_recipes.mobkit.MobCombos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

/** What Dread mobs do while they live: the modifiers that act over time, and the champion's own attack. */
@EventBusSubscriber(modid = CreateEvenMoreRecipes.MODID)
public final class DreadFight {
    public static final String[] TYPES = {"reaver", "hexer", "gaoler"};
    static final String TYPE = "cemr_dread_type";
    private static final String SUMMONED = "cemr_dread_summoned";

    private static final List<AttackSpec> ATTACKS = List.of(
        new AttackSpec("cone", 5.0, 0, 2, 100, 0, 0, 24, 110, 5.0, 0, true, "minecraft:entity.ravager.attack",
            "minecraft:entity.player.attack.sweep", "minecraft:sweep_attack",
            List.of(Act.a("damage", 9, "magic"), Act.a("knock", "away", 1.2))),
        new AttackSpec("target", 3.0, 0, 2, 60, 0, 0, 30, 130, 20.0, 0, true, "minecraft:entity.evoker.prepare_attack",
            "minecraft:entity.evoker.cast_spell", "minecraft:witch",
            List.of(Act.a("damage", 5, "magic"), Act.a("effect", "minecraft:weakness", 6, 0),
                Act.a("effect", "minecraft:wither", 4, 0))),
        new AttackSpec("line", 10.0, 0, 2, 60, 0, 0, 24, 120, 10.0, 3, true, "minecraft:block.chain.place",
            "minecraft:block.chain.break", "minecraft:crit",
            List.of(Act.a("damage", 4, "magic"), Act.a("knock", "toward", 1.6), Act.a("effect", "minecraft:slowness", 4, 2))));

    private DreadFight() {
    }

    @SubscribeEvent
    public static void onTick(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof Mob mob) || !(mob.level() instanceof ServerLevel level) || !mob.isAlive())
            return;
        CompoundTag data = mob.getPersistentData();
        if (!data.contains(DreadMobs.MODS))
            return;
        int type = data.getInt(TYPE);
        if (type > 0)
            MobCombos.tick(level, mob, ATTACKS.get(type - 1));
        if (mob.tickCount % 20 != 0)
            return;
        int second = mob.tickCount / 20;
        LivingEntity target = mob.getTarget();
        if (DreadMobs.has(mob, DreadModifier.SUMMONER) && !data.getBoolean(SUMMONED)
            && mob.getHealth() < mob.getMaxHealth() / 2) {
            data.putBoolean(SUMMONED, true);
            for (int i = 0; i < 2; i++)
                EntityType.SILVERFISH.spawn(level, mob.blockPosition(), MobSpawnType.MOB_SUMMONED);
        }
        if (target == null)
            return;
        double d = SableCompat.distanceSqr(level, mob.position(), target.position());
        if (DreadMobs.has(mob, DreadModifier.BLINKING) && second % 6 == 0 && d > 9 && d < 256
            && mob.randomTeleport(target.getX() + mob.getRandom().nextInt(5) - 2, target.getY(),
                target.getZ() + mob.getRandom().nextInt(5) - 2, true))
            level.playSound(null, mob.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.HOSTILE, 1.0F, 1.2F);
        if (DreadMobs.has(mob, DreadModifier.CHAINING) && second % 5 == 0 && d > 16 && d < 144 && mob.hasLineOfSight(target)) {
            Vec3 pull = mob.position().subtract(target.position()).normalize().scale(1.1);
            target.push(pull.x, 0.3, pull.z);
            target.hurtMarked = true;
            for (int i = 1; i < 10; i++) {
                Vec3 at = mob.position().lerp(target.position(), i / 10.0).add(0, 1, 0);
                level.sendParticles(ParticleTypes.CRIT, at.x, at.y, at.z, 2, 0, 0, 0, 0);
            }
            level.playSound(null, mob.blockPosition(), SoundEvents.CHAIN_PLACE, SoundSource.HOSTILE, 1.5F, 0.6F);
        }
    }

    @SubscribeEvent
    public static void onDamage(LivingDamageEvent.Post event) {
        LivingEntity victim = event.getEntity();
        Entity attacker = event.getSource().getEntity();
        if (victim.level().isClientSide || !(attacker instanceof LivingEntity living) || living == victim)
            return;
        if (living instanceof Mob mob && DreadMobs.has(mob, DreadModifier.FROST)) {
            victim.setTicksFrozen(victim.getTicksRequiredToFreeze() + 80);
            victim.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1), mob);
        }
        if (DreadMobs.has(victim, DreadModifier.THORNED) && event.getSource().getDirectEntity() == living)
            living.hurt(victim.damageSources().thorns(victim), event.getNewDamage() * 0.3F);
    }

    /** The Pact of Wrath: Dread mobs hit its holder harder. */
    @SubscribeEvent
    public static void onIncoming(LivingIncomingDamageEvent event) {
        if (event.getEntity() instanceof Player player && event.getSource().getEntity() instanceof Mob mob
            && mob.getPersistentData().contains(DreadMobs.MODS) && DreadPacts.has(player, 1))
            event.setAmount(event.getAmount() * 1.4F);
    }
}
