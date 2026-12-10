package com.more_recipes.even_more_recipes.nature.ponder.scenes;

import com.simibubi.create.foundation.ponder.CreateSceneBuilder;

import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.api.scene.Selection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.BeehiveBlock;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;

/**
 * The Nature update's Ponder scenes. Numbers are copied by hand from {@code guide/systems/nature.md}: change them together.
 * Structures: {@code tools/ponder/nature.py}.
 */
public final class NatureScenes {

    private NatureScenes() {}

    /** Crop Harvester and Crop Planter (and the other area machines): reach, speed and what they do. */
    public static void cropMachines(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("nature/crop_machines", "Farming with the Crop Harvester and Crop Planter");
        scene.configureBasePlate(0, 0, 11);
        scene.scaleSceneView(.6f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos planterPos = util.grid().at(2, 1, 5);
        BlockPos harvesterPos = util.grid().at(8, 1, 5);
        Selection planter = util.select().position(planterPos);
        Selection harvester = util.select().position(harvesterPos);
        Selection planterKinetics = util.select().position(2, 0, 5).add(planter);
        Selection harvesterKinetics = util.select().position(8, 0, 5).add(harvester);
        Selection field = util.select().fromTo(4, 1, 3, 6, 2, 7);
        BlockPos[] crops = {util.grid().at(4, 2, 4), util.grid().at(5, 2, 5), util.grid().at(6, 2, 6), util.grid().at(5, 2, 4)};

        scene.idle(5);
        scene.world().showSection(field, Direction.DOWN);
        scene.idle(5);
        scene.world().showSection(harvester, Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(harvesterPos))
            .text("The Crop Harvester cuts every ripe crop around it. It is turned by a shaft from below, needs 4 su per RPM and does nothing below 8 RPM.");
        scene.idle(120);

        scene.world().setKineticSpeed(harvesterKinetics, 16);
        scene.effects().rotationSpeedIndicator(harvesterPos);
        scene.overlay().chaseBoundingBoxOutline(PonderPalette.GREEN, "reach", new AABB(3, 1, 3, 14, 3, 8), 120);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(harvesterPos))
            .text("Its reach is 2 blocks plus 1 more for every 32 RPM, up to 5 blocks (an 11 by 11 area), over its own layer and the two below.");
        scene.idle(60);
        for (BlockPos pos : crops)
            scene.world().modifyBlock(pos, state -> state.setValue(BlockStateProperties.AGE_7, 0), false);
        scene.idle(60);

        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(util.grid().at(5, 2, 5)))
            .text("It cuts 4 crops every 2 seconds, replants each one for one of its own seeds, and keeps the drops in a buffer that funnels, chutes and arms empty. A full buffer stops it.");
        scene.idle(130);

