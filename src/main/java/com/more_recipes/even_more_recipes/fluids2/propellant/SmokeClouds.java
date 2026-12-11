package com.more_recipes.even_more_recipes.fluids2.propellant;

import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;

/**
 * Smoke Canister clouds are {@link AreaEffectCloud}s tagged {@value #TAG}: a mob cannot pick a target that stands in
 * one ("mobs lose sight"). Runs only when a mob is about to change its target.
 */
public final class SmokeClouds {

    public static final String TAG = "createevenmorerecipes_smoke";

    private SmokeClouds() {}

    public static void init() {
        NeoForge.EVENT_BUS.addListener(SmokeClouds::onTarget);
    }

    private static void onTarget(LivingChangeTargetEvent event) {
        LivingEntity target = event.getNewAboutToBeSetTarget();
        if (target == null || target.level().isClientSide)
            return;
        for (AreaEffectCloud cloud : target.level().getEntitiesOfClass(AreaEffectCloud.class, target.getBoundingBox(),
            c -> c.getTags().contains(TAG))) {
            event.setCanceled(true);
            return;
        }
    }
}
