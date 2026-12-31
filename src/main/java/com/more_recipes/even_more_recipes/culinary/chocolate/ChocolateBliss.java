package com.more_recipes.even_more_recipes.culinary.chocolate;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** The chocolate effect: eating anything in {@code #createevenmorerecipes:culinary_chocolates} gives 30 seconds of +1 Luck and
 * +2 blocks of safe fall. It never stacks higher. */
@EventBusSubscriber(modid = CreateEvenMoreRecipes.MODID)
public final class ChocolateBliss {

    public static final TagKey<Item> CHOCOLATES = TagKey.create(Registries.ITEM,
        ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "culinary_chocolates"));
    /** 30 seconds. */
    public static final int DURATION = 600;

    private static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(Registries.MOB_EFFECT, CreateEvenMoreRecipes.MODID);
    public static final DeferredHolder<MobEffect, Effect> CHOCOLATE_BLISS = EFFECTS.register("chocolate_bliss", Effect::new);

    private ChocolateBliss() {}

    public static void register(IEventBus modEventBus) {
        EFFECTS.register(modEventBus);
    }

    public static void onEaten(ServerPlayer player, ItemStack eaten) {
        if (eaten.is(CHOCOLATES))
            player.addEffect(new MobEffectInstance(CHOCOLATE_BLISS, DURATION, 0, false, true, true));
    }

    @SubscribeEvent
    public static void onFinished(LivingEntityUseItemEvent.Finish event) {
        if (event.getEntity() instanceof ServerPlayer player)
            onEaten(player, event.getItem());
    }

    public static class Effect extends MobEffect {
        public Effect() {
            super(MobEffectCategory.BENEFICIAL, 0x7A4A2A);
            ResourceLocation id = ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "effect.chocolate_bliss");
            addAttributeModifier(Attributes.LUCK, id, 1.0, AttributeModifier.Operation.ADD_VALUE);
            addAttributeModifier(Attributes.SAFE_FALL_DISTANCE, id, 2.0, AttributeModifier.Operation.ADD_VALUE);
        }
    }
}
