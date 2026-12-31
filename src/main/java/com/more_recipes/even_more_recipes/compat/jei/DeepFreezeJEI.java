package com.more_recipes.even_more_recipes.compat.jei;

import com.more_recipes.even_more_recipes.deepfreeze.DeepFreezeDecor;
import net.minecraft.network.chat.Component;

import com.more_recipes.even_more_recipes.deepfreeze.DeepFreeze;

import mezz.jei.api.registration.IRecipeRegistration;

/** JEI info pages of Deep Freeze (text from {@code tools/deepfreeze/gen_deepfreeze.py}, numbers copied from its recipes). */
final class DeepFreezeJEI {

    static void registerRecipes(IRecipeRegistration registration) {
        registration.addItemStackInfo(DeepFreeze.CHILLED_MECHANISM.toStack(), Component.translatable("createevenmorerecipes.info.deepfreeze.chilled_mechanism"));
        registration.addItemStackInfo(DeepFreeze.FROZEN_MECHANISM.toStack(), Component.translatable("createevenmorerecipes.info.deepfreeze.frozen_mechanism"));
        registration.addItemStackInfo(DeepFreeze.ICE_MECHANISM.toStack(), Component.translatable("createevenmorerecipes.info.deepfreeze.ice_mechanism"));
        registration.addItemStackInfo(DeepFreeze.COLD_MANIFOLD_ITEM.toStack(), Component.translatable("createevenmorerecipes.info.deepfreeze.cold_manifold"));
        registration.addItemStackInfo(DeepFreeze.COMPRESSED_COLD_PLATE_ITEM.toStack(), Component.translatable("createevenmorerecipes.info.deepfreeze.compressed_cold_plate"));
        registration.addItemStackInfo(DeepFreeze.FROST_SENSOR_ITEM.toStack(), Component.translatable("createevenmorerecipes.info.deepfreeze.frost_sensor"));
        registration.addItemStackInfo(DeepFreeze.ICE_CHEST_ITEM.toStack(), Component.translatable("createevenmorerecipes.info.deepfreeze.ice_chest"));
        registration.addItemStackInfo(DeepFreeze.RIME_CRYSTAL.toStack(), Component.translatable("createevenmorerecipes.info.deepfreeze.rime_crystal"));
        registration.addItemStackInfo(java.util.List.of(DeepFreeze.FROZEN_BERRIES.toStack(), DeepFreeze.FROZEN_FISH_FILLET.toStack(),
            DeepFreeze.FROZEN_MEAT_CUT.toStack(), DeepFreeze.FROZEN_VEGETABLES.toStack(), DeepFreeze.FROZEN_DOUGH.toStack(),
            DeepFreeze.FROZEN_TREAT.toStack()), Component.translatable("createevenmorerecipes.info.deepfreeze.frozen_foods"));
        registration.addItemStackInfo(java.util.List.of(DeepFreeze.MIRROR_GLASS_ITEM.toStack(), DeepFreeze.INSULATED_GLASS_ITEM.toStack()),
            Component.translatable("createevenmorerecipes.info.deepfreeze.deposition_glass"));
        registration.addItemStackInfo(DeepFreeze.SUPERCONDUCTING_MAGNET_ITEM.toStack(),
            Component.translatable("createevenmorerecipes.info.deepfreeze.superconducting_magnet"));
        registration.addItemStackInfo(java.util.List.of(com.more_recipes.even_more_recipes.deepfreeze.BoilOff.TURBINE.stack(),
            com.more_recipes.even_more_recipes.deepfreeze.BoilOff.COMPRESSED_TURBINE.stack()),
            Component.translatable("createevenmorerecipes.info.deepfreeze.boil_off_turbine"));
        registration.addItemStackInfo(DeepFreeze.MAGNETIC_COLLECTOR_ITEM.toStack(),
            Component.translatable("createevenmorerecipes.info.deepfreeze.magnetic_collector"));
        for (String id : java.util.List.of("superconductor_foundry", "deep_freeze_hall"))
            registration.addItemStackInfo(com.more_recipes.even_more_recipes.multiblocks.GrandMultiblocks.CONTROLLER_ITEMS.get(id).toStack(),
                Component.translatable("createevenmorerecipes.info.deepfreeze." + id));
        registration.addItemStackInfo(java.util.stream.Stream.of(DeepFreezeDecor.FROSTED_COBBLE, DeepFreezeDecor.PERMAFROST,
                DeepFreezeDecor.RIME_BRICKS, DeepFreezeDecor.GLACIAL_BRICKS).map(set -> set.base.get().asItem().getDefaultInstance()).toList(),
            Component.translatable("createevenmorerecipes.info.deepfreeze.permafrost"));
        registration.addItemStackInfo(java.util.List.of(DeepFreezeDecor.CRYO_INSULATION_CASING.get().asItem().getDefaultInstance(),
            DeepFreezeDecor.CRYO_INSULATION_PANEL_BLOCK.get().asItem().getDefaultInstance(), DeepFreezeDecor.CRYO_HATCH_DOOR_ITEM.toStack(),
            DeepFreezeDecor.CRYO_LAMP.get().asItem().getDefaultInstance()), Component.translatable("createevenmorerecipes.info.deepfreeze.cryo_insulation"));
        registration.addItemStackInfo(java.util.List.of(DeepFreezeDecor.RIME_CRYSTAL_CLUSTER.get().asItem().getDefaultInstance(),
            DeepFreezeDecor.RIME_LANTERN.get().asItem().getDefaultInstance(), DeepFreezeDecor.INSULATED_GLASS_PANE.get().asItem().getDefaultInstance(),
            DeepFreezeDecor.MIRROR_GLASS_PANE.get().asItem().getDefaultInstance()), Component.translatable("createevenmorerecipes.info.deepfreeze.rime_decor"));
        registration.addItemStackInfo(DeepFreezeDecor.FROST_VENT.get().asItem().getDefaultInstance(),
            Component.translatable("createevenmorerecipes.info.deepfreeze.frost_vent"));
        registration.addItemStackInfo(DeepFreeze.CRYO_GRENADE.toStack(), Component.translatable("createevenmorerecipes.info.deepfreeze.cryo_grenade"));
        registration.addItemStackInfo(DeepFreeze.CRYOSTEEL_SABER.toStack(), Component.translatable("createevenmorerecipes.info.deepfreeze.cryosteel_saber"));
        registration.addItemStackInfo(com.more_recipes.even_more_recipes.deepfreeze.FrostArmor.pieces().stream().map(p -> p.toStack()).toList(),
            Component.translatable("createevenmorerecipes.info.deepfreeze.frost_armor"));
        registration.addItemStackInfo(java.util.List.of(com.more_recipes.even_more_recipes.tacz.armory.Armory.CRYO_TREATED_RIFLING_DIE.toStack(),
            com.more_recipes.even_more_recipes.tacz.armory.Armory.CRYO_TREATED_END_MILL.toStack()),
            Component.translatable("createevenmorerecipes.info.deepfreeze.cryo_treated_tools"));
        registration.addItemStackInfo(java.util.List.of(com.more_recipes.even_more_recipes.hardware.upgrade.MachineUpgrades.SUPERCONDUCTING_BEARING_KIT.toStack(),
            com.more_recipes.even_more_recipes.hardware.upgrade.MachineUpgrades.CRYO_CUTTING_BLADE.toStack()),
            Component.translatable("createevenmorerecipes.info.deepfreeze.cryo_upgrades"));
    }

    private DeepFreezeJEI() {}
}
