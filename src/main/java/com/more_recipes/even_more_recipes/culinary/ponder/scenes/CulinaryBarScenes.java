package com.more_recipes.even_more_recipes.culinary.ponder.scenes;

import static com.more_recipes.even_more_recipes.culinary.ponder.scenes.CulinarySceneKit.burnerHeat;
import static com.more_recipes.even_more_recipes.culinary.ponder.scenes.CulinarySceneKit.clearItems;
import static com.more_recipes.even_more_recipes.culinary.ponder.scenes.CulinarySceneKit.input;
import static com.more_recipes.even_more_recipes.culinary.ponder.scenes.CulinarySceneKit.inputFluid;
import static com.more_recipes.even_more_recipes.culinary.ponder.scenes.CulinarySceneKit.machineState;
import static com.more_recipes.even_more_recipes.culinary.ponder.scenes.CulinarySceneKit.output;
import static com.more_recipes.even_more_recipes.culinary.ponder.scenes.CulinarySceneKit.outputFluid;
import static com.more_recipes.even_more_recipes.culinary.ponder.scenes.CulinarySceneKit.running;
import static com.more_recipes.even_more_recipes.fluids3.ponder.scenes.Fluids3SceneKit.fluid;
import static com.more_recipes.even_more_recipes.fluids3.ponder.scenes.Fluids3SceneKit.item;
import static com.more_recipes.even_more_recipes.fluids3.ponder.scenes.Fluids3SceneKit.plate;
import static com.more_recipes.even_more_recipes.fluids3.ponder.scenes.Fluids3SceneKit.tank;

