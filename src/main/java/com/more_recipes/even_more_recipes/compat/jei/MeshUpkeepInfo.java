package com.more_recipes.even_more_recipes.compat.jei;

import com.more_recipes.even_more_recipes.workshop.meshes.MeshUpkeep;
import com.more_recipes.even_more_recipes.workshop.sifter.Sifters;

import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;

/** JEI "info" pages of the mesh upkeep blocks ({@code createevenmorerecipes.info.workshop.mesh_*}). */
final class MeshUpkeepInfo {

    private static final String KEY = "createevenmorerecipes.info.workshop.";

    static void register(IRecipeRegistration registration) {
        for (var item : java.util.List.of(MeshUpkeep.PATCH_KIT, MeshUpkeep.REINFORCED_PATCH_KIT, MeshUpkeep.FRAME,
                MeshUpkeep.OILER, MeshUpkeep.MENDER))
            registration.addItemStackInfo(item.toStack(), Component.translatable(KEY + item.getId().getPath()));
        registration.addItemStackInfo(java.util.List.of(Sifters.SIFTER.stack(), Sifters.COMPRESSED_SIFTER.stack()),
            Component.translatable(KEY + "sifter_alarm"));
        registration.addItemStackInfo(MeshUpkeep.LOOM.stack(), Component.translatable(KEY + "mesh_loom"));
        registration.addItemStackInfo(MeshUpkeep.RACK_ITEM.toStack(), Component.translatable(KEY + "mesh_rack"));
        registration.addItemStackInfo(MeshUpkeep.SIEVE_ITEM.toStack(), Component.translatable(KEY + "hand_sieve"));
    }

    private MeshUpkeepInfo() {}
}
