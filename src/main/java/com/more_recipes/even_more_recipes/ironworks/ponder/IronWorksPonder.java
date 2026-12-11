package com.more_recipes.even_more_recipes.ironworks.ponder;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.ironworks.decor.IronWorksDecor;
import com.more_recipes.even_more_recipes.ironworks.mechanics.IronWorksMechanics;
import com.more_recipes.even_more_recipes.ironworks.tiers.IronWorksTiers;
import com.simibubi.create.foundation.ponder.CreateSceneBuilder;

import net.createmod.ponder.api.registration.PonderPlugin;
import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.createmod.ponder.api.registration.PonderTagRegistrationHelper;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;

/**
 * Ponder plugin for Iron Works: registers the Iron Works tag and basic scenes.
 */
public class IronWorksPonder implements PonderPlugin {

    public static final ResourceLocation IRONWORKS_TAG =
        ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "ironworks");

    @Override
    public String getModId() {
        return CreateEvenMoreRecipes.MODID;
    }

    @Override
    public void registerTags(PonderTagRegistrationHelper<ResourceLocation> helper) {
        helper.registerTag(IRONWORKS_TAG)
            .addToIndex()
            .item(IronWorksTiers.COMPRESSED_GLASS_TANK_FURNACE_ITEM.get())
            .title("Iron Works")
            .description("Heavy Cast Iron machines, thermal networks, and industrial traps.")
            .register();

        helper.addToTag(IRONWORKS_TAG)
            .add(IronWorksTiers.COMPRESSED_GLASS_TANK_FURNACE_ITEM.getId())
            .add(IronWorksTiers.COMPRESSED_CONCRETE_MIXER_ITEM.getId())
            .add(IronWorksMechanics.CAST_IRON_WELDER.getId())
            .add(IronWorksDecor.NAPALM_SPRAYER_ITEM.getId())
            .add(IronWorksDecor.ACID_SPILL_TRAP_ITEM.getId());
    }

    @Override
    public void registerScenes(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        helper.forComponents(IronWorksTiers.COMPRESSED_GLASS_TANK_FURNACE_ITEM.getId())
            .addStoryBoard("ironworks/compressed_furnace", IronWorksPonder::compressedFurnaceScene, IRONWORKS_TAG);

        helper.forComponents(IronWorksDecor.NAPALM_SPRAYER_ITEM.getId())
            .addStoryBoard("ironworks/napalm_sprayer", IronWorksPonder::napalmSprayerScene, IRONWORKS_TAG);
    }

    private static void compressedFurnaceScene(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("compressed_glass_tank_furnace", "Compressed Glass Tank Furnace");
        scene.configureBasePlate(0, 0, 5);
        scene.showBasePlate();
        scene.idle(10);
        scene.overlay().showText(60)
            .text("The Compressed Glass Tank Furnace holds 8x as much Molten Glass and melts at 2x speed.")
            .pointAt(util.vector().centerOf(2, 1, 2))
            .placeNearTarget();
        scene.idle(70);
        scene.markAsFinished();
    }

    private static void napalmSprayerScene(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("napalm_sprayer", "Napalm Sprayer");
        scene.configureBasePlate(0, 0, 5);
        scene.showBasePlate();
        scene.idle(10);
        scene.overlay().showText(60)
            .text("Power the Napalm Sprayer with redstone to ignite mobs and place fire up to 3 blocks ahead.")
            .pointAt(util.vector().topOf(2, 1, 2))
            .placeNearTarget();
        scene.idle(70);
        scene.markAsFinished();
    }
}