import com.more_recipes.even_more_recipes.culinary.pantry.FoodDisplayCaseBlockEntity;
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
 * The Culinary Ponder scenes of the drinks and the big pieces: tea and coffee, the bar (Cocktail Shaker and Soda Fountain), the
 * Food Factory, and the Compressed twins with the Pantry and the dining decor. The farm, kitchen and larder scenes are in
 * {@link CulinaryScenes}. Numbers are copied by hand from {@code guide/systems/culinary.md} ("Chat 4 as built", "Chat 5 as
 * built") and the recipe JSON under {@code recipe/<type>/culinary/} and {@code recipe/grand_multiblock/food_factory/}: change
 * them together. Structures: {@code tools/ponder/culinary.py}. {@code %} in scene text is {@code %%} in the source.
 */
public final class CulinaryBarScenes {

    private CulinaryBarScenes() {}

    // ---- Withering Rack, Tea Press, Coffee Roaster, Espresso Machine -------------------------------------------------

    public static void teaCoffee(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("culinary/tea_coffee", "Tea and Coffee");
        scene.configureBasePlate(0, 0, 11);
        scene.scaleSceneView(.55f);
        scene.showBasePlate();

        BlockPos rackPos = util.grid().at(2, 1, 2);
        BlockPos pressPos = util.grid().at(7, 1, 2);
        BlockPos pressBurnerPos = util.grid().at(7, 1, 1);
        BlockPos roasterPos = util.grid().at(2, 1, 6);
        BlockPos roasterBurnerPos = util.grid().at(2, 1, 5);
        BlockPos espressoPos = util.grid().at(7, 1, 6);
        BlockPos espressoBurnerPos = util.grid().at(7, 1, 5);
        Selection rackKinetics = util.select().fromTo(2, 0, 2, 2, 1, 2);
        Selection pressKinetics = util.select().fromTo(7, 0, 2, 7, 1, 2);
        Selection pressBurner = util.select().position(pressBurnerPos);
        Selection roasterKinetics = util.select().fromTo(2, 0, 6, 2, 1, 6);
        Selection roasterBurner = util.select().position(roasterBurnerPos);
        Selection espressoKinetics = util.select().fromTo(7, 0, 6, 7, 1, 6);
        Selection espressoBurner = util.select().position(espressoBurnerPos);

        burnerHeat(scene, pressBurnerPos, HeatLevel.KINDLED);
        burnerHeat(scene, roasterBurnerPos, HeatLevel.KINDLED);
        burnerHeat(scene, espressoBurnerPos, HeatLevel.KINDLED);
        scene.idle(5);
        scene.world().showSection(rackKinetics, Direction.DOWN);
        scene.idle(10);
        scene.world().setKineticSpeed(rackKinetics, 16);
        scene.effects().rotationSpeedIndicator(rackPos);
        input(scene, rackPos, 0, item("tea_leaves", 2));
        running(scene, rackPos, 300, 150);
        scene.overlay().showText(180)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(rackPos))
            .text("The Withering Rack needs no heat and no fluid, only 1 su per RPM and 300 ticks: 2 Tea Leaves become 2 Withered Tea Leaves, and 2 of those become 2 Black Tea Leaves. 2 Dandelions or 2 Ferns dry into 2 Dried Herbs.");
        scene.idle(100);
        clearItems(scene, rackPos);
        output(scene, rackPos, 0, item("withered_tea_leaves", 2));
        machineState(scene, rackPos, State.IDLE);
        scene.effects().indicateSuccess(rackPos);
        scene.idle(90);

        scene.world().showSection(pressKinetics, Direction.DOWN);
        scene.world().showSection(pressBurner, Direction.SOUTH);
        scene.idle(10);
        scene.world().setKineticSpeed(pressKinetics, 16);
        scene.effects().rotationSpeedIndicator(pressPos);
        inputFluid(scene, pressPos, fluid("minecraft:water", 1000));
        input(scene, pressPos, 0, item("tea_leaves", 2));
        running(scene, pressPos, 100, 50);
        scene.overlay().showText(200)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().topOf(pressPos))
            .text("The Tea Press needs a Kindled Blaze Burner or hotter behind or above it, 2 su per RPM. Every run steeps its items in 250 mB from its 2,000 mB Water or Milk tank for 100 ticks: 2 Tea Leaves make Green Tea, 2 Black Tea Leaves Black Tea, Black Tea Leaves with a Cinnamon Stick and Milk Chai Tea, 2 Cocoa Nibs with Sugar and Milk Hot Chocolate.");
        scene.idle(110);
        clearItems(scene, pressPos);
        inputFluid(scene, pressPos, fluid("minecraft:water", 750));
        outputFluid(scene, pressPos, fluid("green_tea", 250));
        machineState(scene, pressPos, State.IDLE);
        scene.effects().indicateSuccess(pressPos);
        scene.idle(100);

        scene.world().showSection(roasterKinetics, Direction.DOWN);
        scene.world().showSection(roasterBurner, Direction.SOUTH);
        scene.idle(10);
        scene.world().setKineticSpeed(roasterKinetics, 16);
        scene.effects().rotationSpeedIndicator(roasterPos);
        input(scene, roasterPos, 0, item("coffee_beans", 2));
        running(scene, roasterPos, 160, 80);
        scene.overlay().showText(180)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().topOf(roasterPos))
            .text("The Coffee Roaster, 4 su per RPM and 160 ticks, also needs a Kindled Blaze Burner or hotter. It roasts 2 Coffee Beans into 2 Light Roast Beans and 2 Light Roast into 2 Dark Roast; 2 Cocoa Beans become 2 Cocoa Nibs.");
        scene.idle(100);
        clearItems(scene, roasterPos);
        output(scene, roasterPos, 0, item("light_roast_beans", 2));
        machineState(scene, roasterPos, State.IDLE);
        scene.effects().indicateSuccess(roasterPos);
        scene.idle(90);

        scene.world().showSection(espressoKinetics, Direction.DOWN);
        scene.world().showSection(espressoBurner, Direction.SOUTH);
        scene.idle(10);
        scene.world().setKineticSpeed(espressoKinetics, 16);
        scene.effects().rotationSpeedIndicator(espressoPos);
        inputFluid(scene, espressoPos, fluid("minecraft:milk", 1000));
        input(scene, espressoPos, 0, item("dark_roast_beans", 1));
        running(scene, espressoPos, 120, 60);
        scene.overlay().showText(210)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(espressoPos))
            .text("The Espresso Machine, 4 su per RPM and 120 ticks, needs heat too. It brews 250 mB a run: a Dark Roast Bean and Water make Espresso, with Milk a Latte, 2 Dark Roast and Milk a Cappuccino, a Dark Roast, Cocoa Nibs and Milk a Mocha, and 2 Light Roast and Water plain Coffee.");
        scene.idle(110);
        clearItems(scene, espressoPos);
        inputFluid(scene, espressoPos, fluid("minecraft:milk", 750));
        outputFluid(scene, espressoPos, fluid("latte", 250));
        machineState(scene, espressoPos, State.IDLE);
        scene.effects().indicateSuccess(espressoPos);
        scene.idle(100);

        scene.overlay().showText(170)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.OUTPUT)
            .pointAt(util.vector().topOf(espressoPos))
            .text("The drink comes out as a fluid in the output tank: pipes, a Spout or a Beverage Tap move it into Mugs or buckets. The Compressed Tea Press and Coffee Roaster work twice as fast.");
        scene.idle(180);
        scene.markAsFinished();
    }

    // ---- Cocktail Shaker and Soda Fountain ---------------------------------------------------------------------------

    public static void bar(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("culinary/bar", "Cocktails and Soda");
        scene.configureBasePlate(0, 0, 13);
        scene.scaleSceneView(.55f);
        scene.showBasePlate();

        BlockPos shakerPos = util.grid().at(2, 1, 3);
        BlockPos shakerTapPos = util.grid().at(3, 1, 3);
        BlockPos fountainPos = util.grid().at(8, 1, 3);
        BlockPos platePos = util.grid().at(8, 1, 2);
        BlockPos fountainTapPos = util.grid().at(9, 1, 3);
        Selection shakerKinetics = util.select().fromTo(2, 0, 3, 2, 1, 3);
        Selection shakerTap = util.select().position(shakerTapPos);
        Selection fountainKinetics = util.select().fromTo(8, 0, 3, 8, 1, 3);
        Selection coldRig = util.select().fromTo(8, 1, 0, 8, 1, 2);
        Selection fountainTap = util.select().position(fountainTapPos);

        scene.idle(5);
        scene.world().showSection(shakerKinetics, Direction.DOWN);
        scene.idle(10);
        scene.world().setKineticSpeed(shakerKinetics, 16);
        scene.effects().rotationSpeedIndicator(shakerPos);
        inputFluid(scene, shakerPos, fluid("whiskey", 1000));
        input(scene, shakerPos, 0, item("minecraft:sugar", 1));
        input(scene, shakerPos, 1, item("minecraft:ice", 1));
        running(scene, shakerPos, 80, 40);
        scene.overlay().showText(200)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(shakerPos))
            .text("The Cocktail Shaker needs no heat or cold, 2 su per RPM and 80 ticks a run. One fluid and up to 3 items make 250 mB of a drink in 14 recipes: Sugar, Ice and Whiskey make an Old Fashioned, 2 Tomatoes, Ice and Vodka a Bloody Mary, Berry Ice Cream and Milk a Berry Milkshake.");
        scene.idle(100);
        clearItems(scene, shakerPos);
        inputFluid(scene, shakerPos, fluid("whiskey", 750));
        outputFluid(scene, shakerPos, fluid("old_fashioned", 250));
        machineState(scene, shakerPos, State.IDLE);
        scene.effects().indicateSuccess(shakerPos);
        scene.idle(100);

        scene.world().showSection(shakerTap, Direction.WEST);
        scene.idle(10);
        scene.overlay().showControls(util.vector().topOf(shakerTapPos), Pointing.DOWN, 40).rightClick().withItem(item("minecraft:glass_bottle", 1));
        scene.idle(45);
        scene.overlay().showControls(util.vector().topOf(shakerTapPos), Pointing.DOWN, 40).rightClick().withItem(item("old_fashioned_bottle", 1));
        outputFluid(scene, shakerPos, fluid("old_fashioned", 0));
        scene.overlay().showText(180)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.OUTPUT)
            .pointAt(util.vector().blockSurface(shakerTapPos, Direction.EAST))
            .text("A Beverage Tap on the side of the Shaker draws the finished drink: a click with a Glass Bottle or a Mug takes 250 mB. Three alcoholic drinks within 600 ticks add Nausea. A Spout or Bottling Machine fills bottles without a hand.");
        scene.idle(190);

        scene.world().setKineticSpeed(shakerKinetics, 0);
        scene.world().showSection(fountainKinetics, Direction.DOWN);
        scene.world().showSection(coldRig, Direction.SOUTH);
        scene.idle(10);
        scene.world().setKineticSpeed(fountainKinetics, 16);
        scene.effects().rotationSpeedIndicator(fountainPos);
        inputFluid(scene, fountainPos, fluid("sparkling_water", 1000));
        input(scene, fountainPos, 0, item("caramel", 1));
        input(scene, fountainPos, 1, item("vanilla_extract", 1));
        machineState(scene, fountainPos, State.NEEDS_HEAT);
        scene.overlay().showText(170)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().topOf(fountainPos))
            .text("The Soda Fountain, 2 su per RPM and 80 ticks, waits for a Cold Plate at Chilled or colder beside or above it, like the Ice Cream Churn.");
        scene.idle(180);

        plate(scene, platePos, ColdLevel.CHILLED, fluid("chilled_water", 1000));
        tank(scene, util.grid().at(8, 1, 0), fluid("chilled_water", 2000));
        running(scene, fountainPos, 80, 40);
        scene.effects().indicateSuccess(platePos);
        scene.overlay().showText(200)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.BLUE)
            .pointAt(util.vector().topOf(fountainPos))
            .text("Sparkling Water from a Carbonator and one syrup item make 250 mB of soda: Caramel and Vanilla Extract make Cola, Vanilla Extract and Sugar Cream Soda, Berry Jam Berry Soda, Apple Jam Apple Soda.");
        scene.idle(100);
        clearItems(scene, fountainPos);
        inputFluid(scene, fountainPos, fluid("sparkling_water", 750));
        outputFluid(scene, fountainPos, fluid("cola", 250));
        machineState(scene, fountainPos, State.IDLE);
        scene.world().showSection(fountainTap, Direction.WEST);
        scene.idle(10);
        scene.overlay().showControls(util.vector().topOf(fountainTapPos), Pointing.DOWN, 40).rightClick().withItem(item("cola_bottle", 1));
        scene.overlay().showText(180)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.OUTPUT)
            .pointAt(util.vector().blockSurface(fountainTapPos, Direction.EAST))
            .text("A tap on the Fountain bottles the Cola, which gives Speed II and Haste for 30 seconds. Drinks are not food to the Well Fed variety bonus.");
        scene.idle(190);
        scene.markAsFinished();
    }

    // ---- The Food Factory --------------------------------------------------------------------------------------------

    public static void foodFactory(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("culinary/food_factory", "The Food Factory");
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
        scene.overlay().showText(170)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().centerOf(3, 3, 3))
            .text("The Food Factory is a Steel-tier Grand Multiblock: a hollow 5 x 4 x 5 shell of Food Factory Casing (Steel Plates and White Terracotta, at least 36 walls) with the Controller at the bottom centre of the front. It bakes, fries, presses noodles, cooks sweets and steeps drinks in bulk.");
        scene.idle(180);

        scene.world().showSection(hatches, Direction.DOWN);
        scene.idle(20);
        scene.overlay().showText(150)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.BLUE)
            .pointAt(util.vector().centerOf(2, 2, 1))
            .text("Item and Fluid Input and Output hatches replace wall blocks anywhere in the shell: flour, doughs, meat and Plant Oil, Water or Milk go in, and the food, or a drink, comes out.");
        scene.idle(160);

        burnerHeat(scene, burnerPos, HeatLevel.KINDLED);
        scene.effects().indicateSuccess(burnerPos);
        scene.overlay().showText(170)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().blockSurface(burnerPos, Direction.NORTH))
            .text("Most recipes are heated: a Kindled Blaze Burner or hotter under the Controller, or under a Heat Input Hatch. The dough, Raw Pasta and Raw Rice Noodle recipes need no heat.");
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
            .text("A Kinetic Input Port on the shell feeds it rotation, 24 su. Without heat or rotation the Controller shows what is missing in the goggles and holds its progress.");
        scene.idle(160);

        scene.overlay().showText(220)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.OUTPUT)
            .pointAt(util.vector().centerOf(controller))
            .text("20 recipes repeat a single machine's recipe 3 or 4 times in one batch, with the same ratios and times: 4 Risen Dough make 8 Baguettes, 3 Pizza Bases, 3 Tomatoes and 3 Cheese make 3 Pizzas, 8 Potatoes and 200 mB of Plant Oil make 12 French Fries, 8 Tea Leaves and 1,000 mB of Water make 1,000 mB of Green Tea. Never more than the plain machines, only fewer runs.");
        scene.idle(230);
        scene.markAsFinished();
    }

    // ---- Compressed twins, Pantry Cabinet, Food Display Case, dining decor -------------------------------------------

    public static void twinsPantry(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("culinary/twins_pantry", "Twins, the Pantry and Dining Decor");
        scene.configureBasePlate(0, 0, 15);
        scene.scaleSceneView(.5f);
        scene.showBasePlate();

        BlockPos ovenPos = util.grid().at(2, 1, 2);
        BlockPos ovenBurnerPos = util.grid().at(2, 1, 1);
        BlockPos twinPos = util.grid().at(6, 1, 2);
        BlockPos twinBurnerPos = util.grid().at(6, 1, 1);
        BlockPos pantryPos = util.grid().at(10, 1, 2);
        BlockPos casePos = util.grid().at(12, 1, 2);
        Selection ovenKinetics = util.select().fromTo(2, 0, 2, 2, 1, 2);
        Selection ovenBurner = util.select().position(ovenBurnerPos);
        Selection twinKinetics = util.select().fromTo(6, 0, 2, 6, 1, 2);
        Selection twinBurner = util.select().position(twinBurnerPos);
        Selection pantry = util.select().position(pantryPos);
        Selection displayCase = util.select().position(casePos);
        Selection decor = util.select().fromTo(2, 1, 5, 13, 1, 5);

        burnerHeat(scene, ovenBurnerPos, HeatLevel.KINDLED);
        burnerHeat(scene, twinBurnerPos, HeatLevel.KINDLED);
        scene.idle(5);
        scene.world().showSection(ovenKinetics, Direction.DOWN);
        scene.world().showSection(ovenBurner, Direction.SOUTH);
        scene.idle(10);
        scene.world().showSection(twinKinetics, Direction.DOWN);
        scene.world().showSection(twinBurner, Direction.SOUTH);
        scene.idle(10);
        scene.world().setKineticSpeed(ovenKinetics, 16);
        scene.world().setKineticSpeed(twinKinetics, 16);
        scene.effects().rotationSpeedIndicator(ovenPos);
        scene.effects().rotationSpeedIndicator(twinPos);
        input(scene, ovenPos, 0, item("risen_dough", 1));
        running(scene, ovenPos, 160, 70);
        input(scene, twinPos, 0, item("risen_dough", 16));
        running(scene, twinPos, 160, 70);
        scene.overlay().showText(200)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().topOf(twinPos))
            .text("Seven kitchen machines have a Compressed twin: Brick Oven, Deep Fryer, Noodle Press, Confectionery Kettle, Ice Cream Churn, Tea Press and Coffee Roaster. Same recipes, heat and cold, but twice the speed, up to 16 runs a cycle, twice the output slots and 8 times the tanks, for 8 times the stress.");
        scene.idle(210);

        scene.overlay().showText(170)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(twinPos, Direction.NORTH))
            .text("A Compressed twin is made from 4 Bronze or Steel Sheet Blocks, a Thermal Mechanism and the plain machine. A Supercompressed twin (Titanium or Blazesteel) adds 1.5 times the Compressed speed, twice the slots and runs and 4 times the tanks.");
        scene.idle(180);

        scene.world().setKineticSpeed(ovenKinetics, 0);
        scene.world().setKineticSpeed(twinKinetics, 0);
        scene.world().showSection(pantry, Direction.DOWN);
        scene.idle(10);
        scene.overlay().showControls(util.vector().topOf(pantryPos), Pointing.DOWN, 40).rightClick().withItem(item("pizza_margherita", 1));
        scene.overlay().showText(190)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(pantryPos))
            .text("The Pantry Cabinet keeps 36 stacks of food, ingredients, drinks and spices. Hoppers, funnels and pipes fill and empty it, a Comparator reads how full it is and a Display Link shows its slots used and its items.");
        scene.idle(200);

        scene.world().showSection(displayCase, Direction.DOWN);
        scene.idle(10);
        String[] shown = {"apple_pie", "burger", "doughnut", "pizza_margherita"};
        for (int slot = 0; slot < shown.length; slot++) {
            int target = slot;
            String food = shown[slot];
            scene.world().modifyBlockEntity(casePos, FoodDisplayCaseBlockEntity.class,
                be -> be.handler().insertItem(target, item(food, 1), false));
        }
        scene.overlay().showControls(util.vector().topOf(casePos), Pointing.DOWN, 40).rightClick().withItem(item("apple_pie", 1));
        scene.overlay().showText(170)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.OUTPUT)
            .pointAt(util.vector().topOf(casePos))
            .text("The Food Display Case shows up to 4 foods on its plate, one item per slot: a right click puts the held food in and an empty hand takes the last one back.");
        scene.idle(180);

        scene.world().showSection(decor, Direction.DOWN);
        scene.idle(15);
        scene.overlay().showText(190)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(util.grid().at(6, 1, 5)))
            .text("Eight dining blocks are only decoration: Dining Table, Dining Chair, Bar Stool, Bistro Table, Plate Setting, Bakery Counter, Market Stall and Striped Awning. Chairs and stools cannot be sat on, and the Plate Setting is crafted with a Dinner Plate.");
        scene.idle(200);
        scene.markAsFinished();
    }
}
