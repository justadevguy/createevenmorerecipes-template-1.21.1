package com.more_recipes.even_more_recipes.kinetic.ponder.scenes;

import com.more_recipes.even_more_recipes.kinetic.KineticTier;
import com.more_recipes.even_more_recipes.kinetic.actors.SteelActors;
import com.simibubi.create.content.kinetics.saw.SawBlock;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllItems;
import com.simibubi.create.content.contraptions.actors.harvester.HarvesterBlockEntity;
import com.simibubi.create.content.kinetics.simpleRelays.encased.EncasedCogwheelBlock;
import com.simibubi.create.content.kinetics.simpleRelays.encased.EncasedShaftBlock;
import com.simibubi.create.foundation.ponder.CreateSceneBuilder;

import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.element.ElementLink;
import net.createmod.ponder.api.element.EntityElement;
import net.createmod.ponder.api.element.WorldSectionElement;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.api.scene.Selection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** Scenes of the steel tools and fittings: Bearing, Drill, Harvester, Plough and Casing. */
public class ActorScenes {

    public static void steelBearing(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("steel_bearing", "Spinning Contraptions with the Steel Mechanical Bearing");
        scene.configureBasePlate(0, 0, 5);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos createPos = util.grid().at(1, 2, 2);
        BlockPos steelPos = util.grid().at(3, 2, 2);
        Selection kinetics = util.select().fromTo(1, 1, 2, 3, 2, 2);

        scene.idle(5);
        scene.world().showSection(util.select().fromTo(1, 1, 2, 1, 2, 2), Direction.DOWN);
        scene.world().showSection(util.select().fromTo(3, 1, 2, 3, 2, 2), Direction.DOWN);
        scene.world().setKineticSpeed(kinetics, 16);
        scene.idle(10);
        ElementLink<WorldSectionElement> left =
            scene.world().showIndependentSection(util.select().fromTo(1, 3, 1, 1, 3, 3), Direction.DOWN);
        ElementLink<WorldSectionElement> right =
            scene.world().showIndependentSection(util.select().fromTo(3, 3, 1, 3, 3, 3), Direction.DOWN);
        scene.world().configureCenterOfRotation(left, util.vector().centerOf(createPos));
        scene.world().configureCenterOfRotation(right, util.vector().centerOf(steelPos));
        scene.idle(20);

        scene.overlay().showText(80)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.WHITE)
            .pointAt(util.vector().topOf(createPos))
            .text("Both bearings are fed the same 16 RPM. This is Create's Mechanical Bearing.");
        scene.idle(90);

