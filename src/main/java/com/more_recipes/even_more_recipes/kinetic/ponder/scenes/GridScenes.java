package com.more_recipes.even_more_recipes.kinetic.ponder.scenes;

import com.more_recipes.even_more_recipes.canister.Canisters;
import com.more_recipes.even_more_recipes.kinetic.goggles.KineticGoggles;
import com.more_recipes.even_more_recipes.kinetic.lubricator.LubricatorBlock;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllItems;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.simibubi.create.foundation.ponder.CreateSceneBuilder;

import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.api.scene.Selection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.RedstoneLampBlock;

/** Scenes of the blocks that tune and watch a network: Lubricator, Kinetic Monitor and Friction Heater. */
public class GridScenes {

    public static void lubricator(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("lubricator", "Reducing Stress with the Lubricator");
        scene.configureBasePlate(0, 0, 5);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos lubPos = util.grid().at(2, 1, 2);
        Selection line = util.select().fromTo(0, 1, 2, 4, 1, 2);
        Selection gauge = util.select().position(3, 1, 2);

        scene.world().setBlock(util.grid().at(1, 1, 2), SceneKit.wheel(), false);
        scene.world().setBlock(util.grid().at(0, 1, 2), SceneKit.wheel(), false);
        scene.idle(5);
        scene.world().showSection(line, Direction.DOWN);
        scene.world().setKineticSpeed(line, 32);
        SceneKit.usage(scene, gauge, .9f);
        scene.idle(15);

        scene.overlay().showText(90)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(lubPos))
            .text("The Lubricator oils every bearing on its network with Gear Oil.");
        scene.idle(100);

        scene.overlay().showControls(util.vector().topOf(lubPos), Pointing.DOWN, 50).rightClick()
            .withItem(new ItemStack(Canisters.COPPER.get()));
        scene.idle(10);
        scene.overlay().showText(80)
            .placeNearTarget()
            .pointAt(util.vector().topOf(lubPos))
            .text("Fill it with a pipe or a Fluid Canister. It holds 4,000 mB and uses 1 mB every half second while the network turns.");
        scene.idle(90);

