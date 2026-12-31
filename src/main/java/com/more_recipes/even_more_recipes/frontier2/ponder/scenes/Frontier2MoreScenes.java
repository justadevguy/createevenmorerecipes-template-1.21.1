package com.more_recipes.even_more_recipes.frontier2.ponder.scenes;

import static com.more_recipes.even_more_recipes.frontier2.ponder.scenes.Frontier2SceneKit.clearItems;
import static com.more_recipes.even_more_recipes.frontier2.ponder.scenes.Frontier2SceneKit.input;
import static com.more_recipes.even_more_recipes.frontier2.ponder.scenes.Frontier2SceneKit.machineState;
import static com.more_recipes.even_more_recipes.frontier2.ponder.scenes.Frontier2SceneKit.output;
import static com.more_recipes.even_more_recipes.frontier2.ponder.scenes.Frontier2SceneKit.running;
import static com.more_recipes.even_more_recipes.fluids3.ponder.scenes.Fluids3SceneKit.fluid;
import static com.more_recipes.even_more_recipes.fluids3.ponder.scenes.Fluids3SceneKit.item;

import com.more_recipes.even_more_recipes.frontier2.mining.SafetyLampBlock;
import com.more_recipes.even_more_recipes.frontier2.mining.SafetyLampBlockEntity;
import com.more_recipes.even_more_recipes.frontier2.wood.WoodenBarrelBlockEntity;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity.State;
import com.simibubi.create.foundation.ponder.CreateSceneBuilder;

import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.api.scene.Selection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;

/**
 * The Frontier Workshop Ponder scenes of woodworks and masonry, mining and the tier twins (fibre, cloth, leather and gear are in
 * {@link Frontier2Scenes}). Numbers are copied by hand from {@code guide/systems/frontier-workshop.md} ("Chat 1 to 6 as built")
 * and the recipe JSON under {@code recipe/<type>/frontier2/}: change them together. Structures: {@code tools/ponder/frontier2.py}.
 * {@code %} in scene text is {@code %%} in the source.
 */
public final class Frontier2MoreScenes {

    private Frontier2MoreScenes() {}

    // ---- Wood Chipper, Planer, Plywood -------------------------------------------------------------------------------

    public static void chipperPlaner(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("frontier2/chipper_planer", "Wood Chips, Veneer and Plywood");
        scene.configureBasePlate(0, 0, 11);
        scene.scaleSceneView(.6f);
        scene.showBasePlate();

        BlockPos chipperPos = util.grid().at(2, 1, 3);
        BlockPos planerPos = util.grid().at(8, 1, 3);
        Selection chipperKinetics = util.select().fromTo(2, 0, 3, 2, 1, 3);
        Selection planerKinetics = util.select().fromTo(8, 0, 3, 8, 1, 3);

        scene.idle(5);
        scene.world().showSection(chipperKinetics, Direction.DOWN);
        scene.idle(10);
        scene.world().setKineticSpeed(chipperKinetics, 16);
        scene.effects().rotationSpeedIndicator(chipperPos);
        input(scene, chipperPos, 0, item("minecraft:oak_log", 1));
        running(scene, chipperPos, 80, 40);
        scene.overlay().showText(190)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(chipperPos))
            .text("The Wood Chipper, 6 su per RPM, chops a log into 6 Wood Chips in 80 ticks, a plank into 2 in 40, leaves into 1 in 30 and 4 Sticks into 1 in 40.");
        scene.idle(90);
        clearItems(scene, chipperPos);
        output(scene, chipperPos, 0, item("wood_chips", 6));
        machineState(scene, chipperPos, State.IDLE);
        scene.effects().indicateSuccess(chipperPos);
        scene.idle(100);

