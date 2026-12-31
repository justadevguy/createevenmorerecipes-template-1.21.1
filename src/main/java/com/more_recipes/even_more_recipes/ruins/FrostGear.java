package com.more_recipes.even_more_recipes.ruins;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.minecraft.resources.ResourceLocation;

/** Gear and food of the Frozen Vaults: what grips ice (cleats, Rimeweave boots) and foods that keep the frost off. */
@EventBusSubscriber(modid = CreateEvenMoreRecipes.MODID)
public final class FrostGear {

    private static final TagKey<Item> GRIPS_ICE = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "grips_ice"));
    private static final TagKey<Item> WARMING = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "warming_foods"));
    private static final String WARM_UNTIL = "createevenmorerecipes:warm_until";
    private static final int WARM_TICKS = 600;
    /** A block's slipperiness is 0.6; ice is 0.98, blue ice 0.989. */
    private static final float SURE_FOOTED = 0.6f;

    private FrostGear() {}

    /** The friction a living entity feels underfoot: ice is as sure as stone to one wearing spikes. */
    public static float grip(LivingEntity entity, float friction) {
        return friction > SURE_FOOTED && entity.getItemBySlot(EquipmentSlot.FEET).is(GRIPS_ICE) ? SURE_FOOTED : friction;
    }

    @SubscribeEvent
    public static void onEaten(LivingEntityUseItemEvent.Finish event) {
        LivingEntity eater = event.getEntity();
        if (eater.level().isClientSide || !event.getItem().is(WARMING))
            return;
        eater.setTicksFrozen(0);
        eater.getPersistentData().putLong(WARM_UNTIL, eater.level().getGameTime() + WARM_TICKS);
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (!player.level().isClientSide && player.getTicksFrozen() > 0
            && player.getPersistentData().getLong(WARM_UNTIL) > player.level().getGameTime())
            player.setTicksFrozen(0);
    }
}
