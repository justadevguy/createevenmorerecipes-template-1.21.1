package com.more_recipes.even_more_recipes.culinary.ponder.scenes;

import static com.more_recipes.even_more_recipes.culinary.ponder.scenes.CulinarySceneKit.burnerHeat;
import static com.more_recipes.even_more_recipes.culinary.ponder.scenes.CulinarySceneKit.clearItems;
import static com.more_recipes.even_more_recipes.culinary.ponder.scenes.CulinarySceneKit.input;
import static com.more_recipes.even_more_recipes.culinary.ponder.scenes.CulinarySceneKit.inputFluid;
import static com.more_recipes.even_more_recipes.culinary.ponder.scenes.CulinarySceneKit.machineState;
import static com.more_recipes.even_more_recipes.culinary.ponder.scenes.CulinarySceneKit.output;
import static com.more_recipes.even_more_recipes.culinary.ponder.scenes.CulinarySceneKit.running;
import static com.more_recipes.even_more_recipes.culinary.ponder.scenes.CulinarySceneKit.spin;
import static com.more_recipes.even_more_recipes.fluids3.ponder.scenes.Fluids3SceneKit.fluid;
import static com.more_recipes.even_more_recipes.fluids3.ponder.scenes.Fluids3SceneKit.item;
import static com.more_recipes.even_more_recipes.fluids3.ponder.scenes.Fluids3SceneKit.plate;
import static com.more_recipes.even_more_recipes.fluids3.ponder.scenes.Fluids3SceneKit.tank;

import com.more_recipes.even_more_recipes.culinary2.dining.FeastBlock;
import com.more_recipes.even_more_recipes.fluids.cold.ColdLevel;
import com.more_recipes.even_more_recipes.multiblocks.MultiblockControllerBlock;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity.State;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.simibubi.create.foundation.ponder.CreateSceneBuilder;

import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.api.scene.Selection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

/**
 * The Culinary II Ponder scenes of dining and the industrial kitchen: Feasts and packed food, the Dairy and Cannery Plant, the
 * Dishwasher with the Refrigerator and the kitchen decor, and the new Compressed twins. Numbers are copied by hand from
 * {@code guide/systems/culinary-2.md} ("Chat 5 and 6 as built"): change them together. Structures: {@code tools/ponder/culinary2.py}.
 * {@code %} in scene text is {@code %%} in the source.
 */
public final class Culinary2DiningScenes {

    private Culinary2DiningScenes() {}

    // ---- Feasts, Lunch Box, Thermos, Picnic Basket, Food Journal, Balanced Diet ----------------------------------------

    public static void feasts(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("culinary2/feasts", "Feasts, Packed Lunches and the Journal");
        scene.configureBasePlate(0, 0, 15);
        scene.scaleSceneView(.5f);
        scene.showBasePlate();

        BlockPos turkeyPos = util.grid().at(2, 2, 3);
        BlockPos potRoastPos = util.grid().at(4, 2, 3);
        Selection table = util.select().fromTo(1, 1, 3, 13, 1, 3);
        Selection feasts = util.select().fromTo(2, 2, 3, 12, 2, 3);

        scene.idle(5);
        scene.world().showSection(table, Direction.DOWN);
        scene.idle(5);
        scene.world().showSection(feasts, Direction.DOWN);
        scene.idle(20);
        scene.overlay().showText(200)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(util.grid().at(6, 2, 3)))
            .text("A Feast is a whole meal you place on a solid block: Roast Turkey, Pot Roast, Paella Pan, Hot Pot, Fondue Set or Sushi Boat. Each is plated in a Plating Station from a Dinner Plate and four dishes, stacks to 1 and holds 6 servings.");
        scene.idle(210);

