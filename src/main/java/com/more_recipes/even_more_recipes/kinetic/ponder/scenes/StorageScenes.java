package com.more_recipes.even_more_recipes.kinetic.ponder.scenes;

import com.more_recipes.even_more_recipes.kinetic.KineticTier;
import com.more_recipes.even_more_recipes.kinetic.storage.FlywheelAccumulatorBlock;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.kinetics.simpleRelays.ShaftBlock;
import com.simibubi.create.foundation.ponder.CreateSceneBuilder;

import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.api.scene.Selection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

/** Scenes of the stress stores: Flywheel Accumulator (and its Compressed version) and Clockwork Spring. */
public class StorageScenes {

    private static BlockState shaftX() {
        return AllBlocks.SHAFT.getDefaultState().setValue(ShaftBlock.AXIS, Direction.Axis.X);
    }

    public static void flywheelAccumulator(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("flywheel_accumulator", "Storing Stress in Flywheel Accumulators");
        scene.configureBasePlate(0, 0, 5);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos accPos = util.grid().at(2, 1, 2);
        Selection motor = util.select().position(4, 1, 2);
        Selection line = util.select().fromTo(0, 1, 2, 4, 1, 2);
        Selection gauge = util.select().position(3, 1, 2);
        Selection loads = util.select().fromTo(0, 1, 2, 1, 1, 2);

        scene.idle(5);
        scene.world().showSection(line, Direction.DOWN);
        scene.world().setKineticSpeed(line, 32);
        SceneKit.usage(scene, gauge, .3f);
        scene.idle(15);

        scene.overlay().showText(80)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(accPos))
            .text("A Flywheel Accumulator stores stress in a heavy steel flywheel. It is a battery for a rotation network.");
        scene.idle(90);

        for (int level = 1; level <= 4; level++) {
            SceneKit.charge(scene, accPos, FlywheelAccumulatorBlock.CHARGE, level);
            scene.idle(12);
        }
        scene.overlay().showText(90)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().topOf(accPos))
            .text("While something else drives it, it charges at up to 512 su whenever the network is below 90%% usage. The lamps on its frame show the charge.");
        scene.idle(100);

        scene.world().setBlock(util.grid().at(1, 1, 2), SceneKit.wheel(), true);
        scene.world().setBlock(util.grid().at(0, 1, 2), SceneKit.wheel(), true);
        scene.world().setKineticSpeed(loads, 32);
        SceneKit.usage(scene, gauge, .98f);
        scene.effects().indicateRedstone(util.grid().at(3, 1, 2));
        SceneKit.charge(scene, accPos, FlywheelAccumulatorBlock.CHARGE, 3);
        scene.overlay().showText(100)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().topOf(accPos))
            .text("Once the usage goes above 95%% it covers the peak instead, adding up to 1,024 su of capacity from its charge.");
        scene.idle(110);

        scene.world().hideSection(motor, Direction.UP);
        scene.idle(20);
        scene.overlay().showText(100)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(accPos))
            .text("If every other source stops, it keeps the shaft turning at the same speed with up to 1,024 su, until it runs dry.");
        for (int level = 2; level >= 0; level--) {
            scene.idle(30);
            SceneKit.charge(scene, accPos, FlywheelAccumulatorBlock.CHARGE, level);
        }
        scene.idle(10);
        scene.world().setKineticSpeed(line, 0);
        SceneKit.usage(scene, gauge, 0f);
        scene.idle(20);

        scene.world().setBlock(util.grid().at(1, 1, 2), shaftX(), false);
        scene.world().setBlock(util.grid().at(0, 1, 2), shaftX(), false);
        scene.world().showSection(motor, Direction.DOWN);
        scene.world().setBlock(accPos, KineticTier.COMPRESSED_FLYWHEEL_ACCUMULATOR.get().defaultBlockState()
            .setValue(FlywheelAccumulatorBlock.AXIS, Direction.Axis.X)
            .setValue(FlywheelAccumulatorBlock.CHARGE, 4), true);
        scene.world().setKineticSpeed(line, 32);
        SceneKit.usage(scene, gauge, .2f);
        scene.idle(10);
        scene.overlay().showText(100)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(accPos))
            .text("The Compressed Flywheel Accumulator, spun up in Blazesteel, stores 10 times as much and charges and discharges at 8 times the rates.");
        scene.idle(110);

        scene.overlay().showControls(util.vector().topOf(accPos), Pointing.DOWN, 60)
            .withItem(new ItemStack(KineticTier.COMPRESSED_FLYWHEEL_ACCUMULATOR_ITEM.get()));
        scene.overlay().showText(100)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().topOf(accPos))
            .text("Broken, an accumulator keeps its charge, so it can be carried like a battery. A comparator reads how full it is.");
        scene.idle(110);
        scene.markAsFinished();
    }

    public static void clockworkSpring(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("clockwork_spring", "Winding Up the Clockwork Spring");
        scene.configureBasePlate(0, 0, 5);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos springPos = util.grid().at(2, 1, 2);
        BlockPos crankPos = util.grid().at(4, 1, 2);
        Selection crank = util.select().position(crankPos);
        Selection line = util.select().fromTo(0, 1, 2, 4, 1, 2);
        Selection springSide = util.select().fromTo(0, 1, 2, 2, 1, 2);
        BlockPos leverPos = util.grid().at(2, 1, 3);
        Selection lever = util.select().position(leverPos);

        scene.idle(5);
        scene.world().showSection(line, Direction.DOWN);
        scene.world().showSection(lever, Direction.DOWN);
        scene.idle(15);

        scene.overlay().showText(80)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(springPos))
            .text("A Clockwork Spring is a small, hand-wound store of stress. Crank it up now, let it go later.");
        scene.idle(90);

        scene.overlay().showControls(util.vector().centerOf(crankPos), Pointing.DOWN, 40).rightClick();
        scene.idle(7);
        scene.world().setKineticSpeed(line, 32);
        scene.effects().rotationDirectionIndicator(crankPos);
        for (int level = 1; level <= 4; level++) {
            SceneKit.charge(scene, springPos, FlywheelAccumulatorBlock.CHARGE, level);
            scene.idle(12);
        }
        scene.overlay().showText(90)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().topOf(springPos))
            .text("Without a redstone signal it only winds, taking up to 64 su of spare capacity while it is turned. A Hand Crank does nicely.");
        scene.idle(100);

        scene.world().setKineticSpeed(line, 0);
        scene.world().hideSection(crank, Direction.EAST);
        scene.idle(25);

        scene.world().toggleRedstonePower(lever);
        scene.effects().indicateRedstone(leverPos);
        scene.world().setKineticSpeed(springSide, 32);
        scene.effects().rotationSpeedIndicator(springPos.west());
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().topOf(springPos))
            .text("With a redstone signal it only releases. On a busy network it adds up to 128 su, and with nothing else driving it, it turns the shaft by itself at the speed and direction it was wound.");
        for (int level = 3; level >= 0; level--) {
            scene.idle(30);
            SceneKit.charge(scene, springPos, FlywheelAccumulatorBlock.CHARGE, level);
        }
        scene.world().setKineticSpeed(springSide, 0);
        scene.idle(20);
        scene.markAsFinished();
    }
}
