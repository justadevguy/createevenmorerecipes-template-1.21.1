package com.more_recipes.even_more_recipes.industry4.ponder.scenes;

import com.more_recipes.even_more_recipes.industry4.decor.CarbonSteelDecor;
import com.more_recipes.even_more_recipes.infrastructure.ponder.InfrastructurePonderTags;
import com.simibubi.create.foundation.ponder.CreateSceneBuilder;

import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.api.scene.Selection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/**
 * The Carbon Steel casing and decor scene ({@code industry4/decor}), in the Infrastructure tag. Structure:
 * {@code tools/ponder/industry4.py}; text numbered by {@code tools/gen_ponder_lang.py}.
 */
public final class Industry4DecorScenes {

    private Industry4DecorScenes() {}

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.MODID, path);
    }

    /** Called from {@code Industry4PonderScenes.register}. */
    public static void register(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        helper.forComponents(id("carbon_steel_casing"), id("carbon_steel_encased_shaft"), id("carbon_steel_encased_cogwheel"),
                id("carbon_steel_encased_large_cogwheel"), id("carbon_steel_plating"), id("carbon_steel_plating_slab"),
                id("carbon_steel_plating_stairs"), id("carbon_steel_plating_wall"), id("carbon_steel_grating"),
                id("carbon_steel_catwalk"), id("carbon_steel_catwalk_stairs"), id("carbon_steel_bars"),
                id("carbon_steel_door"), id("carbon_steel_lamp"))
            .addStoryBoard("industry4/decor", Industry4DecorScenes::decor, InfrastructurePonderTags.INFRASTRUCTURE);
    }

    public static void decor(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("industry4/decor", "Carbon Steel Casing and Decor");
        scene.configureBasePlate(0, 0, 7);
        scene.scaleSceneView(.8f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos topShaft = util.grid().at(1, 2, 1);
        Selection drive = util.select().fromTo(1, 0, 1, 1, 2, 1);
        Selection casing = util.select().position(3, 1, 1);
        Selection door = util.select().fromTo(5, 1, 1, 5, 2, 1);
        Selection plain = util.select().fromTo(0, 1, 3, 2, 1, 3);
        Selection walk = util.select().fromTo(3, 1, 3, 4, 1, 3);
        Selection rest = util.select().fromTo(5, 1, 3, 6, 1, 3);

        scene.idle(5);
        scene.world().showSection(drive, Direction.DOWN);
        scene.world().setKineticSpeed(drive, 16);
        scene.idle(15);
        scene.world().showSection(casing, Direction.DOWN);
        scene.overlay().showControls(util.vector().blockSurface(topShaft, Direction.WEST), Pointing.RIGHT, 40).rightClick()
            .withItem(new ItemStack(CarbonSteelDecor.CARBON_STEEL_CASING.get()));
        scene.idle(10);
        scene.world().replaceBlocks(util.select().position(topShaft),
            CarbonSteelDecor.CARBON_STEEL_ENCASED_SHAFT.get().defaultBlockState().setValue(BlockStateProperties.AXIS, Direction.Axis.Y), true);
        scene.world().setKineticSpeed(drive, 16);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(topShaft))
            .text("A Carbon Steel Casing is an Andesite Casing with a Carbon Steel Sheet. Apply it to a Shaft, Cogwheel or Large Cogwheel to encase it, as with any casing. The shaft keeps turning, and neighbouring casings join up.");
        scene.idle(140);

        scene.world().showSection(plain, Direction.DOWN);
        scene.idle(10);
        scene.world().showSection(walk, Direction.DOWN);
        scene.idle(10);
        scene.world().showSection(rest, Direction.DOWN);
        scene.world().showSection(door, Direction.DOWN);
        scene.overlay().showText(140)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().topOf(util.grid().at(2, 1, 3)))
            .text("The same blued metal makes Plating (with slab, stairs and wall), Grating, Catwalks and their stairs, Bars, a Door and a Lamp. All of them are broken fastest with a pickaxe.");
        scene.idle(150);
        scene.markAsFinished();
    }
}
