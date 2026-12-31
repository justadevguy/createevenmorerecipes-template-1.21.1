package com.more_recipes.even_more_recipes.pyro;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * The Warmth effect of the open fires and the Hand Warmer. It melts the powder snow freeze at once ({@code ticksFrozen} stays 0) and
 * cancels freeze damage. {@link #isWarm} is the hook for cold systems (Deep Freeze) to read. Level I only; the sources refresh a few
 * seconds at a time, so it ends soon after you leave.
 */
@EventBusSubscriber(modid = CreateEvenMoreRecipes.MODID)
public final class Warmth {

    /** Ticks a source gives per refresh (5 s). */
    public static final int DURATION = 100;

    private static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(Registries.MOB_EFFECT, CreateEvenMoreRecipes.MODID);
    public static final DeferredHolder<MobEffect, WarmthEffect> WARMTH = EFFECTS.register("warmth", WarmthEffect::new);

    private Warmth() {}

    public static void register(IEventBus modEventBus) {
        EFFECTS.register(modEventBus);
    }

    public static boolean isWarm(LivingEntity entity) {
        return entity.hasEffect(WARMTH);
    }

    /** Gives (refreshes) the effect: invisible particles, icon shown. */
    public static void give(LivingEntity entity) {
        MobEffectInstance current = entity.getEffect(WARMTH);
        if (current == null || current.getDuration() < DURATION / 2)
            entity.addEffect(new MobEffectInstance(WARMTH, DURATION, 0, true, false, true));
    }

    @SubscribeEvent
    public static void onIncomingDamage(LivingIncomingDamageEvent event) {
        if (event.getSource().is(DamageTypes.FREEZE) && isWarm(event.getEntity()))
            event.setCanceled(true);
    }

    public static class WarmthEffect extends MobEffect {
        public WarmthEffect() {
            super(MobEffectCategory.BENEFICIAL, 0xE8803A);
        }

        @Override
        public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
            return duration % 10 == 0;
        }

        @Override
        public boolean applyEffectTick(LivingEntity entity, int amplifier) {
            if (entity.getTicksFrozen() > 0)
                entity.setTicksFrozen(0);
            return true;
        }
    }
}
