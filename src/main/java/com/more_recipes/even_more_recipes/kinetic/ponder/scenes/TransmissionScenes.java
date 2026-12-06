package com.more_recipes.even_more_recipes.kinetic.ponder.scenes;

import com.more_recipes.even_more_recipes.kinetic.transmission.KineticGovernorBlock;
import com.more_recipes.even_more_recipes.kinetic.transmission.KineticGovernorBlockEntity;
import com.more_recipes.even_more_recipes.kinetic.transmission.OverloadBreakerBlock;
import com.more_recipes.even_more_recipes.kinetic.transmission.RatioGearboxBlock;
import com.more_recipes.even_more_recipes.kinetic.transmission.RatioGearboxBlockEntity;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.foundation.ponder.CreateSceneBuilder;

import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.api.scene.Selection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.RedstoneLampBlock;

/** Scenes of the inline transmission blocks: Ratio Gearbox, Kinetic Governor and Overload Breaker. */
public class TransmissionScenes {

    public static void ratioGearbox(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("ratio_gearbox", "Changing Speed with the Ratio Gearbox");
        scene.configureBasePlate(0, 0, 5);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos boxPos = util.grid().at(2, 1, 2);
        Selection box = util.select().position(boxPos);
        Selection line = util.select().fromTo(0, 1, 2, 4, 1, 2);
        Selection upstream = util.select().fromTo(3, 1, 2, 4, 1, 2);
        Selection downstream = util.select().fromTo(0, 1, 2, 1, 1, 2);
        BlockPos outGauge = util.grid().at(1, 1, 2);
        BlockPos leverPos = util.grid().at(2, 1, 3);
        Selection lever = util.select().position(leverPos);

        scene.idle(5);
        scene.world().showSection(line, Direction.DOWN);
        scene.world().showSection(lever, Direction.DOWN);
        scene.world().setKineticSpeed(line, 16);
        scene.idle(15);

        scene.overlay().showText(80)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(boxPos))
            .text("The Ratio Gearbox is a steel-cased gearbox that passes rotation straight through, multiplied by a ratio.");
        scene.idle(90);

