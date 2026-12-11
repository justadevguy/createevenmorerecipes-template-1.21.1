package com.more_recipes.even_more_recipes.compat.jei;

import com.more_recipes.even_more_recipes.homestead.herbalism.HomesteadHerbalism;
import com.more_recipes.even_more_recipes.homestead.kinetics.HomesteadKinetics;
import com.more_recipes.even_more_recipes.homestead.lighting.HomesteadLighting;
import com.more_recipes.even_more_recipes.homestead.mining.HomesteadMining;
import com.more_recipes.even_more_recipes.homestead.prospecting.HomesteadProspecting;
import com.more_recipes.even_more_recipes.homestead.storage.HomesteadStorage;
import com.more_recipes.even_more_recipes.homestead.surveyor.HomesteadSurveyor;
import com.more_recipes.even_more_recipes.homestead.traversal.HomesteadTraversal;

import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;

final class HomesteadInfo {

    private HomesteadInfo() {}

    static void register(IRecipeRegistration registration) {
        registration.addItemStackInfo(HomesteadKinetics.COUNTERWEIGHT_WINCH_ITEM.toStack(),
            Component.translatable("createevenmorerecipes.info.homestead.counterweight_winch"));
        registration.addItemStackInfo(HomesteadKinetics.UNDERSHOT_PADDLE_WHEEL_ITEM.toStack(),
            Component.translatable("createevenmorerecipes.info.homestead.undershot_paddle_wheel"));
        registration.addItemStackInfo(HomesteadKinetics.ROPE_DRIVE_PULLEY_ITEM.toStack(),
            Component.translatable("createevenmorerecipes.info.homestead.rope_drive_pulley"));
        registration.addItemStackInfo(HomesteadProspecting.PROSPECTING_PAN.toStack(),
            Component.translatable("createevenmorerecipes.info.homestead.prospecting_pan"));
        registration.addItemStackInfo(HomesteadProspecting.PROSPECTOR_PICK.toStack(),
            Component.translatable("createevenmorerecipes.info.homestead.prospector_pick"));
        registration.addItemStackInfo(HomesteadMining.HANDCAR.toStack(),
            Component.translatable("createevenmorerecipes.info.homestead.handcar"));
        registration.addItemStackInfo(HomesteadHerbalism.WHETSTONE_BENCH_ITEM.toStack(),
            Component.translatable("createevenmorerecipes.info.homestead.whetstone_bench"));
        registration.addItemStackInfo(HomesteadStorage.WOODEN_CASK_ITEM.toStack(),
            Component.translatable("createevenmorerecipes.info.homestead.wooden_cask"));
        registration.addItemStackInfo(HomesteadTraversal.ROPE_BRIDGE_ANCHOR_ITEM.toStack(),
            Component.translatable("createevenmorerecipes.info.homestead.rope_bridge"));
        registration.addItemStackInfo(HomesteadTraversal.ZIPLINE_PULLEY.toStack(),
            Component.translatable("createevenmorerecipes.info.homestead.zipline_pulley"));
        registration.addItemStackInfo(HomesteadTraversal.WHEELBARROW.toStack(),
            Component.translatable("createevenmorerecipes.info.homestead.wheelbarrow"));
        registration.addItemStackInfo(HomesteadLighting.FLARE_TUBE.toStack(),
            Component.translatable("createevenmorerecipes.info.homestead.flare_tube"));
        registration.addItemStackInfo(HomesteadSurveyor.SURVEYORS_TRANSIT.toStack(),
            Component.translatable("createevenmorerecipes.info.homestead.surveyors_transit"));
    }
}
