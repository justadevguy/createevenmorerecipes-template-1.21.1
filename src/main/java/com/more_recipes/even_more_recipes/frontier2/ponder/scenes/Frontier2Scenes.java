package com.more_recipes.even_more_recipes.frontier2.ponder.scenes;

import static com.more_recipes.even_more_recipes.frontier2.ponder.scenes.Frontier2SceneKit.clearItems;
import static com.more_recipes.even_more_recipes.frontier2.ponder.scenes.Frontier2SceneKit.input;
import static com.more_recipes.even_more_recipes.frontier2.ponder.scenes.Frontier2SceneKit.inputFluid;
import static com.more_recipes.even_more_recipes.frontier2.ponder.scenes.Frontier2SceneKit.machineState;
import static com.more_recipes.even_more_recipes.frontier2.ponder.scenes.Frontier2SceneKit.output;
import static com.more_recipes.even_more_recipes.frontier2.ponder.scenes.Frontier2SceneKit.outputFluid;
import static com.more_recipes.even_more_recipes.frontier2.ponder.scenes.Frontier2SceneKit.running;
import static com.more_recipes.even_more_recipes.fluids3.ponder.scenes.Fluids3SceneKit.fluid;
import static com.more_recipes.even_more_recipes.fluids3.ponder.scenes.Fluids3SceneKit.item;
import static com.more_recipes.even_more_recipes.fluids3.ponder.scenes.Fluids3SceneKit.tank;

import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity.State;
import com.simibubi.create.foundation.ponder.CreateSceneBuilder;

import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.api.scene.Selection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

/**
 * The Frontier Workshop Ponder scenes of fibre, cloth and rope, leather and gear. Woodworks, masonry, mining and the tier twins
 * are in {@link Frontier2MoreScenes}. Numbers are copied by hand from {@code guide/systems/frontier-workshop.md} ("Chat 1 to 6 as
 * built") and the recipe JSON under {@code recipe/<type>/frontier2/}: change them together. Structures:
 * {@code tools/ponder/frontier2.py}. {@code %} in scene text is {@code %%} in the source.
 */
public final class Frontier2Scenes {

    private Frontier2Scenes() {}

    // ---- Flax, Hemp, Retting Tank, Spinning Wheel --------------------------------------------------------------------

    public static void fibreLine(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("frontier2/fibre_line", "Flax, Hemp, Retting and Spinning");
        scene.configureBasePlate(0, 0, 13);
        scene.scaleSceneView(.55f);
        scene.showBasePlate();

        BlockPos rettingPos = util.grid().at(2, 1, 5);
        BlockPos waterPos = util.grid().at(4, 1, 5);
        BlockPos wheelPos = util.grid().at(9, 1, 5);
        Selection field = util.select().fromTo(1, 1, 1, 4, 2, 2);
        Selection rettingKinetics = util.select().fromTo(2, 0, 5, 2, 1, 5);
        Selection rettingRig = util.select().fromTo(3, 1, 5, 4, 1, 5);
        Selection wheelKinetics = util.select().fromTo(9, 0, 5, 9, 1, 5);

        scene.idle(5);
        scene.world().showSection(field, Direction.DOWN);
        scene.idle(15);
        scene.overlay().showText(170)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().topOf(util.grid().at(2, 2, 1)))
            .text("Flax Seeds and Hemp Seeds plant on farmland like wheat, in four stages; Hemp grows at half the speed. A ripe plant drops 2 to 3 Flax or Hemp and 1 to 2 seeds, an unripe one only a single seed.");
        scene.idle(180);

