package com.more_recipes.even_more_recipes.culinary.frozen;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** The frozen treat effect: eating anything in {@code #createevenmorerecipes:culinary_frozen_treats} gives 30 seconds in which
 * fire on you goes out within half a second (lava still hurts while you stand in it). It never stacks higher. */
@EventBusSubscriber(modid = CreateEvenMoreRecipes.MODID)
public final class Refreshed {

    public static final TagKey<Item> TREATS = TagKey.create(Registries.ITEM,
        ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "culinary_frozen_treats"));
    /** 30 seconds. */
    public static final int DURATION = 600;

    private static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(Registries.MOB_EFFECT, CreateEvenMoreRecipes.MODID);
    public static final DeferredHolder<MobEffect, Effect> REFRESHED = EFFECTS.register("refreshed", Effect::new);

    private Refreshed() {}

    public static void register(IEventBus modEventBus) {
        EFFECTS.register(modEventBus);
    }

    @SubscribeEvent
    public static void onFinished(LivingEntityUseItemEvent.Finish event) {
        if (event.getEntity() instanceof ServerPlayer player && event.getItem().is(TREATS)) {
            player.clearFire();
            player.addEffect(new MobEffectInstance(REFRESHED, DURATION, 0, false, true, true));
        }
    }

    public static class Effect extends MobEffect {
        public Effect() {
            super(MobEffectCategory.BENEFICIAL, 0xA8E4F0);
        }

        @Override
        public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
            return duration % 10 == 0;
        }

        @Override
        public boolean applyEffectTick(LivingEntity entity, int amplifier) {
            if (entity.isOnFire())
                entity.clearFire();
            return true;
        }
    }
}
