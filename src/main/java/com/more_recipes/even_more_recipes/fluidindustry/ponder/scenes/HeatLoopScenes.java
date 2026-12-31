package com.more_recipes.even_more_recipes.fluidindustry.ponder.scenes;

import static com.more_recipes.even_more_recipes.kinetic.ponder.KineticPonder.id;

import com.more_recipes.even_more_recipes.fluidindustry.ponder.FluidIndustryPonderTags;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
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

/** The thermal oil heat loop. Structure: {@code tools/ponder/fluid_industry_heat.py}. */
public final class HeatLoopScenes {

    private HeatLoopScenes() {}

    public static void register(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        helper.forComponents(id("thermal_oil_heater"), id("compressed_thermal_oil_heater"), id("heat_jacket"),
                id("expansion_tank"), id("heat_meter"))
            .addStoryBoard("fluid_industry/heat_loop", HeatLoopScenes::heatLoop, AllCreatePonderTags.FLUIDS,
                FluidIndustryPonderTags.FLUID_INDUSTRY);
    }

    public static void heatLoop(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("fluid_industry/heat_loop", "Heating with Thermal Oil");
        scene.configureBasePlate(0, 0, 7);
        scene.showBasePlate();

        BlockPos heater = util.grid().at(1, 2, 2);
        BlockPos tank = util.grid().at(1, 3, 2);
        BlockPos pump = util.grid().at(3, 2, 2);
        BlockPos jacket = util.grid().at(5, 2, 2);
        BlockPos meter = util.grid().at(5, 2, 1);

        scene.idle(5);
        scene.world().showSection(util.select().fromTo(1, 1, 2, 1, 2, 2), Direction.DOWN);
        scene.idle(15);
        scene.overlay().showText(100)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(heater))
            .text("A Thermal Oil Heater over a lit Blaze Burner turns Thermal Oil hot.");
        scene.idle(110);
        scene.world().showSection(util.select().position(tank), Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(90)
            .placeNearTarget()
            .pointAt(util.vector().topOf(tank))
            .text("An Expansion Tank on top keeps it filled with cold oil.");
        scene.idle(100);

        scene.world().showSection(util.select().fromTo(2, 2, 2, 4, 2, 2), Direction.WEST);
        scene.world().showSection(util.select().fromTo(5, 1, 2, 5, 3, 2), Direction.DOWN);
        scene.world().setKineticSpeed(util.select().position(pump), 32);
        scene.idle(15);
        scene.world().modifyBlock(jacket, state -> state.setValue(BlazeBurnerBlock.HEAT_LEVEL, HeatLevel.KINDLED), false);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(jacket, Direction.NORTH))
            .text("Pump the hot oil into a Heat Jacket. It heats the machine above, only while that machine needs it.");
        scene.idle(130);
        scene.overlay().showText(90)
            .placeNearTarget()
            .pointAt(util.vector().topOf(pump))
            .text("The cooled oil stays in the jacket. Pump it back to the heater.");
        scene.idle(100);

        scene.world().showSection(util.select().position(meter), Direction.SOUTH);
        scene.idle(10);
        scene.overlay().showText(90)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().centerOf(meter))
            .text("A Heat Meter reads the block it is on, for comparators and Display Links.");
        scene.idle(100);
        scene.overlay().showControls(util.vector().topOf(heater), Pointing.DOWN, 60)
            .rightClick()
            .withItem(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(id("slag_wool_lagging"))));
        scene.overlay().showText(90)
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().blockSurface(heater, Direction.WEST))
            .text("Slag Wool Lagging makes a heater faster and a jacket thriftier.");
        scene.idle(100);
        scene.markAsFinished();
    }
}
