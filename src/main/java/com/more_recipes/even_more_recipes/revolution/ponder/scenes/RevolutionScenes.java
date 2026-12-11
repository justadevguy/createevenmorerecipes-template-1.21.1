package com.more_recipes.even_more_recipes.revolution.ponder.scenes;

import com.simibubi.create.foundation.ponder.CreateSceneBuilder;

import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.minecraft.core.Direction;

/**
 * Ponder scenes for the Industrial Revolution update.
 */
public final class RevolutionScenes {

    private RevolutionScenes() {}

    public static void rotaryKiln(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("revolution_rotary_kiln", "Bulk Smelting with the Rotary Kiln");
        scene.configureBasePlate(0, 0, 5);
        scene.world().showSection(util.select().layer(0), Direction.UP);
        scene.idle(10);

        scene.world().showSection(util.select().fromTo(1, 1, 1, 3, 2, 3), Direction.DOWN);
        scene.idle(15);

        scene.overlay().showText(70)
            .text("The Rotary Kiln smelts and blasts items continuously when heated from below.")
            .pointAt(util.vector().centerOf(2, 2, 2))
            .placeNearTarget();
        scene.idle(80);

        scene.overlay().showText(70)
            .text("Chain up to 2 Rotary Kiln Drums in front of the kiln for +50%% speed per drum.")
            .pointAt(util.vector().centerOf(2, 2, 1))
            .placeNearTarget();
        scene.idle(80);
    }

    public static void cncMill(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("revolution_cnc_mill", "Blueprint Assembly in the CNC Milling Center");
        scene.configureBasePlate(0, 0, 5);
        scene.world().showSection(util.select().layer(0), Direction.UP);
        scene.idle(10);

        scene.world().showSection(util.select().fromTo(1, 1, 1, 3, 2, 3), Direction.DOWN);
        scene.idle(15);

        scene.overlay().showText(70)
            .text("Right-click a Drafting Table with a Machining Blueprint to imprint a pattern.")
            .pointAt(util.vector().centerOf(1, 1, 2))
            .placeNearTarget();
        scene.idle(80);

        scene.overlay().showText(70)
            .text("Slot the blueprint into the CNC Milling Center to assemble mechanisms in a single machine.")
            .pointAt(util.vector().centerOf(3, 1, 2))
            .placeNearTarget();
        scene.idle(80);
    }

    public static void compoundTurbine(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("revolution_compound_turbine", "Scaling Power with the Compound Steam Turbine");
        scene.configureBasePlate(0, 0, 5);
        scene.world().showSection(util.select().layer(0), Direction.UP);
        scene.idle(10);

        scene.world().showSection(util.select().fromTo(1, 1, 1, 3, 2, 4), Direction.DOWN);
        scene.idle(15);

        scene.overlay().showText(70)
            .text("Supply Steam, Fuel Gas, or Producer Gas to spin the Compound Steam Turbine at 64 RPM.")
            .pointAt(util.vector().centerOf(2, 1, 1))
            .placeNearTarget();
        scene.idle(80);

        scene.overlay().showText(70)
            .text("Chain up to 4 Turbine Stages behind it to multiply stress capacity up to 5x.")
            .pointAt(util.vector().centerOf(2, 1, 3))
            .placeNearTarget();
        scene.idle(80);
    }

    public static void indexingTable(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("revolution_indexing_table", "Compact Assembly on the Rotary Indexing Table");
        scene.configureBasePlate(0, 0, 5);
        scene.world().showSection(util.select().layer(0), Direction.UP);
        scene.idle(10);

        scene.world().showSection(util.select().fromTo(1, 1, 1, 3, 2, 3), Direction.DOWN);
        scene.idle(15);

        scene.overlay().showText(70)
            .text("The Rotary Indexing Table steps up to 4 items 90 degrees per cycle around its quadrants.")
            .pointAt(util.vector().centerOf(2, 1, 2))
            .placeNearTarget();
        scene.idle(80);
    }
}
