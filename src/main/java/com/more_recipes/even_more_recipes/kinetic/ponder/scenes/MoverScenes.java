package com.more_recipes.even_more_recipes.kinetic.ponder.scenes;

import com.more_recipes.even_more_recipes.kinetic.movers.SteelMovers;
import com.more_recipes.even_more_recipes.kinetic.movers.SteelMechanicalPistonBlock;
import com.simibubi.create.content.contraptions.piston.MechanicalPistonBlock.PistonState;
import com.simibubi.create.content.contraptions.piston.MechanicalPistonHeadBlock;
import com.simibubi.create.foundation.ponder.CreateSceneBuilder;

import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.element.ElementLink;
import net.createmod.ponder.api.element.WorldSectionElement;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.api.scene.Selection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.PistonType;

/** Scenes of the steel movers: Piston (and Sticky), Rope Pulley and Gantry Carriage. */
public class MoverScenes {

    /** The Steel piston in the rig's position: facing west, extended along Z (its "moving" state). */
    private static BlockState steelPiston(boolean sticky) {
        return (sticky ? SteelMovers.STICKY_STEEL_MECHANICAL_PISTON : SteelMovers.STEEL_MECHANICAL_PISTON).get()
            .defaultBlockState()
            .setValue(SteelMechanicalPistonBlock.FACING, Direction.WEST)
            .setValue(SteelMechanicalPistonBlock.AXIS_ALONG_FIRST_COORDINATE, false)
            .setValue(SteelMechanicalPistonBlock.STATE, PistonState.MOVING);
    }

    /** Pushes the contraption one block west in {@code ticks} ticks and puts a pole behind it. */
    private static ElementLink<WorldSectionElement> step(CreateSceneBuilder scene, SceneBuildingUtil util,
                                                         ElementLink<WorldSectionElement> contraption, int poleX, int ticks) {
        scene.world().moveSection(contraption, util.vector().of(-1, 0, 0), ticks);
        scene.idle(ticks);
        ElementLink<WorldSectionElement> pole =
            scene.world().showIndependentSection(util.select().position(poleX, 1, 0), Direction.EAST);
        scene.world().moveSection(pole, util.vector().of(0, 0, 3), 0);
        return pole;
    }

    public static void steelPiston(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("steel_piston", "Pushing Faster with the Steel Mechanical Piston");
        scene.configureBasePlate(0, 0, 7);
        scene.scaleSceneView(.8f);

        BlockPos piston = util.grid().at(6, 1, 3);
        Selection kinetics = util.select().fromTo(6, 1, 3, 6, 1, 5);
        Selection head = util.select().fromTo(4, 1, 1, 5, 1, 1);

        scene.world().showSection(util.select().layer(0), Direction.UP);
        scene.idle(5);
        scene.world().showSection(kinetics, Direction.DOWN);
        scene.idle(10);
        ElementLink<WorldSectionElement> contraption = scene.world().showIndependentSection(head, Direction.DOWN);
        scene.world().moveSection(contraption, util.vector().of(0, 0, 2), 0);
        scene.idle(20);

        scene.world().setKineticSpeed(kinetics, 16);
        scene.overlay().showText(70)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(piston))
            .text("At 16 RPM, Create's Mechanical Piston pushes its structure a block in this time.");
        ElementLink<WorldSectionElement> pole1 = step(scene, util, contraption, 5, 40);
        scene.idle(40);

        scene.world().setKineticSpeed(kinetics, 0);
        scene.world().moveSection(contraption, util.vector().of(1, 0, 0), 20);
        scene.world().hideIndependentSection(pole1, Direction.WEST);
        scene.idle(30);

