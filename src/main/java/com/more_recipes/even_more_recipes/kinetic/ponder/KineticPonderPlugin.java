package com.more_recipes.even_more_recipes.kinetic.ponder;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.createmod.ponder.api.registration.PonderPlugin;
import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.createmod.ponder.api.registration.PonderTagRegistrationHelper;
import net.minecraft.resources.ResourceLocation;

/** The Ponder plugin of this mod (see {@link KineticPonder}). */
public class KineticPonderPlugin implements PonderPlugin {

    @Override
    public String getModId() {
        return CreateEvenMoreRecipes.MODID;
    }

    @Override
    public void registerScenes(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        KineticPonderScenes.register(helper);
    }

    @Override
    public void registerTags(PonderTagRegistrationHelper<ResourceLocation> helper) {
        KineticPonderTags.register(helper);
    }
}