        scene.overlay().showControls(util.vector().topOf(turkeyPos), Pointing.DOWN, 40).rightClick();
        scene.idle(10);
        scene.world().modifyBlock(turkeyPos, state -> state.setValue(FeastBlock.SERVINGS, 5), false);
        scene.effects().indicateSuccess(turkeyPos);
        scene.overlay().showText(190)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.OUTPUT)
            .pointAt(util.vector().topOf(turkeyPos))
            .text("An empty hand eats one serving for 10 to 13 hunger when you are hungry; the last serving removes the block, and a Comparator reads servings times 2. A Dinner Plate takes a serving as an item instead.");
        scene.idle(200);

        scene.overlay().showControls(util.vector().topOf(potRoastPos), Pointing.DOWN, 40).rightClick().withItem(item("dinner_plate", 1));
        scene.idle(10);
        scene.world().modifyBlock(potRoastPos, state -> state.setValue(FeastBlock.SERVINGS, 4), false);
        scene.overlay().showText(200)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(potRoastPos))
            .text("Lunch Box (9 food slots), Thermos (9 drink slots) and Picnic Basket (18 slots of both) hold the food for the road. Sneak and right click to open one; a plain right click eats the first food inside, one at a time.");
        scene.idle(210);

        scene.overlay().showControls(util.vector().topOf(util.grid().at(8, 2, 3)), Pointing.DOWN, 40)
            .rightClick().withItem(item("food_journal", 1));
        scene.overlay().showText(210)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().topOf(util.grid().at(8, 2, 3)))
            .text("The Food Journal lists every different food you have eaten, found ones in colour. Milestones at 25, 50, 100, 150 and 200 foods send a message, and the 100th gives a Chef's Hat to wear. Nothing else is rewarded.");
        scene.idle(220);

        scene.overlay().showText(230)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.BLUE)
            .pointAt(util.vector().topOf(util.grid().at(10, 2, 3)))
            .text("Balanced Diet comes from variety: eat from 4 or more of the 6 food groups (fruit, vegetable, grain, protein, dairy, sweets) within your last 8 foods and you get it for 5 minutes, up to level III, with +5 percent speed and +1 armour per level. It stacks with Well Fed.");
        scene.idle(240);
        scene.markAsFinished();
    }

    // ---- The Dairy and Cannery Plant ---------------------------------------------------------------------------------

    public static void plant(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("culinary2/plant", "The Dairy and Cannery Plant");
        scene.configureBasePlate(0, 0, 8);
        scene.scaleSceneView(.55f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos controller = util.grid().at(3, 1, 1);
        BlockPos burnerPos = util.grid().at(3, 0, 1);
        Selection ctrl = util.select().position(controller);
        Selection hatches = util.select().position(2, 2, 1).add(util.select().position(2, 3, 1))
            .add(util.select().position(4, 2, 1)).add(util.select().position(4, 3, 1));
        Selection port = util.select().position(3, 4, 3);
        Selection drive = util.select().fromTo(3, 5, 3, 3, 6, 3);
        Selection all = util.select().fromTo(1, 1, 1, 5, 4, 5);
        Selection walls = all.copy().substract(hatches).substract(ctrl).substract(port);

        burnerHeat(scene, burnerPos, HeatLevel.NONE);
        scene.idle(5);
        scene.world().showSection(ctrl, Direction.DOWN);
        scene.idle(10);
        scene.world().showSection(walls, Direction.DOWN);
        scene.idle(20);
        scene.overlay().showText(180)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().centerOf(3, 3, 3))
            .text("The Dairy and Cannery Plant is a Steel-tier Grand Multiblock like the Food Factory: a hollow 5 x 4 x 5 shell of Dairy Plant Casing, at least 36 walls, with the Controller at the bottom centre of the front.");
        scene.idle(190);

        scene.world().showSection(hatches, Direction.DOWN);
        scene.idle(20);
        scene.overlay().showText(160)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.BLUE)
            .pointAt(util.vector().centerOf(2, 2, 1))
            .text("Item and Fluid Input and Output hatches replace wall blocks anywhere in the shell: Milk, Cheese, Salt, Cans and vegetables go in, and the finished food or fluid comes out.");
        scene.idle(170);

        burnerHeat(scene, burnerPos, HeatLevel.KINDLED);
        scene.effects().indicateSuccess(burnerPos);
        scene.overlay().showText(170)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().blockSurface(burnerPos, Direction.NORTH))
            .text("Only the canning recipes are heated: a Kindled Blaze Burner or hotter under the Controller or a Heat Input Hatch. Cheese aging, pickling, culturing and the pressing recipes need no heat.");
        scene.idle(180);

        scene.world().showSection(port, Direction.DOWN);
        scene.world().showSection(drive, Direction.DOWN);
        scene.idle(10);
        scene.world().setKineticSpeed(drive, 32);
        scene.world().setKineticSpeed(port, 32);
        scene.world().modifyBlock(controller, state -> state.setValue(MultiblockControllerBlock.ACTIVE, true), false);
        scene.overlay().showText(150)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().topOf(util.grid().at(3, 4, 3)))
            .text("A Kinetic Input Port on the shell feeds it rotation, 24 su. Without rotation, or without heat for a heated recipe, the Controller shows what is missing in the goggles.");
        scene.idle(160);

        scene.overlay().showText(230)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.OUTPUT)
            .pointAt(util.vector().centerOf(controller))
            .text("36 recipes repeat a single machine's recipe 3 or 4 times in one batch, with the same ratios: 4 Cheese and 4 Salt age into 4 Aged Cheddar in 600 ticks, 3 Empty Cans, 3 Chili Peppers and 3 Beef make 3 Canned Chili in 160. Never more than the single machines, only fewer runs.");
        scene.idle(240);
        scene.markAsFinished();
    }

    // ---- Dishwasher, Refrigerator, kitchen decor ----------------------------------------------------------------------

    public static void dishwasher(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("culinary2/dishwasher", "Dishwasher, Refrigerator and Kitchen Decor");
        scene.configureBasePlate(0, 0, 16);
        scene.scaleSceneView(.5f);
        scene.showBasePlate();

        BlockPos washerPos = util.grid().at(2, 1, 3);
        BlockPos fridgePos = util.grid().at(8, 1, 3);
        BlockPos platePos = util.grid().at(8, 1, 2);
        BlockPos stovePos = util.grid().at(11, 1, 6);
        Selection washerKinetics = util.select().fromTo(2, 0, 3, 2, 1, 3);
        Selection waterRig = util.select().fromTo(3, 1, 3, 4, 1, 3);
        Selection fridge = util.select().position(fridgePos);
        Selection coldRig = util.select().fromTo(8, 1, 0, 8, 1, 2);
        Selection decor = util.select().fromTo(11, 1, 6, 13, 2, 6);

        scene.idle(5);
        scene.world().showSection(waterRig, Direction.SOUTH);
        tank(scene, util.grid().at(4, 1, 3), fluid("minecraft:water", 2000));
        spin(scene, washerKinetics, washerPos);
        input(scene, washerPos, 0, item("dirty_plate", 1));
        inputFluid(scene, washerPos, fluid("minecraft:water", 1000));
        running(scene, washerPos, 60, 100);
        scene.overlay().showText(210)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(washerPos))
            .text("Eating a plated meal leaves a Dirty Plate behind (not a Feast, not in Creative). The Dishwasher, 3 su per RPM and no heat, washes it with 50 mB of Water in 60 ticks into a Dinner Plate; 2 plates and 100 mB take 80. It makes plates only, never food.");
        scene.idle(110);
        clearItems(scene, washerPos);
        inputFluid(scene, washerPos, fluid("minecraft:water", 950));
        output(scene, washerPos, 0, item("dinner_plate", 1));
        machineState(scene, washerPos, State.IDLE);
        scene.effects().indicateSuccess(washerPos);
        scene.idle(60);

        scene.world().showSection(fridge, Direction.DOWN);
        scene.idle(10);
        scene.overlay().showControls(util.vector().topOf(fridgePos), Pointing.DOWN, 40).rightClick().withItem(item("cheese", 1));
        scene.overlay().showText(200)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().topOf(fridgePos))
            .text("The Refrigerator is a Pantry Cabinet with 27 slots of food, ingredients and drinks. Without cold it only gives items out: nothing goes in until a Cold Plate beside it is Chilled or colder.");
        scene.idle(210);

        scene.world().showSection(coldRig, Direction.SOUTH);
        scene.idle(10);
        plate(scene, platePos, ColdLevel.CHILLED, fluid("chilled_water", 1000));
        tank(scene, util.grid().at(8, 1, 0), fluid("chilled_water", 2000));
        scene.effects().indicateSuccess(platePos);
        scene.overlay().showText(180)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.BLUE)
            .pointAt(util.vector().topOf(fridgePos))
            .text("Hoppers, funnels and pipes fill it while it is cold and empty it at any time, a Comparator reads how full it is and a Display Link shows its slots used. It asks the Cold Plate for coolant only while it holds something.");
        scene.idle(190);

        scene.world().showSection(decor, Direction.DOWN);
        scene.idle(15);
        scene.overlay().showText(200)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(stovePos))
            .text("Four more blocks dress a professional kitchen: Stove, Range Hood, Prep Counter and Hanging Pot Rack. They are only decoration; the Stove heats nothing, a Blaze Burner still does that.");
        scene.idle(210);
        scene.markAsFinished();
    }

    // ---- The Culinary II Compressed and Supercompressed twins ---------------------------------------------------------

    public static void twins(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("culinary2/twins", "Twins of the New Kitchen Machines");
        scene.configureBasePlate(0, 0, 9);
        scene.scaleSceneView(.6f);
        scene.showBasePlate();

        BlockPos wokPos = util.grid().at(2, 1, 2);
        BlockPos wokBurner = util.grid().at(2, 1, 1);
        BlockPos twinWokPos = util.grid().at(6, 1, 2);
        BlockPos twinBurner = util.grid().at(6, 1, 1);
        BlockPos blockPos = util.grid().at(2, 1, 6);
        BlockPos twinBlockPos = util.grid().at(6, 1, 6);
        Selection wokKinetics = util.select().fromTo(2, 0, 2, 2, 1, 2);
        Selection twinWokKinetics = util.select().fromTo(6, 0, 2, 6, 1, 2);
        Selection burners = util.select().position(wokBurner).add(util.select().position(twinBurner));
        Selection blockKinetics = util.select().fromTo(2, 0, 6, 2, 1, 6);
        Selection twinBlockKinetics = util.select().fromTo(6, 0, 6, 6, 1, 6);

        burnerHeat(scene, wokBurner, HeatLevel.KINDLED);
        burnerHeat(scene, twinBurner, HeatLevel.KINDLED);
        scene.idle(5);
        scene.world().showSection(burners, Direction.SOUTH);
        spin(scene, wokKinetics, wokPos);
        scene.world().showSection(twinWokKinetics, Direction.DOWN);
        scene.idle(10);
        scene.world().setKineticSpeed(twinWokKinetics, 16);
        scene.effects().rotationSpeedIndicator(twinWokPos);
        input(scene, wokPos, 0, item("beef_strips", 1));
        running(scene, wokPos, 100, 70);
        input(scene, twinWokPos, 0, item("beef_strips", 16));
        running(scene, twinWokPos, 100, 70);
        scene.overlay().showText(210)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().topOf(twinWokPos))
            .text("The 13 new kitchen machines have Compressed twins (every one but the Dishwasher): same recipes, heat and rules, but twice the speed, up to 16 runs a cycle, twice the output slots and 8 times the tanks, for 8 times the stress.");
        scene.idle(220);

        scene.world().setKineticSpeed(wokKinetics, 0);
        scene.world().setKineticSpeed(twinWokKinetics, 0);
        spin(scene, blockKinetics, blockPos);
        scene.world().showSection(twinBlockKinetics, Direction.DOWN);
        scene.idle(10);
        scene.world().setKineticSpeed(twinBlockKinetics, 16);
        scene.effects().rotationSpeedIndicator(twinBlockPos);
        scene.overlay().showText(210)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(twinBlockPos, Direction.NORTH))
            .text("Cold Press, Culturing Crock, Butcher's Block, Sausage Stuffer, Tortilla Press, Sushi Counter and Sandwich Station twins take 4 Bronze Sheet Blocks, a Thermal Mechanism and the plain machine; BBQ Smoker, Wok, Soup Pot, Griddle, Tandoor Oven and Steamer twins take Steel. The Butcher's Block twin keeps the filter slot.");
        scene.idle(220);

        scene.overlay().showText(190)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().topOf(twinBlockPos))
            .text("A Supercompressed twin (Titanium or Blazesteel) adds 1.5 times the Compressed speed, twice the slots and runs and 4 times the tanks. For whole batches, the Dairy and Cannery Plant does it with a shaft and a burner.");
        scene.idle(200);
        scene.markAsFinished();
    }
}
