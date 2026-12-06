package com.more_recipes.even_more_recipes.hardware.ponder.scenes;

import static com.more_recipes.even_more_recipes.kinetic.ponder.KineticPonder.id;

import com.more_recipes.even_more_recipes.hardware.nailgun.NailGuns;
import com.more_recipes.even_more_recipes.hardware.ponder.HardwarePonderTags;
import com.simibubi.create.foundation.ponder.CreateSceneBuilder;
import com.simibubi.create.infrastructure.ponder.AllCreatePonderTags;

import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.element.ElementLink;
import net.createmod.ponder.api.element.WorldSectionElement;
import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.api.scene.Selection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;

/**
 * The Hardware update's Nail Gun scene. Structure: {@code tools/ponder/hardware_nailguns.py}
 * ({@code ponder/hardware/nail_guns.nbt}); text: inline literals numbered by {@code tools/gen_ponder_lang.py}.
 * <p>
 * Glue is shown the way Create's own scenes show it: {@code scene.effects().superGlue(pos, side, fullBlock)} spawns the
 * glue particles, and green outlines mark the box a click would glue (the guns' client outline does the same in play).
 * The piston part copies the Steel piston scene's rig: the head row is slid onto the piston's row and one pole is
 * shown per block of travel.
 */
public final class NailGunScenes {

    private NailGunScenes() {}

    /** Called from {@code HardwarePonderScenes.register}. */
    public static void register(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        helper.forComponents(id("nail_gun"), id("rivet_gun"), id("bolt_driver"))
            .addStoryBoard("hardware/nail_guns", NailGunScenes::nailGuns,
                AllCreatePonderTags.CONTRAPTION_ASSEMBLY, HardwarePonderTags.HARDWARE);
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

    public static void nailGuns(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("hardware/nail_guns", "Gluing with Nail Guns");
        scene.configureBasePlate(0, 0, 7);
        scene.scaleSceneView(.7f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos piston = util.grid().at(9, 1, 3);
        Selection wall = util.select().fromTo(0, 1, 1, 2, 3, 5);
        Selection kinetics = util.select().fromTo(9, 1, 3, 9, 1, 5);
        Selection head = util.select().fromTo(7, 1, 1, 8, 1, 1).add(util.select().position(7, 2, 1));

        scene.idle(5);
        scene.world().showSection(wall, Direction.DOWN);
        scene.idle(15);

        // Nail Gun: the clicked block and the one behind it.
        scene.overlay().showControls(util.vector().blockSurface(util.grid().at(1, 2, 5), Direction.SOUTH), Pointing.DOWN, 40)
            .rightClick().withItem(NailGuns.NAIL_GUN.toStack());
        scene.idle(10);
        scene.overlay().showOutline(PonderPalette.GREEN, "nail", util.select().fromTo(1, 2, 4, 1, 2, 5), 60);
        scene.effects().superGlue(util.grid().at(1, 2, 5), Direction.NORTH, true);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(util.grid().at(1, 2, 5), Direction.SOUTH))
            .text("The Nail Gun glues the block you click to the block behind it with Super Glue, ready for Pistons, Bearings and Pulleys. It costs 1 Iron Nail per block, so 2 here.");
        scene.idle(120);

        // Rivet Gun: a 3x3 face, two deep.
        scene.overlay().showControls(util.vector().blockSurface(util.grid().at(1, 2, 5), Direction.SOUTH), Pointing.DOWN, 40)
            .rightClick().withItem(NailGuns.RIVET_GUN.toStack());
        scene.idle(10);
        scene.overlay().showOutline(PonderPalette.GREEN, "rivet", util.select().fromTo(0, 1, 4, 2, 3, 5), 70);
        scene.effects().superGlue(util.grid().at(1, 2, 5), Direction.NORTH, true);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(util.grid().at(1, 2, 5), Direction.SOUTH))
            .text("The Rivet Gun glues a 3x3 patch of the face you click, together with the blocks behind it: one 3x3x2 box of 18 blocks. A Bronze Rivet pays for 2 blocks, so 9 Rivets here.");
        scene.idle(120);

        // Bolt Driver: a line of 5.
        scene.overlay().showControls(util.vector().blockSurface(util.grid().at(1, 2, 5), Direction.SOUTH), Pointing.DOWN, 40)
            .rightClick().withItem(NailGuns.BOLT_DRIVER.toStack());
        scene.idle(10);
        scene.overlay().showOutline(PonderPalette.GREEN, "bolt", util.select().fromTo(1, 2, 1, 1, 2, 5), 70);
        scene.effects().superGlue(util.grid().at(1, 2, 3), Direction.NORTH, true);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(util.grid().at(1, 2, 5), Direction.SOUTH))
            .text("The Bolt Driver glues a line of 5 blocks going away from the face, and reaches 8 blocks, so it works from a distance. A Steel Bolt pays for 4 blocks: 2 Bolts for the line, the spare blocks stay as credit on the gun.");
        scene.idle(130);

        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(util.grid().at(1, 3, 3)))
            .text("Any gun takes any fastener from your inventory: Iron Nails, Bronze Rivets or Steel Bolts, whole pieces only. Only solid blocks are paid for, and Creative mode pays nothing.");
        scene.idle(130);

        // Removing glue.
        scene.overlay().showControls(util.vector().blockSurface(util.grid().at(1, 2, 5), Direction.SOUTH), Pointing.DOWN, 40)
            .rightClick().withItem(NailGuns.NAIL_GUN.toStack()).whileSneaking();
        scene.idle(10);
        scene.overlay().showOutline(PonderPalette.RED, "unglue", util.select().fromTo(0, 1, 4, 2, 3, 5), 60);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().blockSurface(util.grid().at(1, 2, 5), Direction.SOUTH))
            .text("Sneak and click a glued block to remove its glue. You get 1 Iron Nail back per 4 blocks that were glued, so gluing is always a small net cost.");
        scene.idle(130);

        // A glued group on a piston.
        scene.world().hideSection(wall, Direction.UP);
        scene.idle(10);
        scene.world().showSection(kinetics, Direction.DOWN);
        scene.idle(10);
        ElementLink<WorldSectionElement> contraption = scene.world().showIndependentSection(head, Direction.DOWN);
        scene.world().moveSection(contraption, util.vector().of(0, 0, 2), 0);
        scene.idle(20);
        scene.effects().superGlue(util.grid().at(7, 1, 3), Direction.UP, true);
        scene.overlay().chaseBoundingBoxOutline(PonderPalette.GREEN, "pistonGlue",
            new net.minecraft.world.phys.AABB(util.grid().at(7, 1, 3)).expandTowards(0, 1, 0), 60);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(util.grid().at(7, 2, 3)))
            .text("A plain Mechanical Piston only pushes the block in front of its head. The plank above it is glued to that block, so it rides along.");
        scene.idle(70);

        scene.world().setKineticSpeed(kinetics, 16);
        step(scene, util, contraption, 8, 40);
        scene.idle(10);
        step(scene, util, contraption, 7, 40);
        scene.idle(40);
        scene.world().setKineticSpeed(kinetics, 0);
        scene.idle(10);
        scene.markAsFinished();
    }
}
