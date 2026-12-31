package com.more_recipes.even_more_recipes.fluidindustry.ponder.scenes;

import static com.more_recipes.even_more_recipes.kinetic.ponder.KineticPonder.id;

import com.more_recipes.even_more_recipes.fluidindustry.ponder.FluidIndustryPonderTags;
import com.simibubi.create.foundation.ponder.CreateSceneBuilder;
import com.simibubi.create.infrastructure.ponder.AllCreatePonderTags;

import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * Bronze plumbing scenes. Structures: {@code tools/ponder/fluid_industry_plumbing.py}. Ponder runs no server logic, so
 * nothing is shown moving through the tanks.
 */
public final class PlumbingScenes {

    private PlumbingScenes() {}

    public static void register(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        ResourceLocation tag = FluidIndustryPonderTags.FLUID_INDUSTRY;
        helper.forComponents(id("river_intake"), id("compressed_river_intake"), id("strainer"), id("compressed_strainer"))
            .addStoryBoard("fluid_industry/straining", PlumbingScenes::straining, AllCreatePonderTags.FLUIDS, tag);
        helper.forComponents(id("flow_regulator"), id("hand_transfer_pump"), id("drip_feeder"))
            .addStoryBoard("fluid_industry/dosing", PlumbingScenes::dosing, AllCreatePonderTags.FLUIDS, tag);
    }

    public static void straining(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("fluid_industry/straining", "Straining River Water");
        scene.configureBasePlate(0, 0, 7);
        scene.showBasePlate();

        BlockPos intake = util.grid().at(1, 2, 2);
        BlockPos pump = util.grid().at(2, 2, 2);
        BlockPos strainer = util.grid().at(4, 2, 2);

        scene.idle(5);
        scene.world().showSection(util.select().fromTo(0, 1, 2, 3, 1, 2), Direction.DOWN);
        scene.world().showSection(util.select().fromTo(0, 2, 2, 1, 2, 2), Direction.DOWN);
        scene.idle(15);
        scene.overlay().showText(100)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(intake))
            .text("In a river or swamp, a River Intake with water beside it collects Silt Water. It needs no power.");
        scene.idle(110);

        scene.world().showSection(util.select().fromTo(2, 2, 2, 3, 2, 2), Direction.DOWN);
        scene.world().showSection(util.select().fromTo(4, 1, 2, 4, 2, 2), Direction.DOWN);
        scene.world().setKineticSpeed(util.select().position(4, 1, 2), 32);
        scene.world().setKineticSpeed(util.select().position(strainer), 32);
        scene.idle(15);
        scene.overlay().showText(90)
            .placeNearTarget()
            .pointAt(util.vector().topOf(pump))
            .text("A Mechanical Pump has to draw the Silt Water out.");
        scene.idle(100);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(strainer))
            .text("The Strainer, turned from below, splits it into clean water and a chance of sand, clay or River Silt.");
        scene.idle(130);
        scene.overlay().showControls(util.vector().topOf(strainer), Pointing.DOWN, 60).rightClick();
        scene.overlay().showText(80)
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().blockSurface(strainer, Direction.NORTH))
            .text("Take the solids by hand, with a funnel or with an arm.");
        scene.idle(90);
        scene.markAsFinished();
    }

    public static void dosing(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("fluid_industry/dosing", "Metering Fluids");
        scene.configureBasePlate(0, 0, 9);
        scene.scaleSceneView(.8f);
        scene.showBasePlate();

        BlockPos regulator = util.grid().at(1, 1, 2);
        BlockPos hand = util.grid().at(4, 1, 2);
        BlockPos feeder = util.grid().at(7, 2, 2);

        scene.idle(5);
        scene.world().showSection(util.select().fromTo(0, 1, 2, 2, 1, 2), Direction.DOWN);
        scene.idle(15);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(regulator))
            .text("Pump fluid into a Flow Regulator and it only lets the dialled amount through, 1 to 200 mB a tick.");
        scene.idle(130);
        scene.overlay().showText(80)
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().blockSurface(regulator, Direction.NORTH))
            .text("A redstone signal shuts it.");
        scene.idle(90);

        scene.world().showSection(util.select().fromTo(3, 1, 2, 5, 1, 2), Direction.DOWN);
        scene.idle(15);
        scene.overlay().showControls(util.vector().topOf(hand), Pointing.DOWN, 60).rightClick();
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(hand))
            .text("Each use of a Hand Transfer Pump moves 250 mB from the tank behind it to the tank in front.");
        scene.idle(120);

        scene.world().showSection(util.select().fromTo(7, 1, 2, 7, 2, 2), Direction.DOWN);
        scene.idle(15);
        scene.overlay().showControls(util.vector().topOf(feeder), Pointing.DOWN, 60)
            .withItem(new ItemStack(Items.WATER_BUCKET));
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(feeder))
            .text("A Drip Feeder mounted on a machine gives it a dose every second. While powered, it gives one dose per redstone pulse.");
        scene.idle(130);
        scene.markAsFinished();
    }
}