        scene.overlay().showControls(util.vector().topOf(util.grid().at(3, 1, 2)), Pointing.DOWN, 40)
            .rightClick().withItem(item("hemp_seeds", 1));
        scene.idle(10);
        scene.overlay().showText(170)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(util.grid().at(3, 2, 1)))
            .text("Breaking grass or a fern has a 4%% chance to drop a seed, farmers sell Flax Seeds at level 1 and Hemp Seeds at level 2. A Seed Oil Press squeezes a Flax Seed into 60 mB of Linseed Oil.");
        scene.idle(180);

        scene.world().showSection(rettingKinetics, Direction.DOWN);
        scene.idle(5);
        scene.world().showSection(rettingRig, Direction.WEST);
        scene.idle(10);
        tank(scene, waterPos, fluid("minecraft:water", 4000));
        inputFluid(scene, rettingPos, fluid("minecraft:water", 2000));
        input(scene, rettingPos, 0, item("flax", 4));
        scene.world().setKineticSpeed(rettingKinetics, 16);
        scene.effects().rotationSpeedIndicator(rettingPos);
        running(scene, rettingPos, 400, 200);
        scene.overlay().showText(190)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(rettingPos))
            .text("The Retting Tank turns on a shaft from below, 4 su per RPM, and has a 4,000 mB input tank. 4 Flax or 4 Hemp and 500 mB Water ret into 4 Retted Flax or Retted Hemp and 100 mB Retting Liquor in 400 ticks at 16 RPM.");
        scene.idle(200);
        clearItems(scene, rettingPos);
        output(scene, rettingPos, 0, item("retted_flax", 4));
        inputFluid(scene, rettingPos, fluid("minecraft:water", 1500));
        outputFluid(scene, rettingPos, fluid("retting_liquor", 100));
        machineState(scene, rettingPos, State.IDLE);
        scene.effects().indicateSuccess(rettingPos);
        scene.overlay().showText(170)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.OUTPUT)
            .pointAt(util.vector().topOf(rettingPos))
            .text("The Retting Liquor collects in a 2,000 mB output tank. A heated Sewage Digester turns 1,000 mB of it into 200 mB Biogas and 350 mB Digestate.");
        scene.idle(180);

        scene.world().showSection(wheelKinetics, Direction.DOWN);
        scene.idle(10);
        scene.world().setKineticSpeed(wheelKinetics, 16);
        scene.effects().rotationSpeedIndicator(wheelPos);
        input(scene, wheelPos, 0, item("retted_flax", 2));
        running(scene, wheelPos, 80, 40);
        scene.overlay().showText(190)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(wheelPos))
            .text("The Spinning Wheel, 4 su per RPM, spins 2 Retted Flax into 3 Linen Thread and 2 Retted Hemp into 3 Hemp Twine in 80 ticks, and any 1 Wool into 2 Wool Yarn in 60.");
        scene.idle(120);
        clearItems(scene, wheelPos);
        output(scene, wheelPos, 0, item("linen_thread", 3));
        machineState(scene, wheelPos, State.IDLE);
        scene.effects().indicateSuccess(wheelPos);
        scene.idle(60);
        scene.markAsFinished();
    }

    // ---- Mechanical Loom cloths, Rope Walk, Rope Ladder --------------------------------------------------------------

    public static void clothRope(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("frontier2/cloth_rope", "Cloth, Sailcloth and Rope");
        scene.configureBasePlate(0, 0, 15);
        scene.scaleSceneView(.5f);
        scene.showBasePlate();

        BlockPos loomPos = util.grid().at(2, 1, 3);
        BlockPos oilPos = util.grid().at(4, 1, 3);
        BlockPos ropePos = util.grid().at(10, 1, 3);
        BlockPos pitchPos = util.grid().at(12, 1, 3);
        Selection loomKinetics = util.select().fromTo(2, 0, 3, 2, 1, 3);
        Selection loomRig = util.select().fromTo(3, 1, 3, 4, 1, 3);
        Selection ropeKinetics = util.select().fromTo(10, 0, 3, 10, 1, 3);
        Selection ropeRig = util.select().fromTo(11, 1, 3, 12, 1, 3);
        Selection ladder = util.select().fromTo(7, 1, 3, 7, 3, 4);

        scene.idle(5);
        scene.world().showSection(loomKinetics, Direction.DOWN);
        scene.idle(10);
        scene.world().setKineticSpeed(loomKinetics, 16);
        scene.effects().rotationSpeedIndicator(loomPos);
        input(scene, loomPos, 0, item("linen_thread", 2));
        running(scene, loomPos, 40, 20);
        scene.overlay().showText(190)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(loomPos))
            .text("The Mechanical Loom weaves 2 Linen Thread into Linen Cloth and 2 Hemp Twine into Hemp Cloth in 40 ticks, and 3 Wool Yarn into Wool Cloth in 50. 3 Linen Thread weave a Canvas.");
        scene.idle(100);
        clearItems(scene, loomPos);
        output(scene, loomPos, 0, item("linen_cloth", 1));
        machineState(scene, loomPos, State.IDLE);
        scene.effects().indicateSuccess(loomPos);
        scene.idle(90);

        scene.world().showSection(loomRig, Direction.WEST);
        scene.idle(10);
        tank(scene, oilPos, fluid("linseed_oil", 4000));
        clearItems(scene, loomPos);
        inputFluid(scene, loomPos, fluid("linseed_oil", 400));
        input(scene, loomPos, 0, item("hemp_cloth", 2));
        running(scene, loomPos, 80, 40);
        scene.overlay().showText(180)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.OUTPUT)
            .pointAt(util.vector().topOf(oilPos))
            .text("2 Hemp Cloth and 100 mB Linseed Oil from a pipe weave a Sailcloth in 80 ticks.");
        scene.idle(100);
        clearItems(scene, loomPos);
        output(scene, loomPos, 0, item("sailcloth", 1));
        inputFluid(scene, loomPos, fluid("linseed_oil", 300));
        machineState(scene, loomPos, State.IDLE);
        scene.effects().indicateSuccess(loomPos);
        scene.idle(90);

        scene.world().showSection(ropeKinetics, Direction.DOWN);
        scene.idle(10);
        scene.world().setKineticSpeed(ropeKinetics, 16);
        scene.effects().rotationSpeedIndicator(ropePos);
        input(scene, ropePos, 0, item("hemp_twine", 3));
        running(scene, ropePos, 80, 40);
        scene.overlay().showText(190)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(ropePos))
            .text("The Rope Walk, 4 su per RPM, twists 3 Hemp Twine into 4 Rope in 80 ticks (the Loom needs 4 Twine for 4 Rope) and 8 Rope into a Rope Coil in 100.");
        scene.idle(100);
        clearItems(scene, ropePos);
        output(scene, ropePos, 0, item("rope", 4));
        machineState(scene, ropePos, State.IDLE);
        scene.effects().indicateSuccess(ropePos);
        scene.idle(90);

        scene.world().showSection(ropeRig, Direction.WEST);
        scene.idle(10);
        tank(scene, pitchPos, fluid("pine_pitch", 4000));
        clearItems(scene, ropePos);
        inputFluid(scene, ropePos, fluid("pine_pitch", 300));
        input(scene, ropePos, 0, item("rope", 4));
        running(scene, ropePos, 160, 80);
        scene.overlay().showText(180)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.OUTPUT)
            .pointAt(util.vector().topOf(pitchPos))
            .text("Its 2,000 mB input tank takes Pine Pitch: 4 Rope and 100 mB Pine Pitch make 4 Tarred Rope in 160 ticks.");
        scene.idle(100);
        clearItems(scene, ropePos);
        output(scene, ropePos, 0, item("tarred_rope", 4));
        machineState(scene, ropePos, State.IDLE);
        scene.effects().indicateSuccess(ropePos);
        scene.idle(90);

        scene.world().showSection(ladder, Direction.DOWN);
        scene.idle(15);
        scene.overlay().showControls(util.vector().topOf(util.grid().at(7, 3, 3)), Pointing.DOWN, 40)
            .rightClick().withItem(item("rope_ladder", 1));
        scene.overlay().showText(180)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(util.grid().at(7, 3, 3)))
            .text("7 Rope craft 3 Rope Ladders, which climb like vanilla ladders. A Rope Coil crafts back into 8 Rope.");
        scene.idle(190);
        scene.markAsFinished();
    }

    // ---- Cobbler's Bench, Tanning Vat, Hardened Leather --------------------------------------------------------------

    public static void cobblerLeather(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("frontier2/cobbler_leather", "Leather, Straps and Hardened Leather Armor");
        scene.configureBasePlate(0, 0, 11);
        scene.scaleSceneView(.6f);
        scene.showBasePlate();

        BlockPos benchPos = util.grid().at(2, 1, 3);
        BlockPos vatPos = util.grid().at(6, 1, 3);
        BlockPos tanninPos = util.grid().at(8, 1, 3);
        Selection benchKinetics = util.select().fromTo(2, 0, 3, 2, 1, 3);
        Selection vatKinetics = util.select().fromTo(6, 0, 3, 6, 1, 3);
        Selection vatRig = util.select().fromTo(7, 1, 3, 8, 1, 3);

        scene.idle(5);
        scene.world().showSection(benchKinetics, Direction.DOWN);
        scene.idle(10);
        scene.world().setKineticSpeed(benchKinetics, 16);
        scene.effects().rotationSpeedIndicator(benchPos);
        input(scene, benchPos, 0, item("minecraft:leather", 1));
        running(scene, benchPos, 60, 30);
        scene.overlay().showText(170)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(benchPos))
            .text("The Cobbler's Bench, 4 su per RPM, cuts 1 Leather into 4 Leather Straps in 60 ticks and sews 2 Straps and an Iron Nugget into a Leather Belt in 80.");
        scene.idle(80);
        clearItems(scene, benchPos);
        output(scene, benchPos, 0, item("leather_strap", 4));
        machineState(scene, benchPos, State.IDLE);
        scene.effects().indicateSuccess(benchPos);
        scene.idle(90);

        scene.world().showSection(vatKinetics, Direction.DOWN);
        scene.idle(5);
        scene.world().showSection(vatRig, Direction.WEST);
        scene.idle(10);
        tank(scene, tanninPos, fluid("tannin_liquor", 4000));
        inputFluid(scene, vatPos, fluid("tannin_liquor", 1000));
        input(scene, vatPos, 0, item("minecraft:leather", 1));
        scene.world().setKineticSpeed(vatKinetics, 16);
        scene.effects().rotationSpeedIndicator(vatPos);
        running(scene, vatPos, 160, 80);
        scene.overlay().showText(190)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.OUTPUT)
            .pointAt(util.vector().topOf(vatPos))
            .text("A Tanning Vat with Tannin Liquor from a pipe makes Hardened Leather: 1 Leather and 100 mB Tannin Liquor in 160 ticks. The same liquor tans 2 Rabbit Hide with 50 mB into 1 Leather in 60 ticks.");
        scene.idle(100);
        clearItems(scene, vatPos);
        output(scene, vatPos, 0, item("hardened_leather", 1));
        inputFluid(scene, vatPos, fluid("tannin_liquor", 900));
        machineState(scene, vatPos, State.IDLE);
        scene.effects().indicateSuccess(vatPos);
        scene.idle(100);

        clearItems(scene, benchPos);
        input(scene, benchPos, 0, item("hardened_leather", 5));
        input(scene, benchPos, 1, item("leather_strap", 1));
        input(scene, benchPos, 2, item("linen_cloth", 1));
        running(scene, benchPos, 200, 100);
        scene.overlay().showControls(util.vector().topOf(benchPos), Pointing.DOWN, 40)
            .rightClick().withItem(item("hardened_leather_helmet", 1));
        scene.overlay().showText(200)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(benchPos))
            .text("The armor is sewn at the Cobbler: a helmet from 5 Hardened Leather, 1 Strap and 1 Linen Cloth, a chestplate from 8, 2 Straps and 2 Wool Cloth, leggings from 7, 2 Straps and 1 Linen Cloth, boots from 4, 1 Strap and 1 Wool Cloth.");
        scene.idle(110);
        clearItems(scene, benchPos);
        output(scene, benchPos, 0, item("hardened_leather_helmet", 1));
        machineState(scene, benchPos, State.IDLE);
        scene.effects().indicateSuccess(benchPos);
        scene.idle(100);

        scene.overlay().showText(190)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().topOf(benchPos))
            .text("The set protects 2, 5, 4 and 2 (helmet to boots), has a durability factor of 14 against iron's 15 and enchantability 12, and is repaired with Hardened Leather.");
        scene.idle(200);
        scene.markAsFinished();
    }

    // ---- Fletcher's Bench, Waterskin, Satchel, Quiver, Galvanized and Brass gear ---------------------------------------

    public static void fletcherGear(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("frontier2/fletcher_gear", "Arrows, Pouches and Metal Gear");
        scene.configureBasePlate(0, 0, 13);
        scene.scaleSceneView(.55f);
        scene.showBasePlate();

        BlockPos benchPos = util.grid().at(2, 1, 3);
        BlockPos pondPos = util.grid().at(9, 1, 3);
        Selection benchKinetics = util.select().fromTo(2, 0, 3, 2, 1, 3);
        Selection pond = util.select().fromTo(8, 1, 2, 10, 1, 4);

        scene.idle(5);
        scene.world().showSection(benchKinetics, Direction.DOWN);
        scene.idle(10);
        scene.world().setKineticSpeed(benchKinetics, 16);
        scene.effects().rotationSpeedIndicator(benchPos);
        input(scene, benchPos, 0, item("minecraft:flint", 1));
        input(scene, benchPos, 1, item("minecraft:stick", 1));
        input(scene, benchPos, 2, item("minecraft:feather", 1));
        running(scene, benchPos, 60, 30);
        scene.overlay().showText(170)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(benchPos))
            .text("The Fletcher's Bench, 4 su per RPM, makes 6 Arrows from a Flint, a Stick and a Feather in 60 ticks.");
        scene.idle(80);
        clearItems(scene, benchPos);
        output(scene, benchPos, 0, item("minecraft:arrow", 6));
        machineState(scene, benchPos, State.IDLE);
        scene.effects().indicateSuccess(benchPos);
        scene.idle(80);

        clearItems(scene, benchPos);
        input(scene, benchPos, 0, item("minecraft:iron_nugget", 1));
        input(scene, benchPos, 1, item("minecraft:stick", 1));
        input(scene, benchPos, 2, item("minecraft:feather", 1));
        running(scene, benchPos, 100, 50);
        scene.overlay().showText(210)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.OUTPUT)
            .pointAt(util.vector().topOf(benchPos))
            .text("Metal arrows hit harder than the vanilla 2.0: 4 Copper Arrows from 2 Copper Nuggets, a Stick and a Feather (2.5, 80 ticks), 8 Galvanized Arrows from a Galvanized sheet, 2 Sticks and 2 Feathers (3.0, 100 ticks) and 4 Calloy Arrows from 2 Calloy Nuggets (3.5, 100 ticks). Infinity does not save them.");
        scene.idle(110);
        clearItems(scene, benchPos);
        output(scene, benchPos, 0, item("copper_arrow", 4));
        machineState(scene, benchPos, State.IDLE);
        scene.effects().indicateSuccess(benchPos);
        scene.idle(110);

        scene.world().showSection(pond, Direction.DOWN);
        scene.idle(15);
        scene.overlay().showControls(util.vector().topOf(pondPos), Pointing.DOWN, 40)
            .rightClick().withItem(item("waterskin", 1));
        scene.idle(10);
        scene.overlay().showText(210)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().topOf(pondPos))
            .text("The Waterskin, sewn at the Cobbler from 3 Leather, a Strap and Tarred Rope, holds 1,000 mB. A right click on a Water source fills it, a right click in the air drinks a 250 mB sip: Water puts you out, Milk clears effects and Honey cures Poison. A Spout or an Item Drain fills and empties it too.");
        scene.idle(220);

        scene.overlay().showControls(util.vector().topOf(benchPos), Pointing.DOWN, 40)
            .rightClick().withItem(item("quiver", 1));
        scene.overlay().showText(210)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(benchPos))
            .text("A right click opens a Satchel (18 slots, anything that fits inside containers except other pouches) or a Quiver (9 slots, arrows only). With a Quiver in your inventory and no loose arrow, a bow or crossbow shoots from its first stack of arrows.");
        scene.idle(220);

        scene.overlay().showControls(util.vector().topOf(benchPos), Pointing.DOWN, 40)
            .rightClick().withItem(item("brass_pickaxe", 1));
        scene.overlay().showText(220)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(benchPos))
            .text("Galvanized Iron and Brass each have 5 tools and 4 armor pieces. Galvanized tools last 300 uses at speed 6.0 with iron's mining level, its armor protects 2, 5, 6 and 2 (boots to helmet). Brass tools last 160 uses at speed 8.0 with stone's level, its armor protects 1, 3, 4 and 2.");
        scene.idle(230);
        scene.markAsFinished();
    }
}
