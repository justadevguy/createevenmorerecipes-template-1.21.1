package com.more_recipes.even_more_recipes.logext.ponder.scenes;

import com.simibubi.create.AllItems;
import com.simibubi.create.foundation.ponder.CreateSceneBuilder;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.api.scene.Selection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** The Away Factory: docks, survey, measuring and the trip. */
public final class AwayScenes {
    private AwayScenes() {}

    public static void ledger(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("away_factory/ledger", "The Away Factory");
        scene.configureBasePlate(0, 0, 7);
        scene.showBasePlate();

        BlockPos mill = util.grid().at(3, 2, 2);
        BlockPos input = util.grid().at(0, 2, 1);
        BlockPos output = util.grid().at(6, 2, 1);
        BlockPos ledger = util.grid().at(3, 1, 0);
        BlockPos inBelt = util.grid().at(1, 1, 2);
        BlockPos outBelt = util.grid().at(4, 1, 2);

        Selection millWithMotor = util.select().fromTo(3, 1, 2, 3, 2, 2);
        Selection line = util.select().fromTo(0, 1, 2, 2, 2, 3).add(util.select().fromTo(4, 1, 2, 6, 2, 3));
        Selection belts = util.select().fromTo(1, 1, 2, 2, 1, 3).add(util.select().fromTo(4, 1, 2, 5, 1, 3));

        scene.idle(5);
        scene.world().showSection(millWithMotor, Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(90)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(mill))
            .text("Machines stop when their chunks unload. A Factory Ledger pays for that time afterwards.");
        scene.idle(100);

        scene.world().showSection(line, Direction.DOWN);
        scene.world().setKineticSpeed(millWithMotor, 32);
        // A belt along X carries towards +X at a negative speed
        scene.world().setKineticSpeed(belts, -32);
        scene.idle(15);
        scene.overlay().showText(100)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(mill))
            .text("Build your factory as usual. Here funnels and belts take Wheat from one barrel through the Millstone into another.");
        ItemStack wheat = new ItemStack(Items.WHEAT);
        ItemStack flour = AllItems.WHEAT_FLOUR.asStack();
        for (int i = 0; i < 3; i++) {
            scene.world().flapFunnel(inBelt.above(), true);
            scene.world().createItemOnBelt(inBelt, Direction.WEST, wheat);
            scene.idle(20);
            scene.world().flapFunnel(outBelt.above(), true);
            scene.world().createItemOnBelt(outBelt, Direction.WEST, flour);
            scene.idle(20);
        }
        scene.idle(20);

        scene.world().showSection(util.select().position(input).add(util.select().position(output)), Direction.SOUTH);
        scene.idle(15);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().centerOf(input))
            .text("An Input Dock and an Output Dock sit on the storage the factory takes from and fills. They move no items themselves.");
        scene.idle(120);

        scene.world().showSection(util.select().position(ledger), Direction.NORTH);
        scene.idle(10);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(ledger))
            .text("Place the Ledger by hand. With the Survey Tool, click it, then two corners around the factory, then each dock.");
        scene.idle(120);

        scene.overlay().showText(100)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().centerOf(ledger))
            .text("An empty hand starts measuring. Keep the factory loaded and running for 6 minutes.");
        scene.idle(110);

        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(output))
            .text("Once you were away, it takes real inputs and fills the outputs, at part of the measured speed. Only recipes of your machines count.");
        scene.idle(130);

        scene.overlay().showText(100)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().centerOf(ledger))
            .text("Upgrades lengthen trips or raise the speed. A comparator or Display Link can read the Ledger.");
        scene.idle(110);
        scene.markAsFinished();
    }
}