        scene.world().modifyBlock(lubPos, state -> state.setValue(LubricatorBlock.OILED, true), false);
        SceneKit.usage(scene, gauge, .675f);
        scene.effects().indicateSuccess(util.grid().at(3, 1, 2));
        scene.overlay().showText(100)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().blockSurface(util.grid().at(3, 1, 2), Direction.NORTH))
            .text("While it is oiled, the whole network's stress counts for only 75%%, so the same machines load it 25%% less.");
        scene.idle(110);

        scene.overlay().showText(80)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().topOf(lubPos))
            .text("Lubricators do not stack. One per network is all it takes.");
        scene.idle(90);
        scene.markAsFinished();
    }

    public static void kineticMonitor(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("kinetic_monitor", "Watching Networks with the Kinetic Monitor");
        scene.configureBasePlate(0, 0, 5);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos monitorPos = util.grid().at(2, 1, 2);
        Selection line = util.select().fromTo(0, 1, 2, 4, 1, 2);
        BlockPos linkPos = util.grid().at(2, 1, 3);
        Selection link = util.select().position(linkPos);
        Selection nixies = util.select().fromTo(1, 1, 4, 3, 1, 4);
        BlockPos comparatorPos = util.grid().at(2, 1, 1);
        BlockPos lampPos = util.grid().at(2, 1, 0);
        Selection comparator = util.select().fromTo(2, 1, 0, 2, 1, 1);

        scene.world().setBlock(util.grid().at(1, 1, 2), SceneKit.wheel(), false);
        scene.world().setBlock(util.grid().at(0, 1, 2), SceneKit.wheel(), false);
        scene.idle(5);
        scene.world().showSection(line, Direction.DOWN);
        scene.world().setKineticSpeed(line, 32);
        scene.idle(15);

        scene.overlay().showText(80)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(monitorPos))
            .text("The Kinetic Monitor measures the whole kinetic network it sits on.");
        scene.idle(90);

        scene.overlay().showControls(util.vector().blockSurface(monitorPos, Direction.NORTH), Pointing.RIGHT, 80)
            .withItem(AllItems.GOGGLES.asStack());
        scene.idle(7);
        scene.overlay().showText(100)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.MEDIUM)
            .pointAt(util.vector().blockSurface(monitorPos, Direction.NORTH))
            .text("With Engineer's Goggles it shows usage, speed, the size of the network, stored charge and the biggest consumers, with the last minute's lowest, average and highest usage.");
        scene.idle(110);

        scene.world().showSection(link, Direction.DOWN);
        scene.world().showSection(nixies, Direction.DOWN);
        scene.idle(15);
        scene.world().flashDisplayLink(linkPos);
        SceneKit.nixies(scene, nixies, " 62%  ");
        scene.overlay().showText(100)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().centerOf(linkPos))
            .text("A Display Link on it can show a summary, the top consumers, or the network's accumulators.");
        scene.idle(110);

        scene.world().showSection(comparator, Direction.SOUTH);
        scene.idle(15);
        scene.world().toggleRedstonePower(util.select().position(comparatorPos));
        scene.world().modifyBlock(lampPos, state -> state.setValue(RedstoneLampBlock.LIT, true), false);
        scene.effects().indicateRedstone(comparatorPos);
        scene.overlay().showText(100)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().blockSurface(comparatorPos, Direction.WEST))
            .text("A comparator reads usage times 15 from it, and a full 15 while the network is overstressed.");
        scene.idle(110);
        scene.markAsFinished();
    }

    public static void frictionHeater(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("friction_heater", "Heating with the Friction Heater");
        scene.configureBasePlate(0, 0, 5);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos heaterPos = util.grid().at(2, 1, 2);
        BlockPos topPos = util.grid().at(2, 2, 2);
        Selection line = util.select().fromTo(0, 1, 2, 4, 1, 2);
        Selection top = util.select().position(topPos);

        scene.idle(5);
        scene.world().showSection(line, Direction.DOWN);
        scene.idle(10);
        scene.world().showSection(top, Direction.DOWN);
        scene.world().setKineticSpeed(line, 32);
        scene.idle(15);

        scene.overlay().showText(90)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(heaterPos))
            .text("The Friction Heater turns rotation into heat. A shaft runs through it, and its top is a heating coil.");
        scene.idle(100);

        scene.overlay().showText(80)
            .placeNearTarget()
            .colored(PonderPalette.SLOW)
            .pointAt(util.vector().blockSurface(heaterPos, Direction.NORTH))
            .text("Below 64 RPM the coil stays cold.");
        scene.idle(90);

        scene.world().setKineticSpeed(line, 64);
        scene.world().modifyBlock(heaterPos, state -> state.setValue(BlazeBurnerBlock.HEAT_LEVEL, HeatLevel.KINDLED), false);
        scene.effects().rotationSpeedIndicator(heaterPos.east());
        scene.idle(10);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().topOf(topPos))
            .text("At 64 RPM or more the coil kindles. A Basin on top counts as Heated, like it would over a kindled Blaze Burner, but never Superheated.");
        scene.idle(120);

        scene.overlay().showText(90)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().blockSurface(heaterPos, Direction.NORTH))
            .text("It is a hungry block: 16 su per RPM, which is 1,024 su at 64 RPM.");
        scene.idle(100);

        scene.world().setBlock(topPos, AllBlocks.FLUID_TANK.getDefaultState(), true);
        scene.overlay().showText(100)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(topPos))
            .text("Fluid Tanks on top of it become boilers and get one heat level of heating.");
        scene.idle(110);

        scene.world().setKineticSpeed(line, 32);
        scene.world().modifyBlock(heaterPos, state -> state.setValue(BlazeBurnerBlock.HEAT_LEVEL, HeatLevel.NONE), false);
        scene.overlay().showText(80)
            .placeNearTarget()
            .colored(PonderPalette.SLOW)
            .pointAt(util.vector().topOf(heaterPos))
            .text("Slow down, or overstress the network, and the coil goes cold again.");
        scene.idle(90);
        scene.markAsFinished();
    }

    public static void kineticGoggles(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("kinetic_goggles", "Reading Power Graphs with the Kinetic Goggles");
        scene.configureBasePlate(0, 0, 5);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        Selection line = util.select().fromTo(0, 1, 2, 4, 1, 2);
        Selection gauge = util.select().position(3, 1, 2);
        BlockPos speedPos = util.grid().at(2, 1, 2);
        ItemStack goggles = new ItemStack(KineticGoggles.ITEM.get());

        scene.world().setBlock(util.grid().at(1, 1, 2), SceneKit.wheel(), false);
        scene.world().setBlock(util.grid().at(0, 1, 2), SceneKit.wheel(), false);
        scene.idle(5);
        scene.world().showSection(line, Direction.DOWN);
        scene.world().setKineticSpeed(line, 32);
        SceneKit.usage(scene, gauge, .5f);
        scene.idle(15);

        scene.overlay().showControls(util.vector().topOf(speedPos), Pointing.DOWN, 90).withItem(goggles);
        scene.overlay().showText(90)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(speedPos))
            .text("Kinetic Goggles are worn on the head and count as Engineer's Goggles everywhere: every goggle tooltip in Create and its add-ons shows up with them on.");
        scene.idle(100);

        scene.overlay().showOutline(PonderPalette.MEDIUM, "network", line, 100);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.MEDIUM)
            .pointAt(util.vector().blockSurface(speedPos, Direction.NORTH))
            .text("Look at any kinetic block and a Power Graph panel opens next to the tooltip. It is drawn on screen, so it is not shown here, and it is about the whole network, outlined here.");
        scene.idle(120);

        scene.overlay().showText(120)
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(speedPos, Direction.NORTH))
            .text("The panel shows the network's usage over the last minute as a chart, its stress against its capacity, its three biggest consumers and any charge stored in Flywheel Accumulators or Clockwork Springs.");
        scene.idle(130);

        scene.overlay().showText(90)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().blockSurface(util.grid().at(1, 1, 2), Direction.NORTH))
            .text("The chart follows the network as machines come and go, so you can watch the load build up before anything overstresses.");
        scene.idle(100);
        scene.markAsFinished();
    }
}