        scene.overlay().showCenteredScrollInput(boxPos, Direction.UP, 60);
        scene.overlay().showText(70)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(boxPos))
            .text("The value panel on its sides sets the ratio: 1/8, 1/4, 1/2, 1, 2, 4 or 8.");
        scene.idle(80);

        scene.world().modifyBlockEntityNBT(box, RatioGearboxBlockEntity.class, nbt -> nbt.putInt("ScrollValue", 4));
        scene.world().setKineticSpeed(downstream, 32);
        scene.effects().rotationSpeedIndicator(boxPos.west(2));
        scene.effects().indicateSuccess(outGauge);
        scene.idle(60);

        scene.world().modifyBlockEntityNBT(box, RatioGearboxBlockEntity.class, nbt -> nbt.putInt("ScrollValue", 1));
        scene.world().setKineticSpeed(downstream, 4);
        scene.effects().rotationSpeedIndicator(boxPos.west(2));
        scene.idle(40);

        scene.world().modifyBlockEntityNBT(box, RatioGearboxBlockEntity.class, nbt -> nbt.putInt("ScrollValue", 6));
        scene.world().setKineticSpeed(downstream, 128);
        scene.effects().rotationSpeedIndicator(boxPos.west(2));
        scene.idle(40);

        scene.world().setKineticSpeed(upstream, 64);
        scene.world().setKineticSpeed(box, 64);
        scene.world().setKineticSpeed(downstream, 256);
        scene.overlay().showText(100)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().topOf(outGauge))
            .text("The output never passes the maximum rotation speed. If it would, the ratio is lowered instead. Nothing is destroyed.");
        scene.idle(110);

        scene.world().setKineticSpeed(upstream, 16);
        scene.world().setKineticSpeed(box, 16);
        scene.world().modifyBlockEntityNBT(box, RatioGearboxBlockEntity.class, nbt -> nbt.putInt("ScrollValue", 4));
        scene.world().setKineticSpeed(downstream, 32);
        scene.idle(20);

        scene.world().toggleRedstonePower(lever);
        scene.effects().indicateRedstone(leverPos);
        scene.world().modifyBlock(boxPos, state -> state.setValue(RatioGearboxBlock.POWERED, true), false);
        scene.world().setKineticSpeed(downstream, -32);
        scene.effects().rotationDirectionIndicator(boxPos.west(2));
        scene.overlay().showText(80)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(leverPos, Direction.NORTH))
            .text("A redstone signal reverses the output, just as it would on a Gearshift.");
        scene.idle(90);
        scene.markAsFinished();
    }

    public static void kineticGovernor(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("kinetic_governor", "Keeping Networks in Check with the Kinetic Governor");
        scene.configureBasePlate(0, 0, 5);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos govPos = util.grid().at(2, 1, 2);
        Selection gov = util.select().position(govPos);
        Selection line = util.select().fromTo(0, 1, 2, 4, 1, 2);
        Selection gauge = util.select().position(3, 1, 2);
        Selection loads = util.select().fromTo(0, 1, 2, 1, 1, 2);

        scene.idle(5);
        scene.world().showSection(line, Direction.DOWN);
        scene.world().setKineticSpeed(line, 32);
        SceneKit.usage(scene, gauge, .3f);
        scene.idle(15);

        scene.overlay().showText(90)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(govPos))
            .text("The Kinetic Governor slows its output down to keep the network from overstressing.");
        scene.idle(100);

        scene.overlay().showCenteredScrollInput(govPos, Direction.UP, 60);
        scene.overlay().showText(70)
            .placeNearTarget()
            .pointAt(util.vector().topOf(govPos))
            .text("Its value panel sets a target stress usage between 50%% and 100%%.");
        scene.idle(80);

        scene.world().setBlock(util.grid().at(1, 1, 2), SceneKit.wheel(), true);
        scene.world().setBlock(util.grid().at(0, 1, 2), SceneKit.wheel(), true);
        scene.world().setKineticSpeed(loads, 32);
        SceneKit.usage(scene, gauge, .97f);
        scene.effects().indicateRedstone(util.grid().at(3, 1, 2));
        scene.idle(30);

        scene.world().modifyBlockEntityNBT(gov, KineticGovernorBlockEntity.class, nbt -> nbt.putInt("GovernorStep", 1));
        scene.world().modifyBlock(govPos, state -> state.setValue(KineticGovernorBlock.THROTTLED, true), false);
        scene.world().setKineticSpeed(loads, 24);
        SceneKit.usage(scene, gauge, .73f);
        scene.effects().rotationSpeedIndicator(govPos.west());
        scene.overlay().showText(100)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.SLOW)
            .pointAt(util.vector().topOf(govPos))
            .text("When the usage passes the target, it steps the output down to 3/4, then 1/2, then 1/4 speed. Its lamp shows that it is slowing things down.");
        scene.idle(110);

        scene.world().setBlock(util.grid().at(1, 1, 2), AllBlocks.SHAFT.getDefaultState()
            .setValue(com.simibubi.create.content.kinetics.simpleRelays.ShaftBlock.AXIS, Direction.Axis.X), true);
        scene.world().setBlock(util.grid().at(0, 1, 2), AllBlocks.SHAFT.getDefaultState()
            .setValue(com.simibubi.create.content.kinetics.simpleRelays.ShaftBlock.AXIS, Direction.Axis.X), true);
        SceneKit.usage(scene, gauge, .3f);
        scene.idle(20);
        scene.world().modifyBlockEntityNBT(gov, KineticGovernorBlockEntity.class, nbt -> nbt.putInt("GovernorStep", 0));
        scene.world().modifyBlock(govPos, state -> state.setValue(KineticGovernorBlock.THROTTLED, false), false);
        scene.world().setKineticSpeed(loads, 32);
        scene.overlay().showText(100)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().topOf(govPos))
            .text("When the load eases it steps back up, but only if the usage would still stay 5 points under the target. It changes at most once a second.");
        scene.idle(110);
        scene.markAsFinished();
    }

    public static void overloadBreaker(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("overload_breaker", "Protecting Networks with the Overload Breaker");
        scene.configureBasePlate(0, 0, 5);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos breakerPos = util.grid().at(2, 1, 2);
        Selection line = util.select().fromTo(0, 1, 2, 4, 1, 2);
        Selection gauge = util.select().position(3, 1, 2);
        Selection loads = util.select().fromTo(0, 1, 2, 1, 1, 2);
        BlockPos lampPos = util.grid().at(2, 1, 3);
        Selection lamp = util.select().position(lampPos);

        scene.idle(5);
        scene.world().showSection(line, Direction.DOWN);
        scene.world().showSection(lamp, Direction.DOWN);
        scene.world().setKineticSpeed(line, 32);
        SceneKit.usage(scene, gauge, .4f);
        scene.idle(15);

        scene.overlay().showText(90)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(breakerPos))
            .text("The Overload Breaker is a clutch that trips by itself. It cuts off its output before the network overstresses.");
        scene.idle(100);

        scene.overlay().showCenteredScrollInput(breakerPos, Direction.UP, 60);
        scene.overlay().showText(70)
            .placeNearTarget()
            .pointAt(util.vector().topOf(breakerPos))
            .text("Its value panel sets the stress usage, from 50%% to 100%%, at which it trips.");
        scene.idle(80);

        scene.world().setBlock(util.grid().at(1, 1, 2), SceneKit.wheel(), true);
        scene.world().setBlock(util.grid().at(0, 1, 2), SceneKit.wheel(), true);
        scene.world().setKineticSpeed(loads, 32);
        SceneKit.usage(scene, gauge, .85f);
        scene.effects().indicateRedstone(util.grid().at(3, 1, 2));
        scene.idle(30);

        scene.world().modifyBlock(breakerPos, state -> state.setValue(OverloadBreakerBlock.TRIPPED, true), false);
        scene.world().modifyBlock(lampPos, state -> state.setValue(RedstoneLampBlock.LIT, true), false);
        scene.world().setKineticSpeed(loads, 0);
        SceneKit.usage(scene, gauge, .1f);
        scene.effects().indicateRedstone(lampPos);
        scene.overlay().showText(100)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().topOf(breakerPos))
            .text("Past the threshold it trips and stops the rotation. While tripped it emits a redstone signal of 15 on every side, and a comparator output of 15.");
        scene.idle(110);

        scene.overlay().showText(80)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(breakerPos))
            .text("A signal into it does not reset it. After 10 seconds it resets by itself and lets the rotation through again.");
        scene.idle(90);

        scene.world().modifyBlock(breakerPos, state -> state.setValue(OverloadBreakerBlock.TRIPPED, false), false);
        scene.world().modifyBlock(lampPos, state -> state.setValue(RedstoneLampBlock.LIT, false), false);
        scene.world().setKineticSpeed(loads, 32);
        SceneKit.usage(scene, gauge, .85f);
        scene.idle(30);

        scene.world().modifyBlock(breakerPos, state -> state.setValue(OverloadBreakerBlock.TRIPPED, true), false);
        scene.world().modifyBlock(lampPos, state -> state.setValue(RedstoneLampBlock.LIT, true), false);
        scene.world().setKineticSpeed(loads, 0);
        SceneKit.usage(scene, gauge, .1f);
        scene.overlay().showText(80)
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().topOf(breakerPos))
            .text("If the load is still too high, it trips again.");
        scene.idle(90);
        scene.markAsFinished();
    }
}
