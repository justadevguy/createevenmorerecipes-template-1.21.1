package com.more_recipes.even_more_recipes.dread;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.LivingExperienceDropEvent;

@EventBusSubscriber(modid = CreateEvenMoreRecipes.MODID)
public final class DreadGauntletEvents {
    private DreadGauntletEvents() {
    }

    @SubscribeEvent
    public static void onDrops(LivingDropsEvent event) {
        if (event.getEntity().getPersistentData().getBoolean(DreadGauntletBlockEntity.NO_DROPS))
            event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onExperience(LivingExperienceDropEvent event) {
        if (event.getEntity().getPersistentData().getBoolean(DreadGauntletBlockEntity.NO_DROPS))
            event.setCanceled(true);
    }
}
