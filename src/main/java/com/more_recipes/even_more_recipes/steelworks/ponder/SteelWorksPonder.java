package com.more_recipes.even_more_recipes.steelworks.ponder;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.steelworks.SteelWorks;
import net.createmod.ponder.api.registration.PonderPlugin;
import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.createmod.ponder.api.registration.PonderTagRegistrationHelper;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Blocks;

/**
 * Ponder tag and scenes for Steel Works.
 */
public class SteelWorksPonder implements PonderPlugin {
    public static final ResourceLocation STEELWORKS_TAG =
            ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "steelworks");

    @Override
    public String getModId() {
        return CreateEvenMoreRecipes.MODID;
    }

    @Override
    public void registerTags(PonderTagRegistrationHelper<ResourceLocation> helper) {
        helper.registerTag(STEELWORKS_TAG)
                .addToIndex()
                .item(SteelWorks.STEEL_PRESSURE_VESSEL.get(), true, false)
                .title("Steel Works")
                .description("High-pressure steel machinery, hydraulics, pneumatics, welding, and industrial safety.")
                .register();

        helper.addToTag(STEELWORKS_TAG)
                .add(SteelWorks.STEEL_PRESSURE_VESSEL.getId())
                .add(SteelWorks.HEAT_TREATMENT_FURNACE.getId())
                .add(SteelWorks.FUEL_CELL_STACK.getId())
                .add(SteelWorks.HYDRAULIC_PRESS.getId())
                .add(SteelWorks.ARC_WELDER.getId());
    }

    @Override
    public void registerScenes(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        helper.forComponents(SteelWorks.STEEL_PRESSURE_VESSEL.getId(), SteelWorks.HEAT_TREATMENT_FURNACE.getId())
                .addStoryBoard("steelworks/pressure_and_heat", SteelWorksPonder::pressureAndHeatScene, STEELWORKS_TAG);

        helper.forComponents(SteelWorks.FUEL_CELL_STACK.getId(), SteelWorks.HYDRAULIC_PRESS.getId())
                .addStoryBoard("steelworks/power_and_hydraulics", SteelWorksPonder::powerAndHydraulicsScene, STEELWORKS_TAG);

        helper.forComponents(SteelWorks.ARC_WELDER.getId(), SteelWorks.FIRE_SUPPRESSION_SPRINKLER.getId())
                .addStoryBoard("steelworks/welding_and_safety", SteelWorksPonder::weldingAndSafetyScene, STEELWORKS_TAG);
    }

    private static void pressureAndHeatScene(SceneBuilder scene, SceneBuildingUtil util) {
        scene.title("steelworks_pressure_heat", "Pressure Vessels & Heat Treatment");
        scene.configureBasePlate(0, 0, 5);
        scene.showBasePlate();
        scene.idle(10);

        var pos = util.grid().at(2, 1, 2);
        scene.world().setBlock(pos, SteelWorks.STEEL_PRESSURE_VESSEL.get().defaultBlockState(), false);
        scene.world().showSection(util.select().position(pos), Direction.DOWN);
        scene.overlay().showText(60)
                .pointAt(util.vector().centerOf(pos))
                .text("Steel Pressure Vessels store high-pressure fluids and gases safely.");
        scene.idle(70);

        scene.world().setBlock(pos, SteelWorks.HEAT_TREATMENT_FURNACE.get().defaultBlockState(), false);
        scene.overlay().showText(60)
                .pointAt(util.vector().centerOf(pos))
                .text("Heat Treatment Furnaces heat and quench steel parts into Tempered grade.");
        scene.idle(70);
    }

    private static void powerAndHydraulicsScene(SceneBuilder scene, SceneBuildingUtil util) {
        scene.title("steelworks_power_hydraulics", "Fuel Cells & Hydraulics");
        scene.configureBasePlate(0, 0, 5);
        scene.showBasePlate();
        scene.idle(10);

        var pos = util.grid().at(2, 1, 2);
        scene.world().setBlock(pos, SteelWorks.FUEL_CELL_STACK.get().defaultBlockState(), false);
        scene.world().showSection(util.select().position(pos), Direction.DOWN);
        scene.overlay().showText(60)
                .pointAt(util.vector().centerOf(pos))
                .text("Fuel Cell Stacks convert Hydrogen and Oxygen into rotational SU and Water.");
        scene.idle(70);

        scene.world().setBlock(pos, SteelWorks.HYDRAULIC_PRESS.get().defaultBlockState(), false);
        scene.overlay().showText(60)
                .pointAt(util.vector().centerOf(pos))
                .text("Hydraulic Presses use Gear Oil for heavy-duty metal forming.");
        scene.idle(70);
    }

    private static void weldingAndSafetyScene(SceneBuilder scene, SceneBuildingUtil util) {
        scene.title("steelworks_welding_safety", "Arc Welding & Fire Suppression");
        scene.configureBasePlate(0, 0, 5);
        scene.showBasePlate();
        scene.idle(10);

        var pos = util.grid().at(2, 1, 2);
        scene.world().setBlock(pos, SteelWorks.ARC_WELDER.get().defaultBlockState(), false);
        scene.world().showSection(util.select().position(pos), Direction.DOWN);
        scene.overlay().showText(60)
                .pointAt(util.vector().centerOf(pos))
                .text("Arc Welders consume Welding Rods to join heavy steel assemblies.");
        scene.idle(70);

        scene.world().setBlock(pos, SteelWorks.FIRE_SUPPRESSION_SPRINKLER.get().defaultBlockState(), false);
        scene.world().setBlock(pos.east(), Blocks.FIRE.defaultBlockState(), false);
        scene.world().showSection(util.select().position(pos.east()), Direction.DOWN);
        scene.idle(20);
        scene.world().setBlock(pos.east(), Blocks.AIR.defaultBlockState(), false);
        scene.overlay().showText(60)
                .pointAt(util.vector().centerOf(pos))
                .text("Fire Suppression Sprinklers automatically extinguish nearby fires.");
        scene.idle(70);
    }
}