        scene.world().setBlock(piston, steelPiston(false), false);
        scene.world().setKineticSpeed(kinetics, 16);
        scene.overlay().showText(90)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().topOf(piston))
            .text("The Steel Mechanical Piston moves its structure twice as fast for the same RPM: two blocks in the same time. It takes twice the stress.");
        ElementLink<WorldSectionElement> poleA = step(scene, util, contraption, 5, 20);
        ElementLink<WorldSectionElement> poleB = step(scene, util, contraption, 4, 20);
        scene.idle(60);

        scene.overlay().showOutlineWithText(util.select().fromTo(3, 1, 3, 5, 1, 3), 100)
            .placeNearTarget()
            .attachKeyFrame()
            .colored(PonderPalette.GREEN)
            .text("It also takes twice as many Piston Extension Poles as Create's configured limit, so it reaches twice as far. Poles and heads are Create's own.");
        scene.idle(110);

        scene.world().setKineticSpeed(kinetics, 0);
        scene.world().moveSection(contraption, util.vector().of(2, 0, 0), 20);
        scene.world().hideIndependentSection(poleA, Direction.WEST);
        scene.world().hideIndependentSection(poleB, Direction.WEST);
        scene.idle(30);

        scene.overlay().showControls(util.vector().blockSurface(piston, Direction.WEST), Pointing.DOWN, 40).rightClick()
            .withItem(new ItemStack(Items.SLIME_BALL));
        scene.idle(7);
        scene.world().setBlock(piston, steelPiston(true), false);
        scene.world().modifyBlock(util.grid().at(5, 1, 1), state -> state.setValue(MechanicalPistonHeadBlock.TYPE, PistonType.STICKY), false);
        scene.effects().superGlue(piston, Direction.WEST, true);
        scene.overlay().showText(100)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().topOf(piston))
            .text("A Slime Ball on its face makes it a Sticky Steel Mechanical Piston, which pulls the structure back as well as pushing it.");
        scene.idle(110);
        scene.markAsFinished();
    }

    public static void steelPulley(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("steel_rope_pulley", "Hauling Faster with the Steel Rope Pulley");
        scene.configureBasePlate(0, 0, 7);
        scene.scaleSceneView(.8f);
        scene.setSceneOffsetY(-1);

        BlockPos createPulley = util.grid().at(1, 4, 2);
        BlockPos steelPulley = util.grid().at(5, 4, 2);
        Selection drives = util.select().fromTo(1, 4, 2, 1, 4, 4).add(util.select().fromTo(5, 4, 2, 5, 4, 4));
        Selection pillars = util.select().fromTo(1, 1, 4, 1, 3, 4).add(util.select().fromTo(5, 1, 4, 5, 3, 4));

        scene.world().showSection(util.select().layer(0), Direction.UP);
        scene.idle(5);
        scene.world().showSection(pillars, Direction.DOWN);
        scene.idle(5);
        scene.world().showSection(drives, Direction.DOWN);
        scene.idle(5);
        ElementLink<WorldSectionElement> plankA =
            scene.world().showIndependentSection(util.select().position(1, 1, 2), Direction.UP);
        ElementLink<WorldSectionElement> plankB =
            scene.world().showIndependentSection(util.select().position(5, 1, 2), Direction.UP);
        scene.idle(10);

        scene.world().setKineticSpeed(drives, 16);
        scene.world().movePulley(createPulley, 2, 20);
        scene.world().movePulley(steelPulley, 2, 20);
        scene.idle(30);

        scene.overlay().showText(70)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(createPulley, Direction.WEST))
            .text("Both pulleys get the same 16 RPM. On the left is Create's Rope Pulley.");
        scene.idle(80);

        scene.world().movePulley(createPulley, -2, 80);
        scene.world().moveSection(plankA, util.vector().of(0, 2, 0), 80);
        scene.world().movePulley(steelPulley, -2, 40);
        scene.world().moveSection(plankB, util.vector().of(0, 2, 0), 40);
        scene.overlay().showText(80)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().blockSurface(steelPulley, Direction.EAST))
            .text("The Steel Rope Pulley raises and lowers its structure twice as fast. It takes twice the stress.");
        scene.idle(50);
        scene.idle(40);

        scene.overlay().showText(100)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().blockSurface(steelPulley, Direction.NORTH))
            .text("It can also let out twice as much rope as Create's configured limit. It uses Create's rope and magnet, and several steel pulleys under one structure move it together, as in Create.");
        scene.idle(110);
        scene.markAsFinished();
    }

    public static void steelGantry(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("steel_gantry", "Riding Gantry Shafts with the Steel Gantry Carriage");
        scene.configureBasePlate(0, 0, 6);
        scene.scaleSceneView(.9f);

        Selection shaftsA = util.select().fromTo(0, 1, 1, 5, 1, 1);
        Selection shaftsB = util.select().fromTo(0, 1, 4, 5, 1, 4);
        BlockPos createCarriage = util.grid().at(4, 2, 1);
        BlockPos steelCarriage = util.grid().at(4, 2, 4);

        scene.world().showSection(util.select().layer(0), Direction.UP);
        scene.idle(5);
        scene.world().showSection(shaftsA, Direction.DOWN);
        scene.world().showSection(shaftsB, Direction.DOWN);
        scene.idle(10);
        ElementLink<WorldSectionElement> gantryA =
            scene.world().showIndependentSection(util.select().fromTo(4, 2, 1, 4, 3, 1), Direction.DOWN);
        ElementLink<WorldSectionElement> gantryB =
            scene.world().showIndependentSection(util.select().fromTo(4, 2, 4, 4, 3, 4), Direction.DOWN);
        scene.idle(20);

        scene.overlay().showText(80)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(steelCarriage))
            .text("The Steel Gantry Carriage mounts on Create's Gantry Shafts. Both lines here turn at the same speed.");
        scene.idle(90);

        scene.world().setKineticSpeed(shaftsA, 16);
        scene.world().setKineticSpeed(shaftsB, 16);
        scene.world().moveSection(gantryA, util.vector().of(-2, 0, 0), 60);
        scene.world().moveSection(gantryB, util.vector().of(-4, 0, 0), 60);
        scene.overlay().showText(70)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().topOf(steelCarriage).add(-2, 0, 0))
            .text("It rides the shaft twice as fast for the same shaft speed, while Create's carriage (the other row) covers half the distance in the same time.");
        scene.idle(80);

        scene.overlay().showText(100)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().topOf(createCarriage).add(-2, 0, 0))
            .text("Everything else is Create's gantry: glue or chassis build the structure, and a redstone-powered shaft stops the carriage and passes its rotation on.");
        scene.idle(110);
        scene.markAsFinished();
    }
}
