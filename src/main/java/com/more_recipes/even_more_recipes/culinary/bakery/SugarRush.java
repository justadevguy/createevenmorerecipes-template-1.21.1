package com.more_recipes.even_more_recipes.culinary.bakery;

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

/**
 * Sugar Rush (Bakery chat 3): a short burst of speed, attack speed and mining speed after a dessert. Desserts are the items of the
 * tag {@code createevenmorerecipes:culinary_desserts} (cake slices, cookies, donuts, filled pastries, cupcakes); a bite of a placed
 * cake counts too. Level I only and it never stacks: eating again refreshes the {@value #DURATION} ticks, nothing more. It ends
 * with no crash. Event driven, no tick.
 */
@EventBusSubscriber(modid = CreateEvenMoreRecipes.MODID)
public final class SugarRush {

    public static final TagKey<Item> DESSERTS = TagKey.create(Registries.ITEM,
        ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "culinary_desserts"));
    /** 20 seconds. */
    public static final int DURATION = 400;

    private static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(Registries.MOB_EFFECT, CreateEvenMoreRecipes.MODID);
    public static final DeferredHolder<MobEffect, SugarRushEffect> SUGAR_RUSH = EFFECTS.register("sugar_rush", SugarRushEffect::new);

    private SugarRush() {}

    public static void register(IEventBus modEventBus) {
        EFFECTS.register(modEventBus);
    }

    /** Gives the effect when {@code eaten} is a dessert. */
    public static void onEaten(ServerPlayer player, ItemStack eaten) {
        if (eaten.is(DESSERTS))
            player.addEffect(new MobEffectInstance(SUGAR_RUSH, DURATION, 0, false, true, true));
    }

    @SubscribeEvent
    public static void onFinished(LivingEntityUseItemEvent.Finish event) {
        if (event.getEntity() instanceof ServerPlayer player)
            onEaten(player, event.getItem());
    }

    /** +20% walking speed (like Speed I), +10% attack speed (like Haste I) and +1 mining efficiency. */
    public static class SugarRushEffect extends MobEffect {
        public SugarRushEffect() {
            super(MobEffectCategory.BENEFICIAL, 0xF86AA8);
            ResourceLocation id = ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "effect.sugar_rush");
            addAttributeModifier(Attributes.MOVEMENT_SPEED, id, 0.2, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
            addAttributeModifier(Attributes.ATTACK_SPEED, id, 0.1, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
            addAttributeModifier(Attributes.MINING_EFFICIENCY, id, 1.0, AttributeModifier.Operation.ADD_VALUE);
        }
    }
}