        scene.overlay().showText(210)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.OUTPUT)
            .pointAt(util.vector().topOf(chipperPos))
            .text("Chips feed a Composter Drum, a Mixer (4 Chips and 250 mB Water make 2 Wood Pulp) and the Coke Oven: 6 Chips compact into a Chip Briquette, which coking turns into Charcoal and 150 mB Creosote in 300 ticks.");
        scene.idle(220);

        scene.world().showSection(planerKinetics, Direction.DOWN);
        scene.idle(10);
        scene.world().setKineticSpeed(planerKinetics, 16);
        scene.effects().rotationSpeedIndicator(planerPos);
        input(scene, planerPos, 0, item("minecraft:oak_planks", 1));
        running(scene, planerPos, 60, 30);
        scene.overlay().showText(170)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(planerPos))
            .text("The Planer, 4 su per RPM, shaves a plank into 4 Veneer and 1 Wood Chip in 60 ticks.");
        scene.idle(80);
        clearItems(scene, planerPos);
        output(scene, planerPos, 0, item("veneer", 4));
        output(scene, planerPos, 1, item("wood_chips", 1));
        machineState(scene, planerPos, State.IDLE);
        scene.effects().indicateSuccess(planerPos);
        scene.idle(80);

        scene.overlay().showControls(util.vector().topOf(planerPos), Pointing.DOWN, 40)
            .rightClick().withItem(item("hide_glue_bucket", 1));
        scene.overlay().showText(210)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().topOf(planerPos))
            .text("A Spout puts 25 mB of Hide Glue on a Veneer to make Glued Veneer. 4 Glued Veneer craft 3 Plywood Sheets and 4 Sheets craft 2 Plywood blocks, which also come as stairs and slabs.");
        scene.idle(220);
        scene.markAsFinished();
    }

    // ---- Cooper's Bench, Wooden Barrel, Stone Dresser ----------------------------------------------------------------

    public static void cooperDresser(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("frontier2/cooper_dresser", "Barrels and Ashlar");
        scene.configureBasePlate(0, 0, 13);
        scene.scaleSceneView(.55f);
        scene.showBasePlate();

        BlockPos cooperPos = util.grid().at(2, 1, 3);
        BlockPos barrelPos = util.grid().at(5, 1, 3);
        BlockPos dresserPos = util.grid().at(9, 1, 3);
        Selection cooperKinetics = util.select().fromTo(2, 0, 3, 2, 1, 3);
        Selection barrel = util.select().position(barrelPos);
        Selection dresserKinetics = util.select().fromTo(9, 0, 3, 9, 1, 3);

        scene.idle(5);
        scene.world().showSection(cooperKinetics, Direction.DOWN);
        scene.idle(10);
        scene.world().setKineticSpeed(cooperKinetics, 16);
        scene.effects().rotationSpeedIndicator(cooperPos);
        input(scene, cooperPos, 0, item("minecraft:oak_planks", 1));
        running(scene, cooperPos, 60, 30);
        scene.overlay().showText(170)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(cooperPos))
            .text("The Cooper's Bench, 4 su per RPM, splits a plank into 2 Barrel Staves in 60 ticks and forges 3 Iron Nuggets into an Iron Hoop in 60.");
        scene.idle(80);
        clearItems(scene, cooperPos);
        input(scene, cooperPos, 0, item("barrel_stave", 6));
        input(scene, cooperPos, 1, item("iron_hoop", 2));
        running(scene, cooperPos, 140, 70);
        scene.overlay().showText(170)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.OUTPUT)
            .pointAt(util.vector().topOf(cooperPos))
            .text("6 Staves and 2 Hoops make a Wooden Barrel in 140 ticks.");
        scene.idle(80);
        clearItems(scene, cooperPos);
        output(scene, cooperPos, 0, item("wooden_barrel", 1));
        machineState(scene, cooperPos, State.IDLE);
        scene.effects().indicateSuccess(cooperPos);
        scene.idle(70);

        scene.world().showSection(barrel, Direction.DOWN);
        scene.idle(10);
        scene.world().modifyBlockEntity(barrelPos, WoodenBarrelBlockEntity.class, be -> be.tank().setFluid(fluid("minecraft:water", 3000)));
        scene.overlay().showControls(util.vector().topOf(barrelPos), Pointing.DOWN, 40)
            .rightClick().withItem(item("minecraft:water_bucket", 1));
        scene.overlay().showText(220)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().topOf(barrelPos))
            .text("The Wooden Barrel holds 4,000 mB and keeps its content when picked up. Pipes, Spouts and Drains fill it, a Comparator and a Display Link read it. It refuses gases and any fluid hotter than 450 K: Water is 300 K, Lava 1,300 K.");
        scene.idle(230);

        scene.world().showSection(dresserKinetics, Direction.DOWN);
        scene.idle(10);
        scene.world().setKineticSpeed(dresserKinetics, 16);
        scene.effects().rotationSpeedIndicator(dresserPos);
        input(scene, dresserPos, 0, item("minecraft:stone", 1));
        running(scene, dresserPos, 60, 30);
        scene.overlay().showText(190)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(dresserPos))
            .text("The Stone Dresser, 6 su per RPM, cuts Stone into Ashlar in 60 ticks and any Cobblestone into Ashlar in 100. A second pass turns Ashlar into Ashlar Bricks in 60.");
        scene.idle(90);
        clearItems(scene, dresserPos);
        output(scene, dresserPos, 0, item("ashlar", 1));
        machineState(scene, dresserPos, State.IDLE);
        scene.effects().indicateSuccess(dresserPos);
        scene.idle(100);
        scene.markAsFinished();
    }

    // ---- Mine Timber, Safety Lamp, Miner's Headlamp, Ore Sounder ------------------------------------------------------

    public static void mineLamps(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("frontier2/mine_lamps", "Lamps, Timber and the Ore Sounder");
        scene.configureBasePlate(0, 0, 11);
        scene.scaleSceneView(.6f);
        scene.showBasePlate();

        BlockPos lampPos = util.grid().at(5, 1, 3);
        Selection wall = util.select().fromTo(1, 1, 5, 9, 3, 5);
        Selection timber = util.select().fromTo(2, 1, 3, 8, 4, 3).substract(util.select().position(lampPos));
        Selection lamp = util.select().position(lampPos);

        scene.idle(5);
        scene.world().showSection(wall, Direction.DOWN);
        scene.idle(10);
        scene.world().showSection(timber, Direction.DOWN);
        scene.idle(15);
        scene.overlay().showText(180)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(util.grid().at(2, 3, 3)))
            .text("Mine Timber and Mine Timber Beam shore up a tunnel. 2 logs craft 4 Timber, Timber and an Iron Nugget craft 2 Beams, and Planking, Cribbing and Braces complete the set. They burn slowly.");
        scene.idle(190);

        scene.world().showSection(lamp, Direction.DOWN);
        scene.idle(10);
        scene.world().modifyBlockEntity(lampPos, SafetyLampBlockEntity.class, be -> be.tank().setFluid(fluid("lamp_oil", 1000)));
        scene.world().modifyBlock(lampPos, state -> state.setValue(SafetyLampBlock.LIT, true), false);
        scene.overlay().showControls(util.vector().topOf(lampPos), Pointing.DOWN, 40)
            .rightClick().withItem(item("lamp_oil_bucket", 1));
        scene.overlay().showText(200)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.OUTPUT)
            .pointAt(util.vector().topOf(lampPos))
            .text("The Safety Lamp takes Lamp Oil only, 1,000 mB from a bucket, a Spout or a pipe. It shines at light 15 while it holds oil and burns 1 mB every 12 ticks, so a bucket lasts 10 minutes. A Comparator reads the oil level and the oil stays in the item when it is picked up.");
        scene.idle(210);

        scene.overlay().showControls(util.vector().topOf(lampPos), Pointing.DOWN, 40)
            .rightClick().withItem(item("miners_headlamp", 1));
        scene.overlay().showText(210)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(lampPos))
            .text("The Miner's Headlamp is a Hardened Leather helmet with a 2,000 mB tank of Lamp Oil. Worn, it burns 2 mB a second and refreshes Night Vision whenever the light at your head is under 8, so it burns nothing in daylight or beside a lamp. It gives no dynamic light, and a Lamp Oil bucket right click tops it up.");
        scene.idle(220);

        scene.overlay().showControls(util.vector().topOf(util.grid().at(5, 1, 4)), Pointing.DOWN, 40)
            .rightClick().withItem(item("ore_sounder", 1));
        scene.overlay().showText(230)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().topOf(util.grid().at(5, 3, 5)))
            .text("A right click with the Ore Sounder counts the ore blocks in a cube 8 blocks around you, never loading a chunk, and shows how rich it is (none, faint 1 to 3, thin 4 to 12, rich 13 to 30, loud above that) and the direction they lie in. It has a 5 second cooldown, 64 uses and gives no items.");
        scene.idle(240);
        scene.markAsFinished();
    }

    // ---- Black Powder and the Quarry Charge ----------------------------------------------------------------------------

    public static void quarryCharge(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("frontier2/quarry_charge", "Black Powder and the Quarry Charge");
        scene.configureBasePlate(0, 0, 11);
        scene.scaleSceneView(.6f);
        scene.showBasePlate();

        BlockPos chargePos = util.grid().at(2, 2, 3);
        Selection rock = util.select().fromTo(3, 1, 1, 9, 3, 5);
        Selection shaft = util.select().fromTo(3, 1, 2, 8, 3, 4);
        Selection charge = util.select().fromTo(2, 1, 3, 2, 2, 3);

        scene.idle(5);
        scene.world().showSection(rock, Direction.DOWN);
        scene.idle(15);
        scene.overlay().showControls(util.vector().topOf(util.grid().at(5, 3, 3)), Pointing.DOWN, 40)
            .rightClick().withItem(item("mortar_and_pestle", 1));
        scene.overlay().showText(190)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(util.grid().at(5, 3, 3)))
            .text("Black Powder is crafted from a Mortar and Pestle, Sulfur, Charcoal and Bone Meal into 2 Powder, and the Mortar is kept. It has one use: the Quarry Charge.");
        scene.idle(200);

        scene.world().showSection(charge, Direction.EAST);
        scene.idle(15);
        scene.overlay().showControls(util.vector().blockSurface(chargePos, Direction.WEST), Pointing.RIGHT, 40)
            .rightClick().withItem(item("black_powder", 4));
        scene.overlay().showText(210)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().topOf(chargePos))
            .text("4 Black Powder, 4 Paper and a Blasting Keg craft a Quarry Charge, a keg with a direction: it is placed pointing into the block you click. It lights like a keg, with Flint and Steel, a Fire Charge, a Fuse Cord or redstone.");
        scene.idle(220);

        scene.overlay().showControls(util.vector().blockSurface(chargePos, Direction.WEST), Pointing.RIGHT, 40)
            .rightClick().withItem(item("minecraft:flint_and_steel", 1));
        scene.idle(50);
        scene.world().setBlock(chargePos, Blocks.AIR.defaultBlockState(), true);
        scene.world().setBlocks(shaft, Blocks.AIR.defaultBlockState(), true);
        scene.effects().indicateSuccess(util.grid().at(6, 2, 3));
        scene.overlay().showText(240)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.OUTPUT)
            .pointAt(util.vector().topOf(util.grid().at(6, 3, 3)))
            .text("It bores a 3 by 3 shaft 6 blocks deep. Plain blocks up to hardness 5 break with their plain drops, no Fortune and nothing multiplied: stone, deepslate and their ores. Obsidian, block entities and fluids stay, and anything living within 3.5 blocks takes 6 damage.");
        scene.idle(250);
        scene.markAsFinished();
    }

    // ---- Calloy, Compressed and Supercompressed twins --------------------------------------------------------------------

    public static void tierTwins(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("frontier2/tier_twins", "Calloy and Compressed Twins");
        scene.configureBasePlate(0, 0, 19);
        scene.scaleSceneView(.45f);
        scene.showBasePlate();

        BlockPos plainPos = util.grid().at(2, 1, 3);
        BlockPos calloyPos = util.grid().at(7, 1, 3);
        BlockPos compressedPos = util.grid().at(12, 1, 3);
        BlockPos superPos = util.grid().at(17, 1, 3);
        Selection plainKinetics = util.select().fromTo(2, 0, 3, 2, 1, 3);
        Selection calloyKinetics = util.select().fromTo(7, 0, 3, 7, 1, 3);
        Selection compressedKinetics = util.select().fromTo(12, 0, 3, 12, 1, 3);
        Selection superKinetics = util.select().fromTo(17, 0, 3, 17, 1, 3);

        scene.idle(5);
        scene.world().showSection(plainKinetics, Direction.DOWN);
        scene.idle(10);
        scene.world().setKineticSpeed(plainKinetics, 16);
        scene.effects().rotationSpeedIndicator(plainPos);
        input(scene, plainPos, 0, item("linen_thread", 2));
        running(scene, plainPos, 40, 20);
        scene.overlay().showText(150)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(plainPos))
            .text("Most Workshop machines of this update have twins that run the same recipes faster. Here a Mechanical Loom and its three twins stand side by side.");
        scene.idle(160);

        scene.world().showSection(calloyKinetics, Direction.DOWN);
        scene.idle(10);
        scene.world().setKineticSpeed(calloyKinetics, 16);
        scene.effects().rotationSpeedIndicator(calloyPos);
        input(scene, calloyPos, 0, item("linen_thread", 8));
        running(scene, calloyPos, 40, 20);
        scene.overlay().showText(220)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.SLOW)
            .pointAt(util.vector().topOf(calloyPos))
            .text("The Calloy twin of the Seed Oil Press, Mechanical Loom, Honey Extractor and Composter Drum works at 1.5 times the speed for 2 times the stress, with 1.5 times the output slots, twice the tank size and up to 4 runs a cycle. It is the machine plus a Calloy Mechanism, 4 Calloy plates and a Calloy Casing.");
        scene.idle(230);

        scene.world().showSection(compressedKinetics, Direction.DOWN);
        scene.idle(10);
        scene.world().setKineticSpeed(compressedKinetics, 16);
        scene.effects().rotationSpeedIndicator(compressedPos);
        input(scene, compressedPos, 0, item("linen_thread", 32));
        running(scene, compressedPos, 40, 20);
        scene.overlay().showText(220)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().topOf(compressedPos))
            .text("The Compressed twin of the Loom, Honey Extractor, Tanning Vat, Retting Tank, Spinning Wheel, Rope Walk, Cobbler's Bench, Fletcher's Bench, Wood Chipper, Planer, Cooper's Bench and Stone Dresser runs at twice the speed, up to 16 runs a cycle, twice the output slots and 8 times the tanks, for 8 times the stress. It needs a Thermal Mechanism, 4 Bronze Sheet Blocks, 2 Bronze Gears and 2 Bronze Rivets.");
        scene.idle(230);

        scene.world().showSection(superKinetics, Direction.DOWN);
        scene.idle(10);
        scene.world().setKineticSpeed(superKinetics, 16);
        scene.effects().rotationSpeedIndicator(superPos);
        input(scene, superPos, 0, item("linen_thread", 64));
        running(scene, superPos, 40, 20);
        scene.overlay().showText(200)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().topOf(superPos))
            .text("The Supercompressed twin of each Compressed one adds 1.5 times the speed again, twice the slots and runs and 4 times the tanks, for 4 times the stress. It is the Compressed machine made with Titanium.");
        scene.idle(210);
        scene.markAsFinished();
    }
}