        scene.world().showSection(planter, Direction.DOWN);
        scene.idle(10);
        scene.world().setKineticSpeed(planterKinetics, 16);
        scene.effects().rotationSpeedIndicator(planterPos);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(planterPos))
            .text("The Crop Planter does the opposite: seeds put in by funnels or arms are planted on every free spot of its area, and Dirt, Grass and Loam are tilled to farmland first.");
        scene.idle(130);

        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(planterPos))
            .text("The Compressed versions work 8 times as fast and reach 7 blocks, for 8 times the stress. The Tree Planter, Cane Cutter and Fertilizer Spreader work the same way, and a Fertile pack from the Maintenance family makes any of them do up to twice the jobs.");
        scene.idle(140);
    }

    /** Seed Sorter and Cross-breeder: vigor. */
    public static void genetics(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("nature/genetics", "Breeding Better Seeds");
        scene.configureBasePlate(0, 0, 9);
        scene.scaleSceneView(.7f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos sorterPos = util.grid().at(2, 1, 4);
        BlockPos breederPos = util.grid().at(6, 1, 4);
        Selection sorter = util.select().position(sorterPos);
        Selection breeder = util.select().position(breederPos);
        Selection sorterKinetics = util.select().position(2, 0, 4).add(sorter);
        Selection breederKinetics = util.select().position(6, 0, 4).add(breeder);

        scene.idle(5);
        scene.world().showSection(sorter, Direction.DOWN);
        scene.idle(10);
        scene.world().setKineticSpeed(sorterKinetics, 16);
        scene.effects().rotationSpeedIndicator(sorterPos);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(sorterPos))
            .text("Seeds can carry vigor, from 1 to 5. The Seed Sorter goes through a pile of seeds and gives each plain one a 10%% chance to come out as a vigor 1 seed. Every seed comes out again, so the count never changes.");
        scene.idle(140);

        scene.world().showSection(breeder, Direction.DOWN);
        scene.idle(10);
        scene.world().setKineticSpeed(breederKinetics, 16);
        scene.effects().rotationSpeedIndicator(breederPos);
        scene.overlay().showText(140)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(breederPos))
            .text("The Cross-breeder takes a pair of the same seed and makes two children with the better parent's vigor: a 25%% chance of one more, a 10%% chance of one less, up to vigor 3.");
        scene.idle(150);

        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(breederPos))
            .text("A Royal Jelly in its third slot is used up to make the odds 60%% for one more, with no loss and no limit below vigor 5.");
        scene.idle(140);

        scene.overlay().showText(140)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(breederPos))
            .text("A Crop Planter remembers the vigor of the seed it plants, and a Crop Harvester gives 25%% more of every drop for each point. Crops cut by hand give nothing extra.");
        scene.idle(150);
    }

    /** Sawmill. */
    public static void sawmill(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("nature/sawmill", "Sawing Logs");
        scene.configureBasePlate(0, 0, 5);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos sawPos = util.grid().at(2, 1, 2);
        Selection saw = util.select().position(sawPos);
        Selection kinetics = util.select().position(2, 0, 2).add(saw);

        scene.idle(5);
        scene.world().showSection(saw, Direction.DOWN);
        scene.idle(10);
        scene.world().setKineticSpeed(kinetics, 16);
        scene.effects().rotationSpeedIndicator(sawPos);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(sawPos))
            .text("The Sawmill saws logs, stems and wood into 6 planks and Sawdust. Logs leave 2 Sawdust, stripped ones 1, and a bamboo block makes 4 planks.");
        scene.idle(130);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(sawPos))
            .text("Sawdust mixes with water into Wood Pulp, which is pressed into Paper or heated with Glycerin into Bioplastic. 8 Sawdust and Plant Oil also press into Particle Board.");
        scene.idle(130);
    }

    /** Apiary and the animal machines. */
    public static void animals(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("nature/animals", "Bees and Animal Machines");
        scene.configureBasePlate(0, 0, 9);
        scene.scaleSceneView(.7f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos apiaryPos = util.grid().at(4, 1, 4);
        BlockPos hivePos = util.grid().at(7, 1, 4);
        Selection apiary = util.select().position(apiaryPos);
        Selection hive = util.select().position(hivePos);
        Selection kinetics = util.select().position(4, 0, 4).add(apiary);

        scene.idle(5);
        scene.world().showSection(apiary, Direction.DOWN);
        scene.world().showSection(hive, Direction.DOWN);
        scene.idle(10);
        scene.world().setKineticSpeed(kinetics, 16);
        scene.effects().rotationSpeedIndicator(apiaryPos);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(apiaryPos))
            .text("The Apiary feeds the bees of every Beehive and Bee Nest in reach. Each Sugar lifts the honey level of one hive that has bees inside by one, and one feeding in eight leaves a Royal Jelly.");
        scene.idle(60);
        scene.world().modifyBlock(hivePos, state -> state.setValue(BeehiveBlock.HONEY_LEVEL, 3), false);
        scene.idle(80);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(hivePos))
            .text("The Honey Extractor and Deployers still harvest the honey. The Animal Breeder, Milker, Shearer and Egg Collector work on animals in the same way, within reach of the machine.");
        scene.idle(140);
        scene.overlay().showText(140)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(apiaryPos))
            .text("The Breeder puts pairs in love with feed from its store, and stops once 12 of a species are in reach. The Milker fills a pipeable milk tank, the Shearer and Egg Collector fill a buffer.");
        scene.idle(150);
    }
}