        scene.world().rotateBearing(createPos, 90, 40);
        scene.world().rotateSection(left, 0, 90, 0, 40);
        scene.world().rotateBearing(steelPos, 180, 40);
        scene.world().rotateSection(right, 0, 180, 0, 40);
        scene.overlay().showText(80)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().topOf(steelPos))
            .text("The Steel Mechanical Bearing turns its contraption twice as fast for the same RPM.");
        scene.idle(45);

        scene.world().rotateBearing(createPos, 90, 40);
        scene.world().rotateSection(left, 0, 90, 0, 40);
        scene.world().rotateBearing(steelPos, 180, 40);
        scene.world().rotateSection(right, 0, 180, 0, 40);
        scene.idle(60);

        scene.overlay().showText(100)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(steelPos))
            .text("In every other way it works like Create's bearing: it attaches to the block in front of it, and Super Glue and chassis build the contraption. It takes twice the stress.");
        scene.idle(110);
        scene.markAsFinished();
    }

    public static void steelDrill(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("steel_drill", "Breaking Blocks with the Steel Drill");
        scene.configureBasePlate(0, 0, 5);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos createTarget = util.grid().at(2, 1, 1);
        BlockPos steelTarget = util.grid().at(2, 1, 3);
        BlockPos steelDrill = util.grid().at(3, 1, 3);
        Selection kinetics = util.select().fromTo(3, 1, 1, 4, 1, 3);

        scene.idle(5);
        scene.world().showSection(util.select().fromTo(3, 1, 1, 4, 1, 1), Direction.DOWN);
        scene.world().showSection(util.select().fromTo(3, 1, 3, 4, 1, 3), Direction.DOWN);
        scene.idle(10);
        scene.world().showSection(util.select().position(createTarget), Direction.DOWN);
        scene.world().showSection(util.select().position(steelTarget), Direction.DOWN);
        scene.idle(10);
        scene.world().setKineticSpeed(kinetics, 16);

        scene.overlay().showText(80)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(steelDrill))
            .text("Fed the same rotation, the Steel Drill breaks blocks 3 times as fast as the Mechanical Drill beside it.");
        for (int i = 0; i < 10; i++) {
            scene.idle(6);
            scene.world().incrementBlockBreakingProgress(steelTarget);
            if (i % 3 == 2)
                scene.world().incrementBlockBreakingProgress(createTarget);
        }
        scene.world().hideSection(util.select().position(steelTarget), Direction.UP);
        scene.world().createItemEntity(util.vector().centerOf(steelTarget), util.vector().of(0, .1f, 0),
            new ItemStack(Items.COBBLESTONE));
        scene.idle(30);
        scene.world().modifyEntities(ItemEntity.class, Entity::discard);

        scene.overlay().showText(90)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.SLOW)
            .pointAt(util.vector().topOf(createTarget))
            .text("The Mechanical Drill is still working on its first block. The Steel Drill costs twice the stress, in place or on a contraption.");
        scene.idle(100);

        scene.overlay().showControls(util.vector().topOf(steelDrill), Pointing.DOWN, 90).rightClick()
            .withItem(new ItemStack(Items.ENCHANTED_BOOK));
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().topOf(steelDrill))
            .text("Craft it together with an Enchanted Book of Fortune (up to III) or Silk Touch and the drill takes on that enchantment. A new book replaces the old one.");
        scene.idle(120);

        scene.overlay().showText(90)
            .placeNearTarget()
            .pointAt(util.vector().topOf(steelDrill))
            .text("Everything it breaks drops as if mined with an enchanted pickaxe. It keeps the enchantment when picked up, placed again or moved on a contraption.");
        scene.idle(100);
        scene.markAsFinished();
    }

    /** One step of a piston rig: the contraption moves a block west, and the pole it leaves behind appears. */
    private static void extend(CreateSceneBuilder scene, SceneBuildingUtil util, ElementLink<WorldSectionElement> contraption,
                               int poleX) {
        scene.world().moveSection(contraption, util.vector().of(-1, 0, 0), 20);
        scene.idle(20);
        ElementLink<WorldSectionElement> pole =
            scene.world().showIndependentSection(util.select().position(poleX, 1, 0), Direction.EAST);
        scene.world().moveSection(pole, util.vector().of(0, 0, 3), 0);
    }

    public static void steelHarvester(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("steel_harvester", "Harvesting 3-Wide Strips with the Steel Harvester");
        scene.configureBasePlate(0, 0, 7);
        scene.scaleSceneView(.8f);

        Selection crops = util.select().fromTo(0, 1, 2, 2, 1, 4);
        Selection kinetics = util.select().fromTo(6, 1, 3, 6, 1, 5);
        BlockPos harvester = util.grid().at(4, 1, 1);

        scene.world().showSection(util.select().layer(0), Direction.UP);
        scene.idle(5);
        scene.world().showSection(crops, Direction.UP);
        scene.world().showSection(kinetics, Direction.DOWN);
        scene.idle(10);
        ElementLink<WorldSectionElement> contraption =
            scene.world().showIndependentSection(util.select().fromTo(4, 1, 1, 5, 1, 1), Direction.DOWN);
        scene.world().moveSection(contraption, util.vector().of(0, 0, 2), 0);
        scene.idle(20);

        scene.overlay().showText(80)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(util.grid().at(4, 1, 3), Direction.NORTH))
            .text("A Mechanical Piston pushes a Steel Harvester across a field.");
        scene.idle(90);

        scene.overlay().showOutline(PonderPalette.GREEN, "strip", util.select().fromTo(3, 1, 2, 3, 1, 4), 90);
        scene.overlay().showText(90)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().blockSurface(util.grid().at(3, 1, 4), Direction.WEST))
            .text("Besides the block in front of it, it also works the two blocks beside that one: a 3-wide strip across its face and its movement.");
        scene.idle(100);

        scene.world().setKineticSpeed(kinetics, 16);
        scene.world().modifyBlockEntity(harvester, HarvesterBlockEntity.class, be -> be.setAnimatedSpeed(-150));
        for (int column = 2; column >= 0; column--) {
            extend(scene, util, contraption, 5 - (2 - column));
            scene.world().setBlocks(util.select().fromTo(column, 1, 2, column, 1, 4), Blocks.WHEAT.defaultBlockState(), true);
            for (int z = 2; z <= 4; z++)
                scene.world().createItemEntity(util.vector().centerOf(column, 1, z), util.vector().of(.1, .3, 0),
                    new ItemStack(Items.WHEAT));
            if (column == 2)
                scene.overlay().showText(80)
                    .attachKeyFrame()
                    .placeNearTarget()
                    .pointAt(util.vector().topOf(2, 0, 3))
                    .text("It harvests and replants every mature crop in the strip as it goes.");
        }
        scene.world().modifyBlockEntity(harvester, HarvesterBlockEntity.class, be -> be.setAnimatedSpeed(0));
        scene.world().setKineticSpeed(kinetics, 0);
        scene.idle(40);
        scene.world().modifyEntities(ItemEntity.class, Entity::discard);

        scene.overlay().showText(90)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(harvester, Direction.NORTH))
            .text("Two Steel Harvesters side by side never harvest the same block twice in one tick. They also work on bearings and any other contraption.");
        scene.idle(100);
        scene.markAsFinished();
    }

    public static void steelPlough(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("steel_plough", "Tilling 3-Wide Strips with the Steel Plough");
        scene.configureBasePlate(0, 0, 7);
        scene.scaleSceneView(.8f);

        Selection plants = util.select().fromTo(0, 1, 2, 2, 1, 4);
        Selection kinetics = util.select().fromTo(6, 1, 3, 6, 1, 5);

        scene.world().showSection(util.select().layer(0), Direction.UP);
        scene.idle(5);
        scene.world().showSection(plants, Direction.UP);
        scene.world().showSection(kinetics, Direction.DOWN);
        scene.idle(10);
        ElementLink<WorldSectionElement> contraption =
            scene.world().showIndependentSection(util.select().fromTo(4, 1, 1, 5, 1, 1), Direction.DOWN);
        scene.world().moveSection(contraption, util.vector().of(0, 0, 2), 0);
        scene.idle(20);

        scene.overlay().showText(80)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(util.grid().at(4, 1, 3), Direction.NORTH))
            .text("The Steel Plough rides a contraption like Create's Mechanical Plough, but it works a 3-wide strip.");
        scene.idle(90);

        scene.overlay().showOutline(PonderPalette.GREEN, "strip", util.select().fromTo(3, 1, 2, 3, 1, 4), 90);
        scene.overlay().showText(100)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().blockSurface(util.grid().at(3, 1, 4), Direction.WEST))
            .text("The block in front of it and the two beside it are cleared and the ground below is tilled into farmland.");
        scene.idle(110);

        scene.world().setKineticSpeed(kinetics, 16);
        for (int column = 2; column >= 0; column--) {
            extend(scene, util, contraption, 5 - (2 - column));
            scene.world().setBlocks(util.select().fromTo(column, 1, 2, column, 1, 4), Blocks.AIR.defaultBlockState(), true);
            scene.world().setBlocks(util.select().fromTo(column, 0, 2, column, 0, 4), Blocks.FARMLAND.defaultBlockState(), true);
            if (column == 2)
                scene.overlay().showText(100)
                    .attachKeyFrame()
                    .placeNearTarget()
                    .pointAt(util.vector().topOf(2, 0, 3))
                    .text("Plants beside the middle are cleared without stopping the contraption. Only the middle block stalls it, as with Create's Plough.");
        }
        scene.world().setKineticSpeed(kinetics, 0);
        scene.idle(60);
        scene.markAsFinished();
    }

    public static void steelCasing(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("steel_casing", "Encasing Shafts and Cogwheels in Steel");
        scene.configureBasePlate(0, 0, 5);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        Selection shaftLine = util.select().fromTo(0, 1, 0, 4, 1, 0);
        Selection shaftPos = util.select().position(2, 1, 0);
        Selection large1 = util.select().position(4, 1, 3);
        Selection small1 = util.select().fromTo(3, 1, 2, 3, 2, 2);
        Selection small2 = util.select().fromTo(2, 1, 2, 2, 2, 2);
        Selection large2 = util.select().fromTo(1, 1, 3, 1, 1, 4);
        ItemStack casing = new ItemStack(KineticTier.STEEL_CASING_ITEM.get());

        scene.world().setKineticSpeed(shaftLine, 32);
        scene.world().setKineticSpeed(small1, -32);
        scene.world().setKineticSpeed(small2, 32);
        scene.world().setKineticSpeed(large1, 16);
        scene.world().setKineticSpeed(large2, -16);

        scene.idle(5);
        scene.world().showSection(shaftLine, Direction.DOWN);
        scene.idle(20);

        scene.overlay().showControls(util.vector().topOf(2, 1, 0), Pointing.DOWN, 50).rightClick().withItem(casing);
        scene.idle(7);
        scene.world().setBlocks(shaftPos, KineticTier.STEEL_ENCASED_SHAFT.get().defaultBlockState()
            .setValue(EncasedShaftBlock.AXIS, Axis.X), true);
        scene.world().setKineticSpeed(shaftLine, 32);
        scene.idle(10);
        scene.overlay().showText(80)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(2, 1, 0))
            .text("Apply a Steel Casing to a Shaft to encase it, just as with an Andesite Casing. Its textures join up with neighbouring Steel Casings.");
        scene.idle(90);

        scene.world().showSection(large1, Direction.DOWN);
        scene.idle(5);
        scene.world().showSection(small1, Direction.DOWN);
        scene.world().showSection(small2, Direction.DOWN);
        scene.idle(5);
        scene.world().showSection(large2, Direction.EAST);
        scene.idle(25);

        scene.overlay().showControls(util.vector().topOf(3, 0, 2), Pointing.UP, 60).rightClick().withItem(casing);
        scene.idle(7);
        scene.world().setBlocks(util.select().position(3, 1, 2), KineticTier.STEEL_ENCASED_COGWHEEL.get().defaultBlockState()
            .setValue(EncasedCogwheelBlock.AXIS, Axis.Y)
            .setValue(EncasedCogwheelBlock.TOP_SHAFT, true), true);
        scene.world().setKineticSpeed(util.select().position(3, 1, 2), -32);
        scene.idle(15);

        scene.overlay().showControls(util.vector().topOf(1, 0, 3), Pointing.UP, 60).rightClick().withItem(casing);
        scene.idle(7);
        scene.world().setBlocks(util.select().position(1, 1, 3), KineticTier.STEEL_ENCASED_LARGE_COGWHEEL.get().defaultBlockState()
            .setValue(EncasedCogwheelBlock.AXIS, Axis.Y), true);
        scene.world().setKineticSpeed(util.select().position(1, 1, 3), -16);
        scene.idle(10);
        scene.overlay().showText(90)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(1, 1, 3))
            .text("The same goes for Cogwheels and Large Cogwheels. An encased cogwheel keeps meshing with its neighbours.");
        scene.idle(100);

        scene.overlay().showControls(util.vector().topOf(3, 1, 2).add(.25, 0, -.25), Pointing.RIGHT, 40).rightClick()
            .withItem(AllItems.WRENCH.asStack());
        scene.overlay().showText(90)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().topOf(3, 1, 2))
            .text("A Wrench takes the casing off again and returns the plain Shaft or Cogwheel.");
        scene.idle(100);
        scene.markAsFinished();
    }

    public static void steelSaw(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("steel_saw", "Felling and Cutting Faster with the Steel Saw");
        scene.configureBasePlate(0, 0, 5);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos createTarget = util.grid().at(2, 1, 1);
        BlockPos steelTarget = util.grid().at(2, 1, 3);
        BlockPos steelSaw = util.grid().at(3, 1, 3);
        Selection kinetics = util.select().fromTo(3, 1, 1, 4, 1, 3);

        scene.idle(5);
        scene.world().showSection(util.select().fromTo(3, 1, 1, 4, 1, 1), Direction.DOWN);
        scene.world().showSection(util.select().fromTo(3, 1, 3, 4, 1, 3), Direction.DOWN);
        scene.idle(10);
        scene.world().showSection(util.select().position(createTarget), Direction.DOWN);
        scene.world().showSection(util.select().position(steelTarget), Direction.DOWN);
        scene.idle(10);
        scene.world().setKineticSpeed(kinetics, 16);

        scene.overlay().showText(80)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(steelSaw))
            .text("Fed the same rotation, the Steel Saw breaks blocks and fells trees 3 times as fast as Create's Mechanical Saw beside it.");
        for (int i = 0; i < 10; i++) {
            scene.idle(6);
            scene.world().incrementBlockBreakingProgress(steelTarget);
            if (i % 3 == 2)
                scene.world().incrementBlockBreakingProgress(createTarget);
        }
        scene.world().hideSection(util.select().position(steelTarget), Direction.UP);
        scene.world().createItemEntity(util.vector().centerOf(steelTarget), util.vector().of(0, .1f, 0),
            new ItemStack(Items.OAK_LOG));
        scene.idle(30);
        scene.world().modifyEntities(ItemEntity.class, Entity::discard);

        scene.overlay().showText(90)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.SLOW)
            .pointAt(util.vector().topOf(createTarget))
            .text("Create's saw is still on its first log. The Steel Saw costs twice the stress.");
        scene.idle(100);

        scene.world().setKineticSpeed(kinetics, 0);
        scene.world().hideSection(util.select().fromTo(3, 1, 1, 4, 1, 1), Direction.UP);
        scene.world().hideSection(util.select().position(createTarget), Direction.UP);
        scene.idle(15);
        scene.world().setBlock(steelSaw, SteelActors.STEEL_SAW.get().defaultBlockState()
            .setValue(SawBlock.FACING, Direction.UP)
            .setValue(SawBlock.AXIS_ALONG_FIRST_COORDINATE, true), true);
        scene.world().setKineticSpeed(util.select().fromTo(3, 1, 3, 4, 1, 3), 16);
        scene.idle(10);
        scene.overlay().showText(100)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().topOf(steelSaw))
            .text("Facing up, the Steel Saw cuts items on belts and depots with Create's cutting recipes in half the time.");
        scene.idle(110);

        scene.overlay().showFilterSlotInput(util.vector().topOf(steelSaw), Direction.UP, 80);
        scene.overlay().showText(90)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().topOf(steelSaw))
            .text("It keeps Create's filter slot, so a filter still picks which recipe it cuts.");
        scene.idle(100);
        scene.markAsFinished();
    }
}
